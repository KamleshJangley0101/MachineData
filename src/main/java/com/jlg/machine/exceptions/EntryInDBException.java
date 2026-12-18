/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class EntryInDBException extends BaseException{

	private static final long serialVersionUID = 7045162487590226768L;
	
	public EntryInDBException(ErrorResponse errorResponse) {
		super(errorResponse);
	}

	public EntryInDBException(InternalErrorMessage internalErrorMessage) {
		super(internalErrorMessage);
	}
	
	public EntryInDBException(InternalErrorMessage internalErrorMessage, String message) {
		super(internalErrorMessage, message);
	}
	
	public EntryInDBException(String message) {
		super(message);
	}
}

