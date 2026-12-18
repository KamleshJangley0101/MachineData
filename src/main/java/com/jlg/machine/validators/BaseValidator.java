package com.jlg.machine.validators;


import java.math.BigDecimal;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.jlg.machine.util.DateUtil;

@Component
public class BaseValidator {  

	@Autowired DateUtil dateUtil;
	
	protected void validateRequiredStringField(String fieldName, String value, List<String> fields){
		if(StringUtils.isEmpty(value)){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredStringArray(String fieldName, String[] value, List<String> fields){
		if(value == null || value.length == 0 )
		{
			fields.add(fieldName);
		}		
	}	

	protected void validateRequiredIntegerField(String fieldName, Integer value, List<String> fields){
		if(value == null){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredLongField(String fieldName, Long value, List<String> fields){
		if(value == null){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredDoubleField(String fieldName, Double value, List<String> fields){
		if(value == null){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredNonZeroDoubleField(String fieldName, Double value, List<String> fields){
		if(value != null && value <= 0){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredListField(String fieldName, List<?> valueList, List<String> fields){
		if(valueList == null || valueList.isEmpty()){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredDateField(String fieldName, String format, String value, List<String> fields){
		if(StringUtils.isEmpty(value) || !dateUtil.isParsableDate(format, value)){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredObject(String fieldName, Object value, List<String> fields){
		if(value == null){
			fields.add(fieldName);
		}
	}
	
	protected void validateRequiredBigDecimalField(String fieldName, String requestId, BigDecimal value, List<String> fields) {
		if (value == null) {
			fields.add(fieldName);
		}
	}
	
	protected void validateStringLength(String fieldName, String requestId, String value, List<String> fields, int length) {
		if (value != null) {
			if (value.length() > length) {
				fields.add(String.format("%s(\"%s\")", fieldName, value));
			}
		}
	}

	protected void validateIntegerSize(String fieldName, String requestId, Integer value, List<String> fields, long max) {
		if (value != null) {
			int iVal = value.intValue();
			if (iVal > max || iVal < -max) {
				fields.add(String.format("%s(%d)", fieldName, iVal));
			}
		}
	}
	protected void validateIntegerSize(String fieldName, String requestId, String value, List<String> fields, List<String> formats, long max) {
		if (value != null) {
			try {
				int iVal = Integer.parseInt(value);
				if (iVal > max || iVal < -max) {
					fields.add(String.format("%s(%d)", fieldName, iVal));
				}
			}
			catch (NumberFormatException e) {
				formats.add(String.format("%s(\"%s\")", fieldName, value));
			}
		}
	}
	
	protected void validateBigDecimalSize(String fieldName, String requestId, BigDecimal value, List<String> fields, int precision, int scale) {
		if (value != null) {
			BigDecimal	test = value.abs().scaleByPowerOfTen(scale - precision);
			if (BigDecimal.ONE.compareTo(test) == -1) { // if 1 < test
				String format = String.format("%%s(%%.%df)", (scale > 0 ? scale : 0));
				fields.add(String.format(format, fieldName, value));
			}
		}
	}
	protected void validateBigDecimalSize(String fieldName, String requestId, String value, List<String> fields, List<String> formats, int precision, int scale) {
		if (value != null) {
			try {
				BigDecimal	test = (new BigDecimal(value)).abs().scaleByPowerOfTen(scale - precision);
				if (BigDecimal.ONE.compareTo(test) == -1) { // if 1 < test
					fields.add(String.format("%s(\"%s\")", fieldName, value));
				}
			}
			catch (NumberFormatException e) {
				formats.add(String.format("%s(\"%s\")", fieldName, value));
			}
		}
	}
	protected void validateRequiredMultipartFile(String fieldName, MultipartFile file, List<String> fields){
		if(file.isEmpty()){
			fields.add(fieldName);
		}
	}

	/*
	protected void throwBadRequestException(String service, String referenceId, String description, List<String> fieldMissing, List<String> fieldBig) {
        String userReason = null;
        String devReason = null;
        String fieldList = null;;

        if (!fieldMissing.isEmpty()) {
	        fieldList = StringUtils.join(fieldMissing, ',');

	        userReason = String.format("MISSING: %s", fieldList);
	        devReason = String.format("BadRequestException Missing: %s", fieldList);
        }

        if (!fieldBig.isEmpty()) {
	        String list = StringUtils.join(fieldBig, ',');

	        if (userReason == null) {
		        fieldList = list;
		        userReason = String.format("OVERFLOW: %s", list);
		        devReason = String.format("BadRequestException Overflow: %s", list);
	        }
	        else {
		        fieldList = fieldList + "," + list;
		        userReason = String.format("%s; OVERFLOW: %s", userReason, list);
		        devReason = String.format("%s; Overflow: %s", devReason, list);
	        }
        }


        String userMessage = String.format(serviceConfig.getExceptionFormatUser(),
                                           service, userReason, description.replaceAll(",","\n"));
        String developerMessage = String.format(serviceConfig.getExceptionFormatDev(),
                                                service,  devReason, description);
        throw new BadRequestException(new InternalErrorMessage(userMessage, developerMessage, fieldList, serviceConfig.getSystem(), service));
	}

	protected void throwBadRequestException(String service, String referenceId, String description, List<String> fieldMissing, List<String> fieldBig, List<String> fieldFormat) {
        String userReason = null;
        String devReason = null;
        String fieldList = null;

        if (!fieldMissing.isEmpty()) {
	        fieldList = StringUtils.join(fieldMissing, ',');

	        userReason = String.format("MISSING: %s", fieldList);
	        devReason = String.format("BadRequestException Missing: %s", fieldList);
        }

        if (!fieldBig.isEmpty()) {
	        String list = StringUtils.join(fieldBig, ',');

	        if (userReason == null) {
		        fieldList = list;
		        userReason = String.format("OVERFLOW: %s", list);
		        devReason = String.format("BadRequestException Overflow: %s", list);
	        }
	        else {
		        fieldList = fieldList + "," + list;
		        userReason = String.format("%s; OVERFLOW: %s", userReason, list);
		        devReason = String.format("%s; Overflow: %s", devReason, list);
	        }
        }

        if (!fieldFormat.isEmpty()) {
	        String list = StringUtils.join(fieldFormat, ',');

	        if (userReason == null) {
		        fieldList = list;
		        userReason = String.format("FORMAT: %s", list);
		        devReason = String.format("BadRequestException Format: %s", list);
	        }
	        else {
		        fieldList = fieldList + "," + list;
		        userReason = String.format("%s; FORMAT: %s", userReason, list);
		        devReason = String.format("%s; Format: %s", devReason, list);
	        }
        }


        String userMessage = String.format(serviceConfig.getExceptionFormatUser(),
                                           service, userReason, description.replaceAll(",","\n"));
        String developerMessage = String.format(serviceConfig.getExceptionFormatDev(),
                                                service,  devReason, description);
        throw new BadRequestException(new InternalErrorMessage(userMessage, developerMessage, fieldList, serviceConfig.getSystem(), service));
	}
	*/
}