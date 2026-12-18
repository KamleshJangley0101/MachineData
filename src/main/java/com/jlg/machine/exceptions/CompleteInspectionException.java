/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class CompleteInspectionException extends BaseException{

	private static final long serialVersionUID = 3060899023269311886L;

	public CompleteInspectionException(ErrorResponse errorResponse) {
		super(errorResponse);
	}

	public CompleteInspectionException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public CompleteInspectionException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	
	public CompleteInspectionException(String message) {
		super(message);
	}
}

