package com.jlg.machine.exceptions;

public class ServiceException extends RuntimeException{
	

	private static final long serialVersionUID = 8547130315475176248L;
	private ErrorMessage errorMessage;
	private String errorText;

	public ServiceException() {
	}
	
	public ServiceException(String message) {
		super(message);
	}
	
	public ServiceException(ErrorMessage errorMessage) {
		super();
		this.errorMessage = errorMessage;
	}
	public ErrorMessage getErrorMessage() {
		return errorMessage;
	}
	public void setErrorMessage(ErrorMessage errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getErrorText() {
		return errorText;
	}

	public void setErrorText(String errorText) {
		this.errorText = errorText;
	}
	
	

}
