package com.jlg.inspection.dto;

public class GetInspectionPDF {
	
	private byte[] pdfBA;
	private String contentType;
	
	public byte[] getPdfBA() {
		return pdfBA;
	}
	public void setPdfBA(byte[] pdfBA) {
		this.pdfBA = pdfBA;
	}
	public String getContentType() {
		return contentType;
	}
	public void setContentType(String contentType) {
		this.contentType = contentType;
	}
	
	public GetInspectionPDF(byte[] pdfBA, String contentType) {
		super();
		this.pdfBA = pdfBA;
		this.contentType = contentType;
	}
	public GetInspectionPDF() {
		super();
	}
}
