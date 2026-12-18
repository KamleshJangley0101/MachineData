/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 *
 */
public class SystemReprogramFileDetails {

	private String fileId;
	private String fileUrl;
	private String approvedBrand;
	private String description;
	private String releaseName;
	private String moduleNumber;
	private String softwareNumber;
	private String notes;
	public String getFileId() {
		return fileId;
	}
	public void setFileId(String fileId) {
		this.fileId = fileId;
	}
	public String getFileUrl() {
		return fileUrl;
	}
	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}
	public String getApprovedBrand() {
		return approvedBrand;
	}
	public void setApprovedBrand(String approvedBrand) {
		this.approvedBrand = approvedBrand;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getReleaseName() {
		return releaseName;
	}
	public void setReleaseName(String releaseName) {
		this.releaseName = releaseName;
	}
	public String getModuleNumber() {
		return moduleNumber;
	}
	public void setModuleNumber(String moduleNumber) {
		this.moduleNumber = moduleNumber;
	}
	public String getSoftwareNumber() {
		return softwareNumber;
	}
	public void setSoftwareNumber(String softwareNumber) {
		this.softwareNumber = softwareNumber;
	}
	public String getNotes() {
		return notes;
	}
	public void setNotes(String notes) {
		this.notes = notes;
	}
	public SystemReprogramFileDetails() {
		super();
	}
	public SystemReprogramFileDetails(String fileId, String fileUrl, String approvedBrand, String description,
			String releaseName) {
		super();
		this.fileId = fileId;
		this.fileUrl = fileUrl;
		this.approvedBrand = approvedBrand;
		this.description = description;
		this.releaseName = releaseName;
	}
}
