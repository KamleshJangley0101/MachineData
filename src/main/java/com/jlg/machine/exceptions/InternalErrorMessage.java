package com.jlg.machine.exceptions;

import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class InternalErrorMessage {
	 
    private HttpStatus status;
    private String message;
    private List<String> errors;
    
    private int messageId;
	private int tagId;
	private int httpStatusCode;
	private String className;
	private String method; 
	
	private String field;
	private String system;
	private String service;
	private String developerMessage;
	private String[] errorValues;
	
	private String errorCode;
	private String errorSummary;
	private String errorLink;
	private String errorId;
	private String errorCauseSummary;
	
 
    public InternalErrorMessage(int messageId, int tagId, int httpStatusCode, String className, String method) {
		super();
		this.messageId = messageId;
		this.tagId = tagId;
		this.httpStatusCode = httpStatusCode;
		this.className = className;
		this.method = method;
	}
    
    public InternalErrorMessage(int messageId, int tagId, int httpStatusCode, String className, String method, String[] values) {
		super();
		this.messageId = messageId;
		this.tagId = tagId;
		this.httpStatusCode = httpStatusCode;
		this.className = className;
		this.method = method;
		this.errorValues = values;
	}
    
    public InternalErrorMessage(String message, int tagId, int httpStatusCode, String className, String method) {
		super();
		this.message = message;
		this.tagId = tagId;
		this.httpStatusCode = httpStatusCode;
		this.className = className;
		this.method = method;
	}


	public InternalErrorMessage() {
        super();
    }
	
	public InternalErrorMessage(final HttpStatus status, final String message, final List<String> errors) {
        super();
        this.status = status;
        this.message = message;
        this.errors = errors;
    }

    public InternalErrorMessage(final HttpStatus status, final String message, final String error) {
        super();
        this.status = status;
        this.message = message;
        errors = Arrays.asList(error);
    }

    public InternalErrorMessage(String message, String developerMessage, String field, String system, String service)
    {
    	super();
    	this.message = message;
    	this.developerMessage = developerMessage;
    	this.field = field;
    	this.system = system;
    	this.service = service;
    }	

	public int getMessageId() {
		return messageId;
	}


	public void setMessageId(int messageId) {
		this.messageId = messageId;
	}


	public int getTagId() {
		return tagId;
	}


	public void setTagId(int tagId) {
		this.tagId = tagId;
	}


	public int getHttpStatusCode() {
		return httpStatusCode;
	}


	public void setHttpStatusCode(int httpStatusCode) {
		this.httpStatusCode = httpStatusCode;
	}


	public String getClassName() {
		return className;
	}


	public void setClassName(String className) {
		this.className = className;
	}


	public String getMethod() {
		return method;
	}


	public void setMethod(String method) {
		this.method = method;
	}


	public HttpStatus getStatus() {
		return status;
	}


	public void setStatus(HttpStatus status) {
		this.status = status;
	}


	public String getMessage() {
		return message;
	}


	public void setMessage(String message) {
		this.message = message;
	}


	public List<String> getErrors() {
		return errors;
	}


	public void setErrors(List<String> errors) {
		this.errors = errors;
	}


	public String getField() {
		return field;
	}


	public void setField(String field) {
		this.field = field;
	}


	public String getSystem() {
		return system;
	}


	public void setSystem(String system) {
		this.system = system;
	}


	public String getService() {
		return service;
	}


	public void setService(String service) {
		this.service = service;
	}


	public String getDeveloperMessage() {
		return developerMessage;
	}


	public void setDeveloperMessage(String developerMessage) {
		this.developerMessage = developerMessage;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorSummary() {
		return errorSummary;
	}

	public void setErrorSummary(String errorSummary) {
		this.errorSummary = errorSummary;
	}

	public String getErrorLink() {
		return errorLink;
	}

	public void setErrorLink(String errorLink) {
		this.errorLink = errorLink;
	}

	public String getErrorId() {
		return errorId;
	}

	public void setErrorId(String errorId) {
		this.errorId = errorId;
	}

	public String getErrorCauseSummary() {
		return errorCauseSummary;
	}

	public void setErrorCauseSummary(String errorCauseSummary) {
		this.errorCauseSummary = errorCauseSummary;
	}

	public String[] getErrorValues() {
		return errorValues;
	}

	public void setErrorValues(String[] errorValues) {
		this.errorValues = errorValues;
	}
    
    
    
}