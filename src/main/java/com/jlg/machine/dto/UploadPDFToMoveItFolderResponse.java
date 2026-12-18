package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class UploadPDFToMoveItFolderResponse {
	
	private String id;
	private String orgID;
	private Long folderID;
	private String originalFilename;
	
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOrgID() {
		return orgID;
	}

	public void setOrgID(String orgID) {
		this.orgID = orgID;
	}

	public Long getFolderID() {
		return folderID;
	}

	public void setFolderID(Long folderID) {
		this.folderID = folderID;
	}

	public String getOriginalFilename() {
		return originalFilename;
	}

	public void setOriginalFilename(String originalFilename) {
		this.originalFilename = originalFilename;
	}

	public UploadPDFToMoveItFolderResponse() {
		super();
	}

	@Override
	public String toString() {
		return "UploadPDFToMoveItFolderResponse [id=" + id + ", orgID=" + orgID + ", folderID=" + folderID
				+ ", originalFilename=" + originalFilename + "]";
	}
}
