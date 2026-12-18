package com.jlg.machine.exceptions;

public class BadRequestException extends BaseException {

	private static final long serialVersionUID = -2830600806209631104L;

	private ErrorResponse errorResponse;
	
	public BadRequestException(ErrorResponse errorResponse) {
		super(errorResponse);
		this.errorResponse = errorResponse;
	}
	
	
	
	public BadRequestException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public BadRequestException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}

	public BadRequestException(String message) {
		super(message);
	}


	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}
	public void setErrorResponse(ErrorResponse errorResponse) {
		this.errorResponse = errorResponse;
	}

}
