package com.jlg.inspection.test;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.web.multipart.MultipartFile;

import com.jlg.inspection.dto.Inspection;
import com.jlg.inspection.dto.InspectionItemDetail;
import com.jlg.inspection.dto.InspectionItemDetailComment;
import com.jlg.inspection.dto.InspectionStatusAudit;
import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.repository.InspectionItemDetailCommentRepository;
import com.jlg.inspection.repository.InspectionItemDetailRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.machine.MachineDataApplication;
import com.jlg.machine.exceptions.NotFoundException;
import com.jlg.machine.services.AzureSqlService;
import com.jlg.machine.services.AzureStorageService;
import com.jlg.machine.services.InspectionAsyncService;

@SpringBootTest
@ContextConfiguration(classes = MachineDataApplication.class)
public class InspectionPrepForCompleteTest {
	private static Logger LOG = LoggerFactory.getLogger(InspectionPrepForCompleteTest.class);

	@Autowired InspectionRepository inspectionRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired InspectionItemDetailRepository inspectionItemDetailRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionItemDetailCommentRepository inspectionItemDetailCommentRepository;
	@Autowired AzureSqlService sqlService;
	@Autowired AzureStorageService storageService;
	@Autowired InspectionAsyncService inspectionAsyncService;
	
	List<MachineInspectionItemDetail> machineInspectionItemDetails;
	long inspectionId = 745;
	long lastInspectionItemDetailWithImage = 41017;
	long inspectionStatusPending = 2;		
	String auditorUsername = "jphines.auditor@jlg.com";
	String inspectorUsername = "jphines.inspector@jlg.com";		
	
	@Test
	public void testUpdateInspectionItemDetails() throws InterruptedException, IOException 
	{	
		//1-Take inspectionId and get all item details
		machineInspectionItemDetails = sqlService.exec_sp_GetInspectionItemDetailsByInspId(inspectionId);
		
		LOG.info("Got inspection item details [✓]");		
		assertTrue(machineInspectionItemDetails.size() > 0);
		//2-Loop over all items details with no picture and update status to Pass
		//3-Loop over all item details with pictures and update status to Pass
		File stockImage = new File("C:\\Temp\\mPDI_Stock_Image.png");
        // Convert the file to MultipartFile
        MultipartFile multipartFile = convertFileToMultipartFile(stockImage);
        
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
	            lastInspectionItemDetailWithImage = itemDetail.getInspectionItemDetailId();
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
		assertTrue(true);
	}
	
	@Test
	public void testUpdateInspectionStatus() throws InterruptedException, IOException 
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
		assertTrue(true);
	}
	
	@Test
	public void testRejectInspectionItemDetail() throws InterruptedException, IOException 
	{	
		LOG.info("testRejectInspectionItemDetail for lastInspectionItemDetailWithImage = "+lastInspectionItemDetailWithImage);
		//System.out.println("testRejectInspectionItemDetail for lastInspectionItemDetailWithImage = "+lastInspectionItemDetailWithImage);
		long itemDetailStatusReject = 5;				
		//5-Update Inspection Status to Reject with comments of picture blurry AND
		//  update the last item detail Id with a picture to Fail with same comment					 
		 Optional<InspectionItemDetail> itemDetailOptional = inspectionItemDetailRepository.findById(lastInspectionItemDetailWithImage);
		 if (itemDetailOptional.isPresent()) 
		 {
			 InspectionItemDetail itemDetail = itemDetailOptional.get(); 
			 itemDetail.setInspection_item_status_id(itemDetailStatusReject); // Fail
			 //Defect Tree Code is Required 
			 // add validation for defect tree code		
			 itemDetail.setDefect_composite_code("v1-38-169-22-05");				 
			 inspectionItemDetailRepository.save(itemDetail);
			 LOG.info("Updated inspection item detail status to fail [✓]");
		  } else {
		      throw new NotFoundException("No record found for Inspection Item Detail Id: "+lastInspectionItemDetailWithImage);
		  }	
		 assertTrue(true);
		 
		 LOG.info("Add Item Detail Comment record with passed in comment along with the auditor username.");
		 InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
		 itemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
		 itemDetailComment.setInspection_item_detail_id(lastInspectionItemDetailWithImage);
		 itemDetailComment.setUsername(auditorUsername);
		 itemDetailComment.setComment("The inspection was rejected due to issues with a blurry picture.");			
		 inspectionItemDetailCommentRepository.save(itemDetailComment);
		 LOG.info("Updated inspection item detail comments to fail [✓]");
		 assertTrue(true);
	}
	
	
	@Test
	public void testRejectInspection() throws InterruptedException, IOException 
	{	
		LOG.info("Finally update the inspection status to Rejected");
		long inspectionStatusRejected = 4;
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);
		if(inspectionOpt.isPresent())
		{
			InspectionStatusAudit inspectionStatusAudit = new InspectionStatusAudit();
			inspectionStatusAudit.setTo_inspection_status_id(inspectionStatusRejected);
			inspectionStatusAudit.setFrom_inspection_status_id(inspectionOpt.get().getInspection_status_id());			
			inspectionStatusAudit.setInspection_id(inspectionId);
			inspectionStatusAudit.setAuditor_username(auditorUsername);
			inspectionStatusAudit.setComment("The inspection was rejected due to issues with the Item Details submitted."); //If Inspection Reject comment is passed, set to that.
		
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(inspectionId, inspectionStatusRejected);
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(inspectionStatusAudit);
			LOG.info("Updated inspection status to rejected [✓]");
			assertTrue(true);
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		}		

		//6-Use the last item detail Id with a picture and re-update with image and comment AND
		//  update Inspection Status to Review.
		LOG.info("Add Item Detail Comment record with passed in comment along with the inspector username.");
		InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
		 itemDetailComment.setInspection_item_detail_comment_id(null); //Ensure this is only for Insert, no updates.
		 itemDetailComment.setInspection_item_detail_id(lastInspectionItemDetailWithImage);
		 itemDetailComment.setUsername(inspectorUsername);
		 itemDetailComment.setComment("The inspection has been updated with better picture.");			
		 inspectionItemDetailCommentRepository.save(itemDetailComment);
		 LOG.info("Updated inspection item detail comment has been added for fixing blurry picture [✓]");
		 
		if(inspectionOpt.isPresent())
		{		
			//Update Inspection table with new status Id
			inspectionRepository.updateInspectionStatusByInspectionId(inspectionId, inspectionStatusPending);
			//Update Inspection Status Audit table
			inspectionStatusAuditRepository.save(new InspectionStatusAudit(inspectionId, inspectionOpt.get().getInspection_status_id(), inspectionStatusPending,
					inspectorUsername, "The inspection has been re-submitted to Pending/Review by inspector."));
		}else {
			throw new NotFoundException("No record found for Inspection Id: "+inspectionId);
		}
		LOG.info("Updated inspection status back to pending by inspector [✓]");			
		assertTrue(true);
	}
	
	private static MultipartFile convertFileToMultipartFile(File file) throws IOException {
        byte[] fileContent = Files.readAllBytes(file.toPath());
        return new MockMultipartFile(file.getName(), file.getName(), null, fileContent);
    }
}
