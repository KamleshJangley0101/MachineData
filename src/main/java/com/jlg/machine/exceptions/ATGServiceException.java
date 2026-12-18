package com.jlg.machine.exceptions;

public class ATGServiceException extends BaseException {

	private static final long serialVersionUID = -2830600806209631104L;

	private ErrorResponse errorResponse;
	
	public ATGServiceException(ErrorResponse errorResponse) {
		super(errorResponse);
		this.errorResponse = errorResponse;
	}

	public ErrorResponse getErrorResponse() {
		return errorResponse;
	}
	public void setErrorResponse(ErrorResponse errorResponse) {
		this.errorResponse = errorResponse;
	}

}
