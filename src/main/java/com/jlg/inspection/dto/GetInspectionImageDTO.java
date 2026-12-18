package com.jlg.inspection.dto;

public class GetInspectionImageDTO {
	
	private byte[] imageBA;
	private String contentType;
	public byte[] getImageBA() {
		return imageBA;
	}
	public void setImageBA(byte[] imageBA) {
		this.imageBA = imageBA;
	}
	public String getContentType() {
		return contentType;
	}
	public void setContentType(String contentType) {
		this.contentType = contentType;
	}
	public GetInspectionImageDTO(byte[] imageBA, String contentType) {
		super();
		this.imageBA = imageBA;
		this.contentType = contentType;
	}
	public GetInspectionImageDTO() {
		super();
	}
}
