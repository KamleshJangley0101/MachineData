package com.jlg.machine.exceptions;

public class BaseException extends RuntimeException{

	private static final long serialVersionUID = 8307633840223285281L;
	private InternalErrorMessage internalErrorMessage;
	private String message;
	private ErrorResponse errorResponse;

	public BaseException() {
	}
	
	public BaseException(ErrorResponse errorResponse) {
		super();
		this.errorResponse = errorResponse;
	}
	
	public BaseException(ErrorResponse errorResponse, String message) {
		super();
		this.errorResponse = errorResponse;
		this.message = message;
	}
	
	public BaseException(InternalErrorMessage internalErrorMessage) {
		super();
		this.internalErrorMessage = internalErrorMessage;
	}
	
	public BaseException(String message) {
		super();
		this.message = message;
	}
	
	public BaseException(InternalErrorMessage internalErrorMessage, String message) {
		super(message);
		this.internalErrorMessage = internalErrorMessage;
		this.message = message;
	}

	public InternalErrorMessage getInternalErrorMessage() {
		return internalErrorMessage;
	}

	public void setInternalErrorMessage(InternalErrorMessage internalErrorMessage) {
		this.internalErrorMessage = internalErrorMessage;
	}

	public String getMessage() {
		return this.message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}

	public void setErrorResponse(ErrorResponse errorResponse) {
		this.errorResponse = errorResponse;
	}
	
	
}
