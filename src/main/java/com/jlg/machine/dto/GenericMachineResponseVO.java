package com.jlg.machine.dto;

import org.springframework.http.HttpStatusCode;

public class GenericMachineResponseVO {
	
	private String jsonResponse;
	private HttpStatusCode status;
	public String getJsonResponse() {
		return jsonResponse;
	}
	public void setJsonResponse(String jsonResponse) {
		this.jsonResponse = jsonResponse;
	}
	public HttpStatusCode getStatus() {
		return status;
	}
	public void setStatus(HttpStatusCode status) {
		this.status = status;
	}
	public GenericMachineResponseVO(String jsonResponse, HttpStatusCode status) {
		super();
		this.jsonResponse = jsonResponse;
		this.status = status;
	}
}
