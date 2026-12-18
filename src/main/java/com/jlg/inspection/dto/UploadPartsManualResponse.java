package com.jlg.inspection.dto;

import java.util.List;

public class UploadPartsManualResponse {

	private List<PartsManual> successfulPartsManualUploads;
	private List<PartsManual> failurePartsManualUploads;
	public List<PartsManual> getSuccessfulPartsManualUploads() {
		return successfulPartsManualUploads;
	}
	public void setSuccessfulPartsManualUploads(List<PartsManual> successfulPartsManualUploads) {
		this.successfulPartsManualUploads = successfulPartsManualUploads;
	}
	public List<PartsManual> getFailurePartsManualUploads() {
		return failurePartsManualUploads;
	}
	public void setFailurePartsManualUploads(List<PartsManual> failurePartsManualUploads) {
		this.failurePartsManualUploads = failurePartsManualUploads;
	}
	public UploadPartsManualResponse() {
		super();
	}
	public UploadPartsManualResponse(List<PartsManual> successfulPartsManualUploads,
			List<PartsManual> failurePartsManualUploads) {
		super();
		this.successfulPartsManualUploads = successfulPartsManualUploads;
		this.failurePartsManualUploads = failurePartsManualUploads;
	}
}
