/**
 * 
 */
package com.jlg.machine.validators;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.jlg.inspection.dto.MachineInspectionItemDetail;
import com.jlg.inspection.dto.RejectInspectionRequest;
import com.jlg.machine.MachineConstants;
import com.jlg.machine.exceptions.ValidationException;


/**
 * @author jhines
 *
 */
@Component
public class InspectionValidator extends BaseValidator implements Validator<MachineInspectionItemDetail> {
	
	

	private static Logger LOG = LoggerFactory.getLogger(InspectionValidator.class);	
	
	@Override
	public void validate(MachineInspectionItemDetail input) {
		LOG.info("Validating Update InspectionItemDetailRequest");
		List<String> fields = new ArrayList<String>();
		validateRequiredLongField("Inspection Item Detail Id", input.getInspectionItemDetailId(), fields);	
		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(15), fieldNames, "null");
			throw new ValidationException(message, MachineConstants.INSPECTION_SERVICE);
		}
	}
	
	public void validateInspectionItemDetailCommentRequest(Long inspectionItemDetailId, String username, String comment) {
		LOG.info("Validating Insert Inspection Item Detail Comment");
		List<String> fields = new ArrayList<String>();
		validateRequiredLongField("Inspection Item Detail Id", inspectionItemDetailId, fields);
		validateRequiredStringField("Username", username, fields);
		validateRequiredStringField("Comment", comment, fields);

		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(16), fieldNames, inspectionItemDetailId, username, comment);
			throw new ValidationException(message, MachineConstants.INSPECTION_SERVICE);
		}
	}
	
	public void validateUpdateInspectionStatus(Long inspectionId, Long inspectionStatusToId, String username, String comment) {
		LOG.info("Validating Update InspectionStatusAudit");
		List<String> fields = new ArrayList<String>();
		StringBuffer sb = new StringBuffer("UPDATE INSPECTION STATUS REQUEST FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: %s. Inspection Id: %s. Inspection Status Id TO: %s.");
		boolean reviewStatusTo = false;
		boolean rejectStatusTo = false;
		
		validateRequiredLongField("Inspection Id", inspectionId, fields);
		validateRequiredLongField("Inspection Status Id TO", inspectionStatusToId, fields);
		//validateRequiredLongField("Inspection Status Id FROM", inspectionStatusAudit.getFrom_inspection_status_id(), fields); Getting this from database
		
		if(inspectionStatusToId == 2) {
			validateRequiredStringField("Inspector Username", username, fields);
			sb.append(" Inspection Username: %s.");
			reviewStatusTo = true;
		}
		if(inspectionStatusToId == 4) {
			validateRequiredStringField("Auditor Username", username, fields);
			validateRequiredStringField("Comment", comment, fields);
			sb.append(" Auditor Username: %s. Comment: %s.");
			rejectStatusTo = true;
		}
		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			
			if(reviewStatusTo) {
				throw new ValidationException(String.format(sb.toString(), fieldNames, inspectionId, inspectionStatusToId, username), MachineConstants.INSPECTION_SERVICE);
			}else if(rejectStatusTo) {
				throw new ValidationException(String.format(sb.toString(), fieldNames, inspectionId, inspectionStatusToId, username, comment), MachineConstants.INSPECTION_SERVICE);
			}else {
				throw new ValidationException(String.format(sb.toString(), fieldNames, inspectionId, inspectionStatusToId), MachineConstants.INSPECTION_SERVICE);
			}			
		}
	}
	
	public void validateRejectInspectionStatus(RejectInspectionRequest rejectInspectionRequest, Long inspectionStatusToId, String comment) {
		LOG.info("Validating Reject InspectionStatusAudit");
		List<String> fields = new ArrayList<String>();
		StringBuffer sb = new StringBuffer("REJECT INSPECTION REQUEST FAILED. Reason: REQUIRED FIELD/S ARE MISSING OR INVALID: %s. Inspection Id: %s. Inspection Status Id TO: %s.");
		boolean rejectStatusTo = false;
		
		validateRequiredLongField("Inspection Id", rejectInspectionRequest.getInspectionId(), fields);
		validateRequiredLongField("Inspection Status Id TO", inspectionStatusToId, fields);

		if(inspectionStatusToId == 4) {
			validateRequiredStringField("Auditor Username", rejectInspectionRequest.getUsername(), fields);
			validateRequiredStringField("Comment", comment, fields);
			sb.append(" Auditor Username: %s. Comment: %s.");
			rejectStatusTo = true;
		}
		
		if (CollectionUtils.isEmpty(rejectInspectionRequest.getRejectInspectionItems())) {
			fields.add("rejectInspectionItems");
			sb.append(" RejectInspectionItems List was empty.");
		}

		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			
			if(rejectStatusTo) {
				throw new ValidationException(String.format(sb.toString(), fieldNames, rejectInspectionRequest.getInspectionId(), inspectionStatusToId, rejectInspectionRequest.getUsername(), comment), MachineConstants.INSPECTION_SERVICE);
			}else {
				throw new ValidationException(String.format(sb.toString(), fieldNames, rejectInspectionRequest.getInspectionId(), inspectionStatusToId), MachineConstants.INSPECTION_SERVICE);
			}			
		}
	}
}
