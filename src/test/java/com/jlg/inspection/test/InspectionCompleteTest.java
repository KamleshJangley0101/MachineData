package com.jlg.inspection.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

import com.jlg.inspection.dto.Inspection;
import com.jlg.inspection.repository.InspectionItemDetailCommentRepository;
import com.jlg.inspection.repository.InspectionItemDetailRepository;
import com.jlg.inspection.repository.InspectionMachineRepository;
import com.jlg.inspection.repository.InspectionRepository;
import com.jlg.inspection.repository.InspectionStatusAuditRepository;
import com.jlg.machine.MachineDataApplication;
import com.jlg.machine.services.AzureSqlService;
import com.jlg.machine.services.AzureStorageService;
import com.jlg.machine.services.InspectionAsyncService;

@SpringBootTest
@ContextConfiguration(classes = MachineDataApplication.class)
public class InspectionCompleteTest {
	private static Logger LOG = LoggerFactory.getLogger(InspectionCompleteTest.class);

	@Autowired InspectionRepository inspectionRepository;
	@Autowired InspectionMachineRepository inspectionMachineRepository;
	@Autowired InspectionItemDetailRepository inspectionItemDetailRepository;
	@Autowired InspectionStatusAuditRepository inspectionStatusAuditRepository;
	@Autowired InspectionItemDetailCommentRepository inspectionItemDetailCommentRepository;
	@Autowired AzureSqlService sqlService;
	@Autowired AzureStorageService storageService;
	@Autowired InspectionAsyncService inspectionAsyncService;
	
	@Test
	public void testInspectionComplete() throws InterruptedException, IOException 
	{
		long inspectionId = 681;
		long inspectionStatusClosed = 3;
		String auditorUsername = "jphines.auditor@jlg.com";
		Optional<Inspection> inspectionOpt = inspectionRepository.findById(inspectionId);
		
		LOG.info("Calling Complete Inspection");
		//7-Complete/Close inspection by auditor
		inspectionAsyncService.executeCompleteInspectionExecutor(inspectionId, auditorUsername);
		assertTrue(true);
		
		Thread.sleep(2000); // Sleep for 2000 milliseconds (2 seconds)
		//8-Get Inspection, confirm status got updated
		inspectionOpt = inspectionRepository.findById(inspectionId);
		
		// Assert
		assertEquals(inspectionStatusClosed, inspectionOpt.get().getInspection_status_id());
	}
}
