package com.jlg.machine.exceptions;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author jhines
 * 
 * This object represents the error JSON when an error condition is met.
 *
 */
@JsonInclude(Include.NON_EMPTY)
public class ErrorCauses {

	private String errorSummary;
	
	private String errorCode;

	public String getErrorSummary() {
		return errorSummary;
	}

	public void setErrorSummary(String errorSummary) {
		this.errorSummary = errorSummary;
	}

	public ErrorCauses() {
		super();
	}
	
	

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public ErrorCauses(String errorSummary) {
		super();
		this.errorSummary = errorSummary;
	}
	  
}
