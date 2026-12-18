package com.jlg.inspection.dto;

import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspection_status_audit", schema = "inspection")
public class InspectionStatusAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionStatusAuditId")
	private Long inspection_status_audit_id;
	@JsonProperty("inspectionId")
	private Long inspection_id;
	@JsonProperty("fromInspectionStatusId")
	private Long from_inspection_status_id;
	@JsonProperty("toInspectionStatusId")
	private Long to_inspection_status_id;
	@JsonProperty("auditorUsername")
	private String auditor_username;
	@JsonProperty("inspectorUsername")
	private String inspector_username;
	@JsonProperty("comment")
	private String comment;
	@CreationTimestamp
	@JsonProperty("statusModifiedDate")
	private Timestamp status_modified_date;
	
	public Long getInspection_status_audit_id() {
		return inspection_status_audit_id;
	}
	public void setInspection_status_audit_id(Long inspection_status_audit_id) {
		this.inspection_status_audit_id = inspection_status_audit_id;
	}
	public Long getInspection_id() {
		return inspection_id;
	}
	public void setInspection_id(Long inspection_id) {
		this.inspection_id = inspection_id;
	}
	public String getAuditor_username() {
		return auditor_username;
	}
	public void setAuditor_username(String auditor_username) {
		this.auditor_username = auditor_username;
	}
	public String getInspector_username() {
		return inspector_username;
	}
	public void setInspector_username(String inspector_username) {
		this.inspector_username = inspector_username;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	
	public Timestamp getStatus_modified_date() {
		return status_modified_date;
	}
	public void setStatus_modified_date(Timestamp status_modified_date) {
		this.status_modified_date = status_modified_date;
	}
	public InspectionStatusAudit() {
		super();
	}
	public Long getFrom_inspection_status_id() {
		return from_inspection_status_id;
	}
	public void setFrom_inspection_status_id(Long from_inspection_status_id) {
		this.from_inspection_status_id = from_inspection_status_id;
	}
	public Long getTo_inspection_status_id() {
		return to_inspection_status_id;
	}
	public void setTo_inspection_status_id(Long to_inspection_status_id) {
		this.to_inspection_status_id = to_inspection_status_id;
	}
	public InspectionStatusAudit(Long inspection_id, String auditor_username, String inspector_username,
			String comment) {
		super();
		this.inspection_id = inspection_id;
		this.auditor_username = auditor_username;
		this.inspector_username = inspector_username;
		this.comment = comment;
	}
	public InspectionStatusAudit(Long inspection_id, Long from_inspection_status_id, Long to_inspection_status_id,
			String auditor_username, String comment) {
		super();
		this.inspection_id = inspection_id;
		this.from_inspection_status_id = from_inspection_status_id;
		this.to_inspection_status_id = to_inspection_status_id;
		this.auditor_username = auditor_username;
		this.comment = comment;
	}
}
