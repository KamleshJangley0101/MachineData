/**
 * 
 */
package com.jlg.machine.validators;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.jlg.machine.MachineConstants;
import com.jlg.machine.config.AKSConfig;
import com.jlg.machine.dto.UpdateMachineDataRequest;
import com.jlg.machine.exceptions.CSRProcessorException;
import com.jlg.machine.exceptions.ErrorCauses;
import com.jlg.machine.exceptions.ErrorResponse;
import com.jlg.machine.exceptions.ValidationException;


/**
 * @author jhines
 *
 */
@Component
public class MachineDataValidator extends BaseValidator implements Validator<UpdateMachineDataRequest> {
	
	@Autowired AKSConfig aksConfig;

	private static Logger LOG = LoggerFactory.getLogger(MachineDataValidator.class);	
	
	@Override
	public void validate(UpdateMachineDataRequest input) {
		LOG.info("Validating Update Machine Data Request");
		List<String> fields = new ArrayList<String>();
		validateRequiredStringField("Serial Number", input.getSerialNumber(), fields);	
		validateRequiredStringField("Customer Number", input.getCustomerNumber(), fields);	
		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(8), fieldNames, input.getCustomerNumber(), input.getSerialNumber());
			throw new ValidationException(message, MachineConstants.MACHINE_DATA_SERVICE);
		}
	}
	
	public void validateUpdateMachineData(UpdateMachineDataRequest input) {
		LOG.info("Validating Update Machine Data Request");
		List<String> notFoundFields = new ArrayList<String>();		
		
		if(StringUtils.isEmpty(input.getCustomerNumber())){
			throw new ValidationException(MachineConstants.VALIDATION_MESSAGES.get(9), MachineConstants.MACHINE_DATA_SERVICE);
		}
		else if(StringUtils.isEmpty(input.getSerialNumber())){
			throw new ValidationException(MachineConstants.VALIDATION_MESSAGES.get(10), MachineConstants.MACHINE_DATA_SERVICE);
		}
		else if(input.getMachineFieldsMap().size() == 0)
		{
			throw new ValidationException(MachineConstants.VALIDATION_MESSAGES.get(11), MachineConstants.MACHINE_DATA_SERVICE);
		}
		else
		{
			// Check the field is in the list of allowed fields
			for (String key : input.getMachineFieldsMap().keySet())
			{
				if(MachineConstants.UPDATE_MACHINE_FIELDS_MAP_V1.get(key) == null)
				{
					notFoundFields.add(key);
				}
			}
			if (notFoundFields.size() > 0)
			{
				throw new ValidationException(MachineConstants.VALIDATION_MESSAGES.get(11), MachineConstants.MACHINE_DATA_SERVICE);
			}			
		}
	}
	
	public void validateCMCaptureRequest(String cmItemNumber, String cmSerialNumber) {
		LOG.info("Validating CMCapture");
		List<String> fields = new ArrayList<String>();
		//validateRequiredStringField("Equipment Serial Number", equipmentSerialNumber, fields);
		validateRequiredStringField("CM Item Number", cmItemNumber, fields);
		validateRequiredStringField("CM Serial Number", cmSerialNumber, fields);

		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(12), fieldNames, cmItemNumber, cmSerialNumber);
			throw new ValidationException(message, MachineConstants.MACHINE_DATA_SERVICE);
		}
	}


	public void validateCSRProcessorAuth(String appKey) {
		LOG.info("Validating CSR Auth Header");
		
		if (!aksConfig.getCsrProcessorAppKey().equals(appKey))
		{	
			LOG.info("CSR App Key failed");
			ErrorResponse errorResponse = new ErrorResponse();
			List<ErrorCauses> errorCauses = new ArrayList<ErrorCauses>();
			ErrorCauses errorCause = new ErrorCauses();			
			errorCause.setErrorSummary("Action by client is forbidden.");
			errorCauses.add(errorCause);
			errorResponse.setErrorCauses(errorCauses);
			errorResponse.setErrorCode("M000403");
			throw new CSRProcessorException(errorResponse);
		}
	}
}
