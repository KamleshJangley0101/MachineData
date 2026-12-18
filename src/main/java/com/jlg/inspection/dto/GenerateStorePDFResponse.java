package com.jlg.inspection.dto;

import lombok.Data;

@Data
public class GenerateStorePDFResponse {
	
	private byte[] pdfBA;
	private String fileName;
	public GenerateStorePDFResponse(byte[] pdfBA, String fileName) {
		super();
		this.pdfBA = pdfBA;
		this.fileName = fileName;
	}
}
