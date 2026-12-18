package com.jlg.machine.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.multipart.MultipartFile;

import com.jlg.inspection.dto.InspectionItemDetail;
import com.jlg.inspection.dto.InspectionItemDetailComment;
import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.repository.InspectionItemDetailCommentRepository;
import com.jlg.inspection.repository.InspectionItemDetailRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.machine.services.AzureSqlService;
import com.jlg.machine.services.AzureStorageService;
import com.jlg.machine.services.InspectionAsyncService;

@Service
public class PrepInspectionForSubmit {
	
	private static Logger LOG = LoggerFactory.getLogger(PrepInspectionForSubmit.class);

	@Autowired InspectionRepository inspectionRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired InspectionItemDetailRepository inspectionItemDetailRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionItemDetailCommentRepository inspectionItemDetailCommentRepository;
	@Autowired AzureSqlService sqlService;
	@Autowired AzureStorageService storageService;
	@Autowired InspectionAsyncService inspectionAsyncService;
	
	
	long inspectionStatusPending = 2;		
	String auditorUsername = "jphines.auditor@jlg.com";
	String inspectorUsername = "jphines.inspector@jlg.com";		
	
	public void prepInspectionForSubmit(Long inspectionId) 
	{
		try {
			updateInspectionItemDetails(inspectionId);
			//updateInspectionStatus(inspectionId);
		} catch (InterruptedException | IOException e) {
			LOG.error("Error with prepping inspection for complete. "+e.getLocalizedMessage());
			e.printStackTrace();
		}
	}
	
	private void updateInspectionItemDetails(Long inspectionId) throws InterruptedException, IOException 
	{	
		List<MachineInspectionItemDetail> machineInspectionItemDetails;
		//1-Take inspectionId and get all item details
		machineInspectionItemDetails = sqlService.exec_sp_GetInspectionItemDetailsByInspId(inspectionId);
		
		LOG.info("Got inspection item details [✓]");		
		//2-Loop over all items details with no picture and update status to Pass
		//3-Loop over all item details with pictures and update status to Pass
		
        // Convert the file to MultipartFile
        MultipartFile multipartFile = convertFileToMultipartFile();
        
		for (MachineInspectionItemDetail itemDetail : machineInspectionItemDetails)
		{
			if(itemDetail.getDescription().startsWith("Take picture")) 
			{
				//Item with image
				String fileName = storageService.uploadFileToAZStorage(multipartFile, String.valueOf(inspectionId), String.valueOf(itemDetail.getInspectionItemDetailId()));
				Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(itemDetail.getInspectionItemDetailId());
				itemDetailOptional.get().setInspection_item_detail_img_name(fileName);	
				itemDetailOptional.get().setInspection_item_status_id((long) 1);
	            inspectionItemDetailRepository.save(itemDetailOptional.get());
			}else 
			{
				//Item with NO image
				Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(itemDetail.getInspectionItemDetailId());
				itemDetailOptional.get().setInspection_item_status_id((long) 1);				
				inspectionItemDetailRepository.save(itemDetailOptional.get());
			}
			
			 InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
			 itemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
			 itemDetailComment.setInspection_item_detail_id(itemDetail.getInspectionItemDetailId());
			 itemDetailComment.setUsername(inspectorUsername);
			 itemDetailComment.setComment("The item detail passed inspection.");			
			 inspectionItemDetailCommentRepository.save(itemDetailComment);
			
		}
		LOG.info("Updated inspection item details to pass [✓]");
	}
	
	/* Not used, since moving PDF generation to on Submit instead of on complete.
	private void updateInspectionStatus(Long inspectionId) throws InterruptedException, IOException 
	{	
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);
		//4-Update Inspection Status to Review/Pending
		if(inspectionOpt.isPresent())
		{		
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(inspectionId, inspectionStatusPending);
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(new InspectionStatusAudit(inspectionId, inspectionOpt.get().getInspection_status_id(), inspectionStatusPending,
					inspectorUsername, "The inspection has been submitted to Pending/Review by inspector."));
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		}
		LOG.info("Updated inspection status to pending [✓]");
	}
	*/
	private static MultipartFile convertFileToMultipartFile() throws IOException {
        byte[] fileContent = getFileAsByteArray();
        return new MockMultipartFile("mPDI_Stock_Image", "mPDI_Stock_Image.png", "image/png", fileContent);
    }
	
	private static byte[] getFileAsByteArray() throws IOException {
        ClassPathResource resource = new ClassPathResource("mPDI_Stock_Image.png");
        InputStream inputStream = resource.getInputStream();
        return StreamUtils.copyToByteArray(inputStream);
    }

}
