/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class NotFoundException extends BaseException{

	private static final long serialVersionUID = 7045162487590226768L;
	
	public NotFoundException(ErrorResponse errorResponse) {
		super(errorResponse);
	}

	public NotFoundException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public NotFoundException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	
	public NotFoundException(String message) {
		super(message);
	}
}

