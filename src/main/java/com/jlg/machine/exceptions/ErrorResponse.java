/**
 * 
 */
package com.jlg.machine.exceptions;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author jhines
 * 
 * This object represents the error JSON when an error condition is met.
 *
 */
@JsonInclude(Include.NON_EMPTY)
public class ErrorResponse {
	
	private String errorCode;
	private String errorSummary;
	private String errorLink;
	private String errorId;
	private List<ErrorCauses> errorCauses;
	
	private String service;
	
	public String getErrorCode() {
		return errorCode;
	}
	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}
	public String getErrorSummary() {
		return errorSummary;
	}
	public void setErrorSummary(String errorSummary) {
		this.errorSummary = errorSummary;
	}
	public String getErrorLink() {
		return errorLink;
	}
	public void setErrorLink(String errorLink) {
		this.errorLink = errorLink;
	}
	public String getErrorId() {
		return errorId;
	}
	public void setErrorId(String errorId) {
		this.errorId = errorId;
	}
	
	public List<ErrorCauses> getErrorCauses() {
		return errorCauses;
	}
	public void setErrorCauses(List<ErrorCauses> errorCauses) {
		this.errorCauses = errorCauses;
	}
	public String getService() {
		return service;
	}
	public void setService(String service) {
		this.service = service;
	}
	public ErrorResponse() {
		super();
	}
	public ErrorResponse(String errorCode, String errorSummary, String errorLink, String errorId,
			List<ErrorCauses> errorCauses, String service) {
		super();
		this.errorCode = errorCode;
		this.errorSummary = errorSummary;
		this.errorLink = errorLink;
		this.errorId = errorId;
		this.errorCauses = errorCauses;
		this.service = service;
	}	
}
