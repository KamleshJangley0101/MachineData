package com.jlg.machine.dto;

public class MoveItErrorResponse {
	
	private String detail;
	private Long errorCode;
	private String title;
	
	public String getDetail() {
		return detail;
	}


	public void setDetail(String detail) {
		this.detail = detail;
	}


	public Long getErrorCode() {
		return errorCode;
	}


	public void setErrorCode(Long errorCode) {
		this.errorCode = errorCode;
	}


	public String getTitle() {
		return title;
	}


	public void setTitle(String title) {
		this.title = title;
	}


	public MoveItErrorResponse() {
		super();
	}
	
	

}
