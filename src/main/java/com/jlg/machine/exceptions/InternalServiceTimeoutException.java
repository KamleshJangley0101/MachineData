/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author dgagliardi
 *
 */
public class InternalServiceTimeoutException extends BaseException{

	private static final long serialVersionUID = 2063239324996717773L;
	private String exceptionMessage;

	public InternalServiceTimeoutException(String exceptionMessage) {
		super(exceptionMessage);
		this.exceptionMessage = exceptionMessage;
	}




	public InternalServiceTimeoutException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}

	public InternalServiceTimeoutException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	

	public String getExceptionMessage() {
		return exceptionMessage;
	}
	public void setExceptionMessage(String exceptionMessage) {
		this.exceptionMessage = exceptionMessage;
	}
	
}

