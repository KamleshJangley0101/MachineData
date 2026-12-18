package com.jlg.machine.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.inspection.defect.Components;
import com.jlg.inspection.defect.Defect;
import com.jlg.inspection.defect.DefectType;
import com.jlg.inspection.defect.JamesFullDefectTree;
import com.jlg.inspection.defect.ProductTypes;
import com.jlg.inspection.defect.SubComponents;
import com.jlg.inspection.dto.DefectTree;
import com.jlg.inspection.dto.GetInspectionByIdResponse;
import com.jlg.inspection.dto.Inspection;
import com.jlg.inspection.dto.InspectionAuditLog;
import com.jlg.inspection.dto.InspectionItemDetail;
import com.jlg.inspection.dto.InspectionItemDetailComment;
import com.jlg.inspection.dto.InspectionMachine;
import com.jlg.inspection.dto.InspectionStatusAudit;
import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.dto.RejectInspectionItemDetail;
import com.jlg.inspection.dto.RejectInspectionRequest;
import com.jlg.inspection.dto.RejectInspectionResponse;
import com.jlg.inspection.dto.ReleasePIHoldResponse;
import com.jlg.inspection.repository.DefectTreeRepository;
import com.jlg.inspection.repository.InspectionItemDetailCommentRepository;
import com.jlg.inspection.repository.InspectionItemDetailRepository;
import com.jlg.inspection.repository.InspectionItemRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionMachineSlimView;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.machine.dto.ClusterGetLocalMachineRequest;
import com.jlg.machine.dto.ClusterMachine;
import com.jlg.machine.dto.GetPDIMachineResponse;
import com.jlg.machine.dto.PDIMachine;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.util.EmailUtilCore;
import com.jlg.machine.util.pdf.PdfUtil;

@Service
public class InspectionService {
	
	private static Logger LOG = LoggerFactory.getLogger(InspectionService.class);	
	private static final String REJECTED = "Rejected";
	private static final String INSPECTION_REJECTION_COMMENT = "The inspection was rejected due to issues with the Item Details submitted.";
	private static final String HOLD_ERROR_TITLE = "Error with calling Boomi to release the hold";
	private static final String HOLD_ERROR_DESCRIPTION = "An Error occurred when calling Boomi to release the hold. %s";
	private static final String ADMIN_DEFECT_COMPOSITE_CODE = "1-11111-162-396-10004";
	private static final String CUSTI = "CUSTI";
	private static final String CINST = "CINST";
	private static final String PDITD = "PDITD";
	private static final String ZERO_SHIP_TO = "00000000";
	private static final String NO_PROD_CODE_FOUND = "INSP001";
	private static final String NOTHING_UPDATED = "INSP203";
	private static final Long HOURMETER_ITEM_ID = Long.valueOf(2);
	
	
	@Autowired InspectionRepository inspectionRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionItemDetailRepository inspectionItemDetailRepository;
	@Autowired InspectionItemRepository inspectionItemRepository;
	@Autowired InspectionItemDetailCommentRepository inspectionItemDetailCommentRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired DefectTreeRepository defectTreeRepository;
	@Autowired AzureStorageService storageService;
	@Autowired ClusterService clusterService;
	@Autowired AzureSqlService sqlService;
	@Autowired BoomiService boomiService;
	@Autowired EmailUtilCore emailUtil;
	@Autowired PdfUtil pdfUtil;
	
	public InspectionStatusAudit updateInspectionStatusByInspectionId(InspectionStatusAudit inspectionStatusAudit) 
	{
		LOG.info("updateInspectionStatusByInspectionId");
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionStatusAudit.getInspection_id());
		if(inspectionOpt.isPresent())
		{
			inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(inspectionStatusAudit.getInspection_id(), inspectionStatusAudit.getTo_inspection_status_id());
			//Update Inspection Status Audit table
			return inspectionStatusAuditRepository.save(inspectionStatusAudit);
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionStatusAudit.getInspection_id());
		}
	}
	
	public MachineInspectionItemDetail updateInspectionItemDetail(MachineInspectionItemDetail inspectionItemDetailRequest) 
	{
		LOG.info("Calling updateInspectionItemDetail");
		// Using the Load & Save Approach pattern		
		Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(inspectionItemDetailRequest.getInspectionItemDetailId());
		 if (itemDetailOptional.isPresent()) 
		 {
			 InspectionItemDetail itemDetail = itemDetailOptional.get(); 
			 //The only fields that could be updated are inspectionItemStatusId, defectCompositeCode. 
			 // !! The inspectionItemDetailImgName field should be updated on Image update endpoint, not this one.
			 if(inspectionItemDetailRequest.getStatusId() != null) {
				 itemDetail.setInspection_item_status_id(inspectionItemDetailRequest.getStatusId());
			 }
			 Defect defect = inspectionItemDetailRequest.getDefect();
			 if(defect != null && defect.getProductTypeId() != 0 && defect.getComponentId() != 0 && defect.getSubComponentId() != 0 && defect.getDefectTypeId() != 0)
			 {
				 Long latestDefectTreeVersion = defectTreeRepository.getLatestDefectVersionNumber();
				 String baseCode = "%s-%s-%s-%s-%s";
				 String defectCompositeCode = String.format(baseCode, latestDefectTreeVersion,  defect.getProductTypeId() , defect.getComponentId(), defect.getSubComponentId(), defect.getDefectTypeId());			
				 itemDetail.setDefect_composite_code(defectCompositeCode);
			 }
			 if(StringUtils.isNotBlank(inspectionItemDetailRequest.getInputValue())) {
				 itemDetail.setInspection_item_detail_input_value(inspectionItemDetailRequest.getInputValue());
				 if(itemDetail.getInspection_item_id() == HOURMETER_ITEM_ID) {					 
					 Optional<Inspection> inspectionOpt = inspectionRepository.findById(itemDetail.getInspection_id());
					 String serialNumber = inspectionOpt.get().getSerial_number();
					 inspectionMachineRepository.updateMachineHoursBySerialNumber(inspectionItemDetailRequest.getInputValue(), serialNumber); 
				 }
			 }
			 
			 inspectionItemDetailRepository.save(itemDetail);
			 inspectionItemDetailRequest.setSequence(itemDetail.getSequence());
			 return inspectionItemDetailRequest;
		  } else {
		      throw new NotFoundException("No record found for Inspection Item Detail Id: "+inspectionItemDetailRequest.getInspectionItemDetailId());
		  }			
	}
	
	public MachineInspectionItemDetail upsertInspectionItemDetailWithImage(MultipartFile file, MachineInspectionItemDetail data) 
	{
        LOG.info("upsertInspectionItemDetailWithImage");  	        
        //Update ItemDetail record using Load & Save Approach pattern
        Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(data.getInspectionItemDetailId());
        InspectionItemDetail itemDetail;
   		if (itemDetailOptional.isPresent()) {
   			 itemDetail = itemDetailOptional.get();
   		} 
   		else {
   		      throw new NotFoundException("No record found for Inspection Item Detail Id: "+data.getInspectionItemDetailId());
   		}	   		 
        //Add Image to AZ Storage
        String fileName = storageService.uploadFileToAZStorage(file, String.valueOf(itemDetail.getInspection_id()), String.valueOf(itemDetail.getInspection_item_detail_id()));
        itemDetail.setInspection_item_detail_img_name(fileName);
			 
		if(data.getStatusId() != null) {
			itemDetail.setInspection_item_status_id(data.getStatusId());
		}
		Defect defect = data.getDefect();
		if (defect != null)
		{
			if(defect.getProductTypeId() != 0 && defect.getComponentId() != 0 && defect.getSubComponentId() != 0 && defect.getDefectTypeId() != 0)
			 {
				 Long latestDefectTreeVersion = defectTreeRepository.getLatestDefectVersionNumber();
				 String baseCode = "%s-%s-%s-%s-%s";
				 String defectCompositeCode = String.format(baseCode, latestDefectTreeVersion,  defect.getProductTypeId() , defect.getComponentId(), defect.getSubComponentId(), defect.getDefectTypeId());			
				 itemDetail.setDefect_composite_code(defectCompositeCode);
			 }
		}
		
		inspectionItemDetailRepository.save(itemDetail);
		return data;
	}
	
	public void deleteInspectionItemDetailImageFromDB(Long inspectionItemDetailId) 
	{
        LOG.info("upsertInspectionItemDetailWithImage");  	        
        //Update ItemDetail record using Load & Save Approach pattern
        Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(inspectionItemDetailId);
        InspectionItemDetail itemDetail;
   		if (itemDetailOptional.isPresent()) {
   			 itemDetail = itemDetailOptional.get();
   		} 
   		else {
   		      throw new NotFoundException("No record found for Inspection Item Detail Id: "+inspectionItemDetailId);
   		}
   		// Delete reference to image in DB.
   		itemDetail.setInspection_item_detail_img_name("");
		inspectionItemDetailRepository.save(itemDetail);
	}
	
	public List<InspectionItemDetailComment> getItemDetailCommentsByItemDetailId(Long inspectionItemDetailId) 
	{		
		LOG.info("getItemDetailCommentsByItemDetailId");	
		return inspectionItemDetailCommentRepository.findItemDetailCommentsByItemDetailIdDesc(inspectionItemDetailId);				
	}
	
	public List<MachineInspectionItemDetail> getItemDetailCommentsForAllItemDetailsByInspectionId(Long inspectionId) 
	{
		LOG.info("getItemDetailCommentsForAllItemDetailsByInspectionId");
		StopWatch watch = new StopWatch();
		watch.start();
		List<MachineInspectionItemDetail> machineInspectionItemDetails = sqlService.exec_sp_GetInspectionItemDetailsByInspId(inspectionId);
		//Loop over each item detail and get any/all comments and set to itemDetail object
		for (MachineInspectionItemDetail inspectionItemDetail : machineInspectionItemDetails)
		{			
			List<InspectionItemDetailComment> inspectionItemDetailComments = inspectionItemDetailCommentRepository.findItemDetailCommentsByItemDetailIdDesc(inspectionItemDetail.getInspectionItemDetailId());
			inspectionItemDetail.setComments(inspectionItemDetailComments);
		}
		watch.stop();
		LOG.info("getItemDetailCommentsForAllItemDetailsByInspectionId took : "+watch.getTotalTimeSeconds()+" seconds.");
		return machineInspectionItemDetails;
	}
	
	public List<InspectionStatusAudit> getInspectionStatusAuditById(Long inspectionStatusAuditId, Long inspectionId) 
	{ 
		LOG.info("getInspectionStatusAuditById");
		if (inspectionStatusAuditId != null)
		{
			List<InspectionStatusAudit> inspectionStatusAuditList = new ArrayList<InspectionStatusAudit>();
			inspectionStatusAuditList.add(inspectionStatusAuditRepository.findById(inspectionStatusAuditId).get());
			return  inspectionStatusAuditList; 
		}else 
		{
			return  inspectionStatusAuditRepository.findAllInspectionStatusAuditsByInspectionIdDesc(inspectionId);
		}
	}
	
	public GetPDIMachineResponse getPDIMachines(String serialNumber, String location) 
	{ 
		LOG.info("getPDIMachines");
		GetPDIMachineResponse response = new GetPDIMachineResponse();
		if (StringUtils.isBlank(serialNumber))
		{
			response = boomiService.getAllPDIMachines(serialNumber, location);
		} 
		else 
		{
			PDIMachine pdiMachine = boomiService.getPDIMachine(serialNumber, location);
			response.setPdiMachineToList(pdiMachine);
		}		
		return response;
	}
	
	
	public GetInspectionByIdResponse getInspectionById(Long inspectionId, int forMobile) 
	{ 
		LOG.info("getInspectionById");
		StopWatch watch = new StopWatch();
	    watch.start();
		GetInspectionByIdResponse response = new GetInspectionByIdResponse();
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);
		watch.stop();
		LOG.info("GetInspection took : "+watch.getTotalTimeSeconds()+" seconds.");
		if(inspectionOpt.isPresent())
		{
			Inspection inspection = inspectionOpt.get();
			watch = new StopWatch();
			watch.start();
			InspectionMachineSlimView machine = inspectionMachineRepository.getMachineDetailsSlim(inspection.getSerial_number());
			watch.stop();
			LOG.info("GetMachineDetailsSlim took : "+watch.getTotalTimeSeconds()+" seconds.");
			response.setInspectionId(inspection.getInspection_id());
			response.setInspectionStatusId(inspection.getInspection_status_id());
			response.setSerialNumber(machine.getSerial_number());
			response.setCustomerAssetNumber(machine.getCustomer_asset_number());
			response.setCustomerName(machine.getCustomer_name());
			response.setCustomerNumber(machine.getCustomer_number());
			response.setShipToNumber(machine.getShip_to_number());
			response.setLocation(machine.getDepartment());
			response.setXastatus(machine.getMachine_status());
			response.setConfiguration(machine.getConfiguration());
			response.setModel(machine.getModel_Name());
		}
		watch = new StopWatch();
		watch.start();
		//Get Machine by serialNumber 
		List<MachineInspectionItemDetail> machineInspectionItemDetails = sqlService.exec_sp_GetInspectionItemDetailsByInspId(inspectionId);
		watch.stop();
		LOG.info("exec_sp_GetInspectionById took : "+watch.getTotalTimeSeconds()+" seconds.");
		
		watch = new StopWatch();
		watch.start();
		sqlService.getItemDetailCommentsByItemDetailIds(machineInspectionItemDetails);
		watch.stop();
		LOG.info("Get All Item Detail Comments took : "+watch.getTotalTimeSeconds()+" seconds.");

		for (MachineInspectionItemDetail itemDetail : machineInspectionItemDetails) 
		{
			if(StringUtils.isNotBlank(itemDetail.getDefectCompositeCode()))
			{
				getDefectIdsByCompositeCode(itemDetail.getDefectCompositeCode(), itemDetail);
				itemDetail.setDefectCompositeCode(""); // Blank it out, so not shown in response
			}
			if (StringUtils.isBlank(itemDetail.getInputValue()) && (itemDetail.getInspectionItemId() == 2) && (forMobile == 1)) 
			{
				//Don't update with Cluster Value, only save what is sent back from the inspector using Mobile.
				ClusterMachine clusterMachine = clusterService.getSingleLocalMachineFromCluster(new ClusterGetLocalMachineRequest(response.getSerialNumber()));
				if (clusterMachine.getCopHrs() == null) {
					itemDetail.setInputValue("0.0");
				}else {
					//Upate inspection item detail with this found value.
					updateInspectionItemDetail(new MachineInspectionItemDetail(itemDetail.getInspectionItemDetailId(), clusterMachine.getCopHrs().toString()));
					itemDetail.setInputValue(clusterMachine.getCopHrs().toString());
				}
			}
		}
		InspectionStatusAudit auditResponse = inspectionStatusAuditRepository.getInspectorUsernameByInspectionId(inspectionId);
		if (auditResponse != null) {
			response.setInspectorUsername(auditResponse.getInspector_username()); 
		}		
		response.setInspectionItemDetails(machineInspectionItemDetails);
		response.setInspectionTotals(sqlService.exec_sp_GetInspectionTotalsById(inspectionId));		
		return response;
	}
	
	public RejectInspectionResponse rejectInspectionById(RejectInspectionRequest rejectInspectionRequest) 
	{ 
		LOG.info("Calling rejectInspectionById for inspectionId: "+ rejectInspectionRequest.getInspectionId());
		long itemDetailStatusReject = 2;
		long inspectionStatusRejected = 4;
		String auditorUsername = rejectInspectionRequest.getUsername();
		StringBuffer sbItemDetailFailComments = new StringBuffer();

		LOG.info("Loop over a list of rejected Item Details");
		for(RejectInspectionItemDetail rejectItemDetail : rejectInspectionRequest.getRejectInspectionItems()) 
		{
			 // Using the Load & Save Approach pattern		
			 Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(rejectItemDetail.getInspectionItemDetailId());
			 if (itemDetailOptional.isPresent()) 
			 {
				 InspectionItemDetail itemDetail = itemDetailOptional.get(); 
				 itemDetail.setInspection_item_status_id(itemDetailStatusReject); // Fail
				 //Using generic Admin defect composite code
				 itemDetail.setDefect_composite_code(ADMIN_DEFECT_COMPOSITE_CODE);				 
				 inspectionItemDetailRepository.save(itemDetail);
			  } else {
			      throw new NotFoundException("No record found for Inspection Item Detail Id: "+rejectItemDetail.getInspectionItemDetailId());
			  }	
			 
			 LOG.info("Add Item Detail Comment record with passed in comment along with the auditor username.");
			 InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
			 itemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
			 itemDetailComment.setInspection_item_detail_id(rejectItemDetail.getInspectionItemDetailId());
			 itemDetailComment.setUsername(rejectInspectionRequest.getUsername());
			 itemDetailComment.setComment(rejectItemDetail.getComment());			
			 inspectionItemDetailCommentRepository.save(itemDetailComment);
			 sbItemDetailFailComments.append("InspectionItemDetailId: ");
			 sbItemDetailFailComments.append(rejectItemDetail.getInspectionItemDetailId());
			 sbItemDetailFailComments.append(" Comment: ");
			 sbItemDetailFailComments.append(rejectItemDetail.getComment());
			 sbItemDetailFailComments.append(". ");
		}
		
		LOG.info("Finally update the inspection status to Rejected");
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(rejectInspectionRequest.getInspectionId());
		if(inspectionOpt.isPresent())
		{
			InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
			inspectionStatusAudit.setTo_inspection_status_id(inspectionStatusRejected);
			inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());			
			inspectionStatusAudit.setInspection_id(rejectInspectionRequest.getInspectionId());
			inspectionStatusAudit.setAuditor_username(auditorUsername);
			inspectionStatusAudit.setComment(INSPECTION_REJECTION_COMMENT+ " "+sbItemDetailFailComments.toString()); //If Inspection Reject comment is passed, set to that.			
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(rejectInspectionRequest.getInspectionId(), inspectionStatusRejected);
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(inspectionStatusAudit);
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+rejectInspectionRequest.getInspectionId());
		}		
		return new RejectInspectionResponse(rejectInspectionRequest.getInspectionId(), REJECTED);
	}
	
	
	
	public String getDefectDetailsByCompositeCode(String defectCompositeCode, DefectTree defectTree) throws JsonMappingException, JsonProcessingException
	{		
		Defect defect = new Defect();
		ObjectMapper objectMapper = new ObjectMapper();
		String defectS = "";
		String[] defectSA = defectCompositeCode.split("-");
		Integer treeVersion = Integer.parseInt(defectSA[0]);
		Integer productTypeId = Integer.parseInt(defectSA[1]);
		Integer componentId = Integer.parseInt(defectSA[2]);
		Integer subComponentId = Integer.parseInt(defectSA[3]);
		Integer defectId = Integer.parseInt(defectSA[4]);
			
		JamesFullDefectTree jamesDefectTree = objectMapper.readValue(defectTree.getTree_json(), JamesFullDefectTree.class);
		defect.setTreeVersion(treeVersion.longValue());
		
		//Product Type
		String productType = "";

		for(ProductTypes product : jamesDefectTree.getProductTypes())
		{
			if(productTypeId == product.getProductTypeId())
			{
				productType = product.getProductType();						
			}
		}
		defect.setProductType(productType);
		
		//Component
		String component = "";
		Map<Integer, List<Components>> componentsMap = jamesDefectTree.getComponents();
		List<Components> components = componentsMap.get(productTypeId);
		for(Components componentFind : components)
		{
			if(componentId == componentFind.getComponentId())
			{
				component = componentFind.getComponent();						
			}
		}
		defect.setComponent(component);	
		
		//SubComponent
		String subComponent = "";
		Map<Integer, List<SubComponents>> subComponentsMap = jamesDefectTree.getSubComponents();
		List<SubComponents> subComponents = subComponentsMap.get(componentId);
		for(SubComponents subComponentFind : subComponents)
		{
			if(subComponentId == subComponentFind.getSubComponentId())
			{
				subComponent = subComponentFind.getSubComponent();						
			}
		}
		defect.setSubComponent(subComponent);
		
		//DefectType
		String defectType = "";			
		Map<Integer, List<DefectType>> defectsMap = jamesDefectTree.getDefects();
		List<DefectType> defects = defectsMap.get(subComponentId);
		for(DefectType defectFind : defects)
		{
			if(defectId == defectFind.getDefectTypeId())
			{
				defectType = defectFind.getDefectType();						
			}
		}
		defect.setDefectType(defectType);
		
		defectS = objectMapper.writeValueAsString(defect);
		return defectS;
	}
	
	public MachineInspectionItemDetail buildItemDetail(InspectionItemDetail itemDetailRepo) 
	{
		MachineInspectionItemDetail itemDetailDTO = new MachineInspectionItemDetail();
		itemDetailDTO.setInspectionId(itemDetailRepo.getInspection_id());
		itemDetailDTO.setInspectionItemId(itemDetailRepo.getInspection_item_id());		
		itemDetailDTO.setInspectionItemDetailId(itemDetailRepo.getInspection_item_detail_id());
		itemDetailDTO.setImageName(itemDetailRepo.getInspection_item_detail_img_name());
		if(StringUtils.isBlank(itemDetailRepo.getInspection_item_detail_img_name())) {
			itemDetailDTO.setIsAttachedImage(0);
		}else {
			itemDetailDTO.setIsAttachedImage(1);
		}
		itemDetailDTO.setStatusId(itemDetailRepo.getInspection_item_status_id());
		itemDetailDTO.setSequence(itemDetailRepo.getSequence());
		itemDetailDTO.setInputValue(itemDetailRepo.getInspection_item_detail_input_value());
		String isInputRequired = inspectionItemRepository.findById(itemDetailRepo.getInspection_item_id()).get().getInput_required_flag();
		itemDetailDTO.setIsInputRequired(isInputRequired);
		
		if (StringUtils.isNotBlank(itemDetailRepo.getDefect_composite_code()))
		{
			getDefectIdsByCompositeCode(itemDetailRepo.getDefect_composite_code(), itemDetailDTO);
		}
		return itemDetailDTO;
	}
	
	private void getDefectIdsByCompositeCode(String defectCompositeCode, MachineInspectionItemDetail itemDetailDTO)
	{	
		String[] defectSA = defectCompositeCode.split("-");
		Defect defect = new Defect();
		defect.setTreeVersion(Long.parseLong(defectSA[0]));
		defect.setProductTypeId(Long.parseLong(defectSA[1]));
		defect.setComponentId(Long.parseLong(defectSA[2]));
		defect.setSubComponentId(Long.parseLong(defectSA[3]));
		defect.setDefectTypeId(Long.parseLong(defectSA[4]));
		itemDetailDTO.setDefect(defect);
	}
	
	public void rejectInspectionItemDetail(Long inspectionId) 
	{	
		List<InspectionItemDetail> itemDetails = inspectionItemDetailRepository.getItemDetailsByInspectionId(inspectionId.toString());
		InspectionItemDetail itemDetail = itemDetails.get(itemDetails.size() - 1);
		LOG.info("RejectInspectionItemDetail for lastInspectionItemDetail = "+itemDetail.getInspection_item_detail_id());
		
		itemDetail.setInspection_item_status_id(Long.valueOf(2)); // Fail
		itemDetail.setDefect_composite_code("1-17-162-396-10004"); //Defect Tree Code is Required 	 		 
		inspectionItemDetailRepository.save(itemDetail);
		LOG.info("Updated inspection item detail status to fail [✓]");
		 
		 LOG.info("Add Item Detail Comment record with passed in comment along with the auditor username.");
		 InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
		 itemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
		 itemDetailComment.setInspection_item_detail_id(itemDetail.getInspection_item_detail_id());
		 itemDetailComment.setUsername("systemAuditor@jlg.com");
		 itemDetailComment.setComment("The inspection was rejected due to issues with a blurry picture.");			
		 inspectionItemDetailCommentRepository.save(itemDetailComment);
		 LOG.info("Updated inspection item detail comments to fail [✓]");
		 
		 LOG.info("Finally update the inspection status to Rejected");
		 Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);
		 if(inspectionOpt.isPresent())
		 {
			InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
			inspectionStatusAudit.setTo_inspection_status_id(Long.valueOf(4));
			inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());			
			inspectionStatusAudit.setInspection_id(inspectionId);
			inspectionStatusAudit.setAuditor_username("systemAuditor@jlg.com");
			inspectionStatusAudit.setComment(INSPECTION_REJECTION_COMMENT+ " The inspection was rejected due to issues with a blurry picture."); 			
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(inspectionId, Long.valueOf(4));
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(inspectionStatusAudit);
		 }else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		 }
	  }
	
	public Long createNewInspectionForExistingMachine(String serialNumber)
	{
		Optional<InspectionMachine> inspectionMachineOpt = inspectionMachineRepository.findById(serialNumber);
		 if(inspectionMachineOpt.isPresent())
		 {
			Integer newInspectionId = sqlService.exec_sp_CreateNewInspectionForExistingMachine(serialNumber);
			LOG.info("Created new inspection for serialNumber: " + serialNumber);
			return 	newInspectionId.longValue();	 
		 }else 
		 {
			throw new NotFoundException("No record found for Serial Number: "+serialNumber);
		 }
	}
	
	public ReleasePIHoldResponse releasePIHold(String serialNumber)
	{
		try
		{
			ReleasePIHoldResponse holdResponse = boomiService.releasePIHoldInXA(serialNumber);
			return holdResponse;
		} catch (Exception e) {
			LOG.error("Service Error throw exception: "+ e.getMessage());
	        e.printStackTrace();
	        return new ReleasePIHoldResponse(generateUuid(), false, HOLD_ERROR_TITLE, String.format(HOLD_ERROR_DESCRIPTION, e.getMessage()));
		}
	}
	
	public boolean loadSinglePDIMachine(String serialNumber)
	{
		PDIMachine pdiMachineWConfig = new PDIMachine();
		pdiMachineWConfig = boomiService.getPDIMachine(serialNumber, "");
		if (StringUtils.isBlank(pdiMachineWConfig.getCustomerAssetNumber()) || StringUtils.isBlank(pdiMachineWConfig.getShipToNumber()) || ZERO_SHIP_TO.equals(pdiMachineWConfig.getShipToNumber()))
		{
			LOG.info("Customer Asset Number and/or ShipTo Number are missing. Serial Number: "+ pdiMachineWConfig.getSerialNumber());
			return false;
		}
		else
		{
			if (StringUtils.isNotBlank(pdiMachineWConfig.getMachineStatus()) && (
					pdiMachineWConfig.getMachineStatus().equals(CINST) || pdiMachineWConfig.getMachineStatus().equals(CUSTI) || pdiMachineWConfig.getMachineStatus().equals(PDITD)
				))
			{
				
				try
				{										
					InspectionAuditLog log = sqlService.exec_sp_AddUpdatePDIMachines(pdiMachineWConfig);
					LOG.info(log.toString());
					if(log.getLog_error_code().equals(NO_PROD_CODE_FOUND))
					{
						emailUtil.sendInspectionLoadMachineEmailNoProductCode(log.getLog_message());
						return false;
					}else if(log.getLog_error_code().equals(NOTHING_UPDATED))
					{
						return true;
					}else 
					{
						return true;
					}
				} catch (Exception ex)
				{
					LOG.error("Error when trying to call Boomi and call exec_sp_AddUpdatePDIMachines(). pdiMachineWConfig: "+pdiMachineWConfig.toString());								
					return false;
				}
			}
			else
			{
				LOG.info(String.format("Machine status for serial number %s does not match CUSTI, CINST, or PDITD", pdiMachineWConfig.getSerialNumber()));
				return false;
			}				
		}
	}
	
	public boolean loadSinglePDIMachineJSON(PDIMachine pdiMachineWConfig)
	{
		if (StringUtils.isBlank(pdiMachineWConfig.getCustomerAssetNumber()) || StringUtils.isBlank(pdiMachineWConfig.getShipToNumber()) || ZERO_SHIP_TO.equals(pdiMachineWConfig.getShipToNumber()))
		{
			LOG.info("Customer Asset Number and/or ShipTo Number are missing. Serial Number: "+ pdiMachineWConfig.getSerialNumber());
			return false;
		}
		else
		{
			if (StringUtils.isNotBlank(pdiMachineWConfig.getMachineStatus()) && (
					pdiMachineWConfig.getMachineStatus().equals(CINST) || pdiMachineWConfig.getMachineStatus().equals(CUSTI) || pdiMachineWConfig.getMachineStatus().equals(PDITD)
				))
			{
				
				try
				{										
					InspectionAuditLog log = sqlService.exec_sp_AddUpdatePDIMachines(pdiMachineWConfig);
					LOG.info(log.toString());
					if(log.getLog_error_code().equals(NO_PROD_CODE_FOUND))
					{
						emailUtil.sendInspectionLoadMachineEmailNoProductCode(log.getLog_message());
						return false;
					}else if(log.getLog_error_code().equals(NOTHING_UPDATED))
					{
						return true;
					}else 
					{
						return true;
					}
				} catch (Exception ex)
				{
					LOG.error("Error when trying to call Boomi and call exec_sp_AddUpdatePDIMachines(). pdiMachineWConfig: "+pdiMachineWConfig.toString());								
					return false;
				}
			}
			else
			{
				LOG.info(String.format("Machine status for serial number %s does not match CUSTI, CINST, or PDITD", pdiMachineWConfig.getSerialNumber()));
				return false;
			}				
		}
	}
	
	private String generateUuid() {
		 UUID uuid = UUID.randomUUID();
	     return uuid.toString();
	 }
}
