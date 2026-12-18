/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class ValidationException extends BaseException{

	private static final long serialVersionUID = -305509912180588528L;
	private String exceptionMessage;
	private String microservice;
	
	public ValidationException(String exceptionMessage, String microservice) {
		super(exceptionMessage);
		this.exceptionMessage = exceptionMessage;
		this.microservice = microservice;
	}
	
	
	
	
	public ValidationException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public ValidationException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	

	public String getExceptionMessage() {
		return exceptionMessage;
	}
	public void setExceptionMessage(String exceptionMessage) {
		this.exceptionMessage = exceptionMessage;
	}
	public String getMicroservice() {
		return microservice;
	}
	public void setMicroservice(String microservice) {
		this.microservice = microservice;
	}
	
}

