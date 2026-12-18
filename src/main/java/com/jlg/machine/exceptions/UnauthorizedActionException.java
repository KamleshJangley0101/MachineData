/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class UnauthorizedActionException extends BaseException{

	private static final long serialVersionUID = 7045162487590226768L;
	
	public UnauthorizedActionException(ErrorResponse errorResponse) {
		super(errorResponse);
	}

	public UnauthorizedActionException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public UnauthorizedActionException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
}

