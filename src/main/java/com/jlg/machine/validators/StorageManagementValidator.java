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
import org.springframework.web.multipart.MultipartFile;

import com.jlg.machine.MachineConstants;
import com.jlg.machine.exceptions.ValidationException;


/**
 * @author jhines
 *
 */
@Component
public class StorageManagementValidator extends BaseValidator {

	private static Logger LOG = LoggerFactory.getLogger(StorageManagementValidator.class);	
	
	public void validate(MultipartFile file) {
		LOG.info("Validating Storage Request");
		List<String> fields = new ArrayList<String>();		
		validateRequiredMultipartFile("file", file, fields);

		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(13), fieldNames, file);						
			throw new ValidationException(message, MachineConstants.MACHINE_DATA_SERVICE);
		}
	}
	
	public void validateGet(String fileName) {
		LOG.info("Validating Storage Request GET");
		List<String> fields = new ArrayList<String>();		
		validateRequiredStringField("fileName", fileName, fields);
		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(14), fieldNames, fileName);			
			throw new ValidationException(message, MachineConstants.MACHINE_DATA_SERVICE);
		}
	}
	
	public void validateGetPDF(String inspectionId) {
		LOG.info("Validating Storage Request GET");
		List<String> fields = new ArrayList<String>();		
		validateRequiredStringField("inspectionId", inspectionId, fields);
		
		if(!fields.isEmpty()){
			String fieldNames = StringUtils.join(fields, ',');
			String message = String.format(MachineConstants.VALIDATION_MESSAGES.get(18), fieldNames, inspectionId);			
			throw new ValidationException(message, MachineConstants.MACHINE_DATA_SERVICE);
		}
	}
}
