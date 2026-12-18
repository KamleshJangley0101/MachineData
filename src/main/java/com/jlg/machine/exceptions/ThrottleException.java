package com.jlg.machine.exceptions;

public class ThrottleException extends BaseException {

	private static final long serialVersionUID = -2830600806209631104L;
	private ErrorResponse errorResponse;

	public ThrottleException(ErrorResponse errorResponse) {
		super(errorResponse);
		this.errorResponse = errorResponse;
	}
	
	
	public ThrottleException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public ThrottleException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}

	public ThrottleException() {
		super();
	}

	public ThrottleException(String message){
		super(message);
	}


	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}
	public void setErrorResponse(ErrorResponse errorResponse) {
		this.errorResponse = errorResponse;
	}
	
}
