/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class ConflictException extends BaseException{

	private static final long serialVersionUID = 3060899023269311886L;

	public ConflictException(ErrorResponse errorResponse, String message) {
		super(errorResponse, message);
	}

	public ConflictException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public ConflictException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	
	public ConflictException(String message) {
		super(message);
	}
}

