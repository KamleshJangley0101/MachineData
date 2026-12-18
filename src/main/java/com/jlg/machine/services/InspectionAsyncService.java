package com.jlg.machine.services;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import javax.xml.transform.TransformerException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.xml.sax.SAXException;

import com.jlg.inspection.dto.CompleteSubmitInspectionRequest;
import com.jlg.inspection.dto.Inspection;
import com.jlg.inspection.dto.InspectionAuditLog;
import com.jlg.inspection.dto.InspectionCustomer;
import com.jlg.inspection.dto.InspectionMachine;
import com.jlg.inspection.dto.InspectionMachineAConfig;
import com.jlg.inspection.dto.InspectionStatusAudit;
import com.jlg.inspection.dto.Location;
import com.jlg.inspection.dto.MachineAConfig;
import com.jlg.inspection.repository.InspectionCustomerRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionMachineSlimView;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.inspection.repository.LocationRepository;
import com.jlg.machine.config.ServiceConfig;
import com.jlg.machine.dto.GetPDIMachineResponse;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.util.EmailUtilCore;
import com.jlg.machine.util.pdf.PdfUtil;

import jakarta.transaction.Transactional;

@Service
@EnableAsync
public class InspectionAsyncService {
	
	private static Logger LOG = LoggerFactory.getLogger(InspectionAsyncService.class);	
	private static final String ERROR_MESSAGE = "Inspection did NOT complete properly for inspectionId: %s. serialNumber: %s . Exception Message: %s";
	private static final String ERROR_MESSAGE_SUBMIT = "Inspection did NOT submit properly for inspectionId: %s. Exception Message: %s";
	private static final String INSPECTION_SUBMIT_COMMENT = "The inspection was submitted for review by auditor.";
	private static final String ZERO_SHIP_TO = "00000000";
	private static final String ZERO_SALES_CHANGE = "0";
	private static final String NO_PROD_CODE_FOUND = "INSP001";
	private static final String NOTHING_UPDATED = "INSP203";
	private static final String CUSTI = "CUSTI";
	private static final String PDITD = "PDITD";
	private static final String SCTRN = "SCTRN";
	
	@Autowired LocationRepository locationRepository;
	@Autowired InspectionRepository inspectionRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired InspectionCustomerRepository inspectionCustomerRepository;
	@Autowired AzureStorageService storageService;
	@Autowired ServiceConfig serviceConfig;
	@Autowired MoveITService moveITService;
	@Autowired BoomiService boomiService;
	@Autowired AzureSqlService sqlService;
	@Autowired EmailUtilCore emailUtil;
	@Autowired PdfUtil pdfUtil;
	
	@Async("completeInspectionExecutor")
	@Transactional
	public void executeCompleteInspectionExecutor(Long inspectionId, String auditorUsername) 
	{
		// Complete Inspection
		LOG.info("Starting Inspection Complete for inspectionId: "+ inspectionId);
		StopWatch watch = new StopWatch();
	    watch.start();
	    String serialNumber = "";
		try {
			
			Optional<InspectionMachine> machineOpt;	
			InspectionCustomer customer;
			Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);			
			InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
			LOG.info("Getting all Inspection status and Audit info for later.");
			if(inspectionOpt.isPresent())
			{				
				long completeInspectionStatus = 3;				
				serialNumber = inspectionOpt.get().getSerial_number();
				inspectionStatusAudit.setInspection_id(inspectionId);
				inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());	
				inspectionStatusAudit.setTo_inspection_status_id(completeInspectionStatus);
				inspectionStatusAudit.setAuditor_username(auditorUsername);
				inspectionStatusAudit.setComment("The inspection has been completed and marked closed.");	
				LOG.info("Getting Machine details here for both PDF generation and updating inspection table with PDF file name.");
				machineOpt = inspectionMachineRepository.findById(serialNumber);
				customer = inspectionCustomerRepository.findById(inspectionOpt.get().getCustomer_number()).get();
			}else {
				throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
			}
			
			if (inspectionOpt.get().getInspection_status_id().intValue() ==  3)
			{
				LOG.warn("An admin is trying to complete an inspection that has already been closed by someone else.");
			}
			else
			{
				// 1 - Get PDF from AZ Storage
				String fileName = serialNumber+"_"+machineOpt.get().getCustomer_asset_number()+"_"+machineOpt.get().getModel_name()+".pdf";
				byte[] pdfByteArray = storageService.getInspectionPDFFromAZStorage(fileName, inspectionId.toString()).getPdfBA();
				LOG.info("Got PDF from Azure store [✓] with fileName: "+ fileName);
				// 2 - Send PDF to MoveIt API to store for PS&R
	            moveITService.uploadPDFByteArraytoMoveItFolder(pdfByteArray, fileName);
	            LOG.info("Send the PDF to the MoveIT folder [✓]");
				// 3 - Send PDF to Box Email as attachment to Sunbelt per Brad's email.
	            emailUtil.sendEmailWithAttachmentByteArray(pdfByteArray, fileName, serialNumber, customer.getNotification_email()); 
	            LOG.info("Send email with attached PDF [✓]");
	            // 4 - Update inspection status in database
	         	LOG.info("Updating Inspection status and Audit tables.");
	         	//Update Inspection table with new status Id
				inspectionRepository.completeInspectionByInspectionId(inspectionId); //Removed since moved to submit , fileName);
				//Update Inspection Status Audit table
				inspectionStatusAuditRepository.save(inspectionStatusAudit);
				LOG.info("Both Inspection status and Audit tables updated successfully. [✓]");
				// 5 - Call Boomi/XA service to release hold on inspection in XA
	            boomiService.releasePIHoldInXA(serialNumber);
	            LOG.info("Released the PI Hold successfully. [✓]");
			}            
		} catch (Exception e) {				
			e.printStackTrace();
			LOG.error("Error executeCompleteInspectionExecutor. "+e.getMessage());
			String errorId = UUID.randomUUID().toString().replace("-", "");		    
		    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
		    errorCauses.add(new ErrorCauses(String.format(ERROR_MESSAGE, inspectionId, serialNumber, e.getMessage())));
		    ErrorResponse errorResponse = new ErrorResponse("INSP500", "errorMessage", "",
		        errorId, errorCauses, "Machine Data Service" + " - Inspection Complete");		  
			emailUtil.sendErrorCompleteAndSubmitInspectionEmail(String.format(ERROR_MESSAGE, inspectionId, serialNumber, e.getMessage()), errorResponse);			
		}
		watch.stop();
		LOG.info("Inspection Complete finished successfully. Took "+watch.getTotalTimeSeconds()+" seconds.");
	}
	
	@Async("completeStreamInspectionExecutor")
	@Transactional
	public CompletableFuture<Void> executeCompleteStreamInspectionExecutor(Consumer<StepUpdate> onUpdate, Long inspectionId, String auditorUsername) 
	{
		// Complete Inspection
		LOG.info("Starting Inspection Complete for inspectionId: "+ inspectionId);
		StopWatch watch = new StopWatch();
	    watch.start();
	    String serialNumber = "";
		try {
			onUpdate.accept(StepUpdate.of("START", "Starting Complete Inspection", 0));
			
			Optional<InspectionMachine> machineOpt;	
			InspectionCustomer customer;
			Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);			
			InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
			LOG.info("Getting all Inspection status and Audit info for later.");
			if(inspectionOpt.isPresent())
			{				
				long completeInspectionStatus = 3;				
				serialNumber = inspectionOpt.get().getSerial_number();
				inspectionStatusAudit.setInspection_id(inspectionId);
				inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());	
				inspectionStatusAudit.setTo_inspection_status_id(completeInspectionStatus);
				inspectionStatusAudit.setAuditor_username(auditorUsername);
				inspectionStatusAudit.setComment("The inspection has been completed and marked closed.");	
				LOG.info("Getting Machine details here for both PDF generation and updating inspection table with PDF file name.");
				onUpdate.accept(StepUpdate.of("STEP", "Getting Inspection Details...", 15));
				machineOpt = inspectionMachineRepository.findById(serialNumber);
				customer = inspectionCustomerRepository.findById(inspectionOpt.get().getCustomer_number()).get();
			}else {
				throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
			}
			// 1 - Get PDF from AZ Storage
			String fileName = serialNumber+"_"+machineOpt.get().getCustomer_asset_number()+"_"+machineOpt.get().getModel_name()+".pdf";
			byte[] pdfByteArray = storageService.getInspectionPDFFromAZStorage(fileName, inspectionId.toString()).getPdfBA();
			LOG.info("Got PDF from Azure store [✓] with fileName: "+ fileName);
			onUpdate.accept(StepUpdate.of("STEP", "Getting PDF from Azure...", 30));
			// 2 - Send PDF to MoveIt API to store for PS&R
            moveITService.uploadPDFByteArraytoMoveItFolder(pdfByteArray, fileName);
            LOG.info("Send the PDF to the MoveIT folder [✓]");
            onUpdate.accept(StepUpdate.of("STEP", "Sending PDF to MOVEit...", 50));
			// 3 - Send PDF to Box Email as attachment to Sunbelt per Brad's email.
            emailUtil.sendEmailWithAttachmentByteArray(pdfByteArray, fileName, serialNumber, customer.getNotification_email()); 
            LOG.info("Send email with attached PDF [✓]");
            onUpdate.accept(StepUpdate.of("STEP", "Sending email attachement...", 65));
            // 4 - Update inspection status in database
         	LOG.info("Updating Inspection status and Audit tables.");
         	//Update Inspection table with new status Id
			inspectionRepository.completeInspectionByInspectionId(inspectionId); //Removed since moved to submit , fileName);
			onUpdate.accept(StepUpdate.of("STEP", "Updating the inspection status in database...", 75));
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(inspectionStatusAudit);
			LOG.info("Both Inspection status and Audit tables updated successfully. [✓]");
			onUpdate.accept(StepUpdate.of("STEP", "Releasing Hold on machine in XA...", 85));
			// 5 - Call Boomi/XA service to release hold on inspection in XA
            boomiService.releasePIHoldInXA(serialNumber);
            LOG.info("Released the PI Hold successfully. [✓]");
            watch.stop();
    		LOG.info("Inspection Complete finished successfully. Took "+watch.getTotalTimeSeconds()+" seconds.");
  
            onUpdate.accept(StepUpdate.of("DONE", "Complete Inspection was successful!", 100));
            return CompletableFuture.completedFuture(null);
		} catch (Exception e) {				
			e.printStackTrace();
			LOG.error("Error executeCompleteInspectionExecutor. "+e.getMessage());
			String errorId = UUID.randomUUID().toString().replace("-", "");		    
		    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
		    errorCauses.add(new ErrorCauses(String.format(ERROR_MESSAGE, inspectionId, serialNumber, e.getMessage())));
		    ErrorResponse errorResponse = new ErrorResponse("INSP500", "errorMessage", "",
		        errorId, errorCauses, "Machine Data Service" + " - Inspection Complete");		  
			emailUtil.sendErrorCompleteAndSubmitInspectionEmail(String.format(ERROR_MESSAGE, inspectionId, serialNumber, e.getMessage()), errorResponse);
			onUpdate.accept(StepUpdate.of("ERROR", e.getMessage(), -1));
		    var cf = new CompletableFuture<Void>();
		    cf.completeExceptionally(e);
		    return cf;
		}				
	}
	
	@Async("loadMachinesForInspectionExecutor")
	public void executeLoadMachinesExecutor() 
	{
		if(serviceConfig.isLoadMachinesEnabled())
		{
			LOG.info("Starting loadPDIMachines");
			StopWatch stopWatchLocationLoop = new StopWatch("loadPDIMachines - Locations Stopwatch");
			int succesfulAddCounter = 0;
			int succesfulAlreadyHaveCounter = 0;
			List<PDIMachine> machinesFailureList = new ArrayList<PDIMachine>();
			
			// Step 1: Get list of machines by location
			Iterable<Location> locations = locationRepository.findAll();		
			
			// Step 2: Loop over locations and for each call getAllPDIMachines()
			for (Location location : locations)
			{
				LOG.info("Looping over location: " + location.getLocation_code());
				
				stopWatchLocationLoop.start("Get All Machines by location "+location.getLocation_code());				
				GetPDIMachineResponse response = boomiService.getAllPDIMachines("", location.getLocation_code());
				
				if (StringUtils.isNotEmpty(response.getErrorDescription()))
				{
					LOG.error("Error calling Boomi");
				}			
				
				// Step 3: Loop over each machine, call getPDIMachine for configurations and then call sp_AddUpdatePDIMachine()
				for (PDIMachine pdiMachine : response.getPdiMachineList())
				{
					if (StringUtils.isBlank(pdiMachine.getCustomerAssetNumber()) || StringUtils.isBlank(pdiMachine.getShipToNumber()) || ZERO_SHIP_TO.equals(pdiMachine.getShipToNumber()))
					{
						LOG.info("Customer Asset Number and/or ShipTo Number are missing. Serial Number: "+ pdiMachine.getSerialNumber());
					}
					else
					{
						if (StringUtils.isNotBlank(pdiMachine.getMachineStatus()) && (pdiMachine.getMachineStatus().equals(CUSTI) || pdiMachine.getMachineStatus().equals(PDITD)))
						{
							//TODO - Consider checking customer number here, should be rare but should match at least a value in Customer table.
							PDIMachine pdiMachineWConfig = new PDIMachine();
							try
							{
								pdiMachineWConfig = boomiService.getPDIMachine(pdiMachine.getSerialNumber(), pdiMachine.getDepartment());
								if (pdiMachineWConfig.getSerialNumber() != null)
								{
									InspectionAuditLog log = sqlService.exec_sp_AddUpdatePDIMachines(pdiMachineWConfig);
									LOG.info(log.toString());
									if(log.getLog_error_code().equals(NO_PROD_CODE_FOUND))
									{
										emailUtil.sendInspectionLoadMachineEmailNoProductCode(log.getLog_message());
									}else if(log.getLog_error_code().equals(NOTHING_UPDATED))
									{
										succesfulAlreadyHaveCounter++;
									}else 
									{
										succesfulAddCounter++;
									}
								}
								else 
								{
									LOG.warn("pdiMachineWConfig was null after calling Boomi with the following. serialNumber: "+pdiMachine.getSerialNumber()+", location-department: "+pdiMachine.getDepartment());                  
								}
								
							} catch (Exception ex)
							{
								LOG.error("Error when trying to call Boomi and call exec_sp_AddUpdatePDIMachines(). pdiMachineWConfig: "+pdiMachineWConfig.toString());								
								machinesFailureList.add(pdiMachine);
							}
						}
						else
						{
							LOG.info(String.format("Machine status for serial number %s does not match CUSTI, CINST, or PDITD", pdiMachine.getSerialNumber()));
						}				
					}
				}
				stopWatchLocationLoop.stop();
			}		
			LOG.info("Total Machines Added: " + succesfulAddCounter);
			LOG.info("Total Machines No Change: " + succesfulAlreadyHaveCounter);
			LOG.info("Total Machine Failures: " + machinesFailureList.size());
			LOG.info("Total time: " + stopWatchLocationLoop.getTotalTimeSeconds() + " seconds");
			if (machinesFailureList.size() > 0) {
				//Send email with job run details.
				emailUtil.sendInspectionLoadMachineEmail(machinesFailureList);
			}
		} 
		else 
		{
			LOG.info("Load Machine kicked off, but is disable.");
		}
	}
	
	@Async("updateAConfigMachinesExecutor")
	public void updateAConfigForAllMachines()
	{
		Iterable<InspectionMachine> machines = inspectionMachineRepository.findAll();
		LOG.info("Updating A Configs for all machines...");
		for (InspectionMachine machine : machines)
		{
			try
			{
				InspectionMachineAConfig machineAConfig = boomiService.getMachineDetailsAConfiguration(machine.getSerial_number());
				LOG.info("Found A Configs for serialNumber: "+ machine.getSerial_number());
				StringBuffer configurationSB = new StringBuffer("");
				for (MachineAConfig aConfig : machineAConfig.getAConfiguration())
				{
					configurationSB.append(aConfig.getClassDescription()+", ");
				}
				// Remove the last 2 characters to account for the extra comma space
				configurationSB.delete(configurationSB.length() - 2, configurationSB.length());
				machine.setConfiguration(configurationSB.toString());
				inspectionMachineRepository.save(machine);
				LOG.info("Updates A Configs for to: "+ configurationSB.toString());
			} 
			catch (Exception e)
			{
				LOG.error("Error updating A Configs for serialNumber: "+ machine.getSerial_number());
			}
		}
		LOG.info("All machine A Configs updated!");
	}
	
	@Async("cleanUpOlderInspectionsExecutor")
	public void cleanUpOlderInspections()
	{
		if(serviceConfig.isCleanUpJobEnabled())
		{
			LOG.info("Clean Up for all older Inspections...");
			Integer statusCode = sqlService.exec_sp_CleanUpOlderInspections();
			LOG.info("Clean Up finished with statusCode: " + statusCode);
		}
		else 
		{
			LOG.info("Clean Up Job kicked off, but is disable.");
		}
	}
	
	
	@Async("submitInspectionExecutor")
	@Transactional
	public void executeSubmitInspectionExecutorExecutor(CompleteSubmitInspectionRequest submitInspectionRequest) 
	{
		LOG.info("Calling submitInspectionById for inspectionId: "+ submitInspectionRequest.getInspectionId());
		long inspectionStatusPending = 2;
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(submitInspectionRequest.getInspectionId());
		if(inspectionOpt.isPresent())
		{
			if (inspectionOpt.get().getInspection_status_id().intValue() ==  3)
			{
				LOG.warn("Inspector is trying to submit an inspection that has already been closed.");
			}
			else
			{
				LOG.info("Found inspection in database for inspectionId: "+ submitInspectionRequest.getInspectionId());
				InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
				inspectionStatusAudit.setTo_inspection_status_id(inspectionStatusPending);
				inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());			
				inspectionStatusAudit.setInspection_id(submitInspectionRequest.getInspectionId());
				inspectionStatusAudit.setInspector_username(submitInspectionRequest.getUsername());
				inspectionStatusAudit.setComment(INSPECTION_SUBMIT_COMMENT);			
				try 
				{				
					//Prepping for generating the PDF file
					String serialNumber = "";
					Long inspectionPlanId;				
					inspectionPlanId = inspectionOpt.get().getInspection_status_id();
					serialNumber = inspectionOpt.get().getSerial_number();
					LOG.info("Getting inspection machine by serialNumber: "+ serialNumber);
					InspectionMachine machine = inspectionMachineRepository.findById(serialNumber).get();
					LOG.info("Getting customer by customerNumber: "+ machine.getCustomer_number());
					InspectionCustomer customer = inspectionCustomerRepository.findById(machine.getCustomer_number()).get();				
					// 1 - Generate PDF using FOP XSLT
					LOG.info("Generate PDF...");
					String fileName = serialNumber+"_"+machine.getCustomer_asset_number()+"_"+machine.getModel_name()+".pdf";
					byte[] pdfByteArray =  pdfUtil.generateMpdiPdfByteArray(machine, submitInspectionRequest.getInspectionId(), serialNumber, inspectionPlanId, customer);
					// 2 - Send PDF to Azure storage
					LOG.info("Storing PDF in Azure storage...");
			        storageService.uploadPDFByteArrayToAZStorage(fileName, pdfByteArray, String.valueOf(submitInspectionRequest.getInspectionId()));
					// 3 - Update Inspection table with new status Id And FileName
			        LOG.info("Updating inspection table with fileName and updating status to pending...");
			        inspectionRepository.submitInspectionByInspectionId(submitInspectionRequest.getInspectionId(), fileName);
			        // 4 - Update Inspection audit on this inspection status update
			        LOG.info("Updating inspection audit table since the status is changing...");
					inspectionStatusAuditRepository.save(inspectionStatusAudit);
					// 5 - Send email to Inspection Admins
					emailUtil.sendInspectionSubmittedEmailToAdmins(serialNumber, submitInspectionRequest.getInspectionId());
					LOG.info("Finished successfully for submitInspectionById for inspectionId: "+ submitInspectionRequest.getInspectionId());
				} catch (IOException | SAXException | TransformerException e) {				
					e.printStackTrace();
					LOG.error("Error executeSubmitInspectionExecutorExecutor. "+e.getMessage());
					String errorId = UUID.randomUUID().toString().replace("-", "");		    
				    List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
				    errorCauses.add(new ErrorCauses(String.format(ERROR_MESSAGE_SUBMIT, submitInspectionRequest.getInspectionId(), e.getMessage())));
				    ErrorResponse errorResponse = new ErrorResponse("INSP500", "errorMessage", "",
				        errorId, errorCauses, "Machine Data Service" + " - Inspection Complete");		  
					emailUtil.sendErrorCompleteAndSubmitInspectionEmail(String.format(ERROR_MESSAGE_SUBMIT, submitInspectionRequest.getInspectionId(), e.getMessage()), errorResponse);
				}
			}
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+submitInspectionRequest.getInspectionId());
		}		
	}
	
	@Async("syncMachineDetailsWithXAExecutor")
	public void executeSyncMachineDetailsWithXAExecutor() 
	{
		StopWatch stopWatchLocationLoop = new StopWatch("SyncMachineDetailsWithXA - Stopwatch");
		stopWatchLocationLoop.start("SyncMachineDetailsWithXA - Start");
		LOG.info("Machine update started.");
		// 1 - Call DB, get list of machines where XA_Status does not equal SHIPD
		List<InspectionMachineSlimView> machinesNotShipped = inspectionMachineRepository.getAllMachinesNotShipped();
	
		// 2 - Loop over machine list
		for (InspectionMachineSlimView machineSlim : machinesNotShipped)
		{
			try
			{
				// 3 - Call Boomi GetMachineDetail 
				InspectionMachineAConfig machineAConfig = boomiService.getMachineDetailsAConfiguration(machineSlim.getSerial_number());
				LOG.info("Found A Configs for serialNumber: "+ machineSlim.getSerial_number());
				String status = machineAConfig.getCurrentStatus();
				
				// 4 - Check if all 4 fields (salesChangeCompany, salesChangeQuote, etc. in screen shot) have values which indicates Pending Sales Change "Status"
				if (!machineAConfig.getSalesChangeCompany().equals(ZERO_SALES_CHANGE) &&  !machineAConfig.getSalesChangeLineItemSequence().equals(ZERO_SALES_CHANGE) 
						&& machineAConfig.getSalesChangeOrderType() != null && machineAConfig.getSalesChangeQuote() != null)
				{
					LOG.info("Pending sales change for serialNumber: "+ machineSlim.getSerial_number());
					// Pending Sales Change, override status to SCTRN (Instransit Finished Goods)
					status = SCTRN;
				}
				
				StringBuffer configurationSB = new StringBuffer("");
				for (MachineAConfig aConfig : machineAConfig.getAConfiguration())
				{
					configurationSB.append(aConfig.getClassDescription()+", ");
				}
				// Remove the last 2 characters to account for the extra comma space
				configurationSB.delete(configurationSB.length() - 2, configurationSB.length());
				// 4 - Call Machine Update with Config and XA_Status values
				inspectionMachineRepository.updateMachineStatusAndConfig(machineSlim.getSerial_number(), status, configurationSB.toString());
				LOG.info("Update status to: "+status+" A Configs for to: "+ configurationSB.toString() +" for serial number: "+ machineSlim.getSerial_number()); 
				
			} 
			catch (Exception e)
			{
				LOG.error("Error updating A Configs for serialNumber: "+ machineSlim.getSerial_number());
			}
		}
		stopWatchLocationLoop.stop();
		 
		/*
		 * Pending status:
		 *  "salesChangeCompany": "1",
		    "salesChangeLineItemSequence": "100",
		    "salesChangeOrderType": "2",
		    "salesChangeQuote": "1045593",
		 * 
		 * SACHG status:
		 *  "salesChangeCompany": "0",
		    "salesChangeLineItemSequence": "0",
		    "salesChangeOrderType": null,
		    "salesChangeQuote": null,
		 * 
		 */
		
		// Add searching restricted if they have the Pending Sales Change flag set or have a status of SACHG or SCTRN.
		LOG.info("Machine update completed.");
		LOG.info("Total Update time: " + stopWatchLocationLoop.getTotalTimeSeconds() + " seconds");
	}
	
	public record StepUpdate(String type, String message, int progress, String at) 
	{
		 public static StepUpdate of(String type, String message, int progress) 
		 {
		   return new StepUpdate(type, message, progress, Instant.now().toString());
		 }
	}
}
