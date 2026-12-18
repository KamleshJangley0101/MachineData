/**
 * 
 */
package com.jlg.machine.exceptions;

/**
 * @author jhines
 *
 */
public class CSRProcessorException extends BaseException{

	private static final long serialVersionUID = 7045162427202126768L;
	
	public CSRProcessorException(ErrorResponse errorResponse) {
		super(errorResponse);
	}
}

