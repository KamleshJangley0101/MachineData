/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class ForbiddenActionException extends BaseException{

	private static final long serialVersionUID = 7045162486180226768L;
	
	public ForbiddenActionException(ErrorResponse errorResponse) {
		super(errorResponse);
	}

	public ForbiddenActionException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public ForbiddenActionException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
}

