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
@Table(name = "inspection_audit_log", schema = "inspection")
public class InspectionAuditLog {		
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("logId")
	private long log_id;
	@JsonProperty("serialNumber")
	private String serial_number;
	@JsonProperty("logMessage")
	private String log_message;
	@JsonProperty("logErrorCode")
	private String log_error_code;
	@CreationTimestamp
	@JsonProperty("logTimestamp")
	private Timestamp log_timestamp;
	public long getLog_id() {
		return log_id;
	}
	public void setLog_id(long log_id) {
		this.log_id = log_id;
	}
	public String getSerial_number() {
		return serial_number;
	}
	public void setSerial_number(String serial_number) {
		this.serial_number = serial_number;
	}
	public String getLog_message() {
		return log_message;
	}
	public void setLog_message(String log_message) {
		this.log_message = log_message;
	}
	public String getLog_error_code() {
		return log_error_code;
	}
	public void setLog_error_code(String log_error_code) {
		this.log_error_code = log_error_code;
	}
	public Timestamp getLog_timestamp() {
		return log_timestamp;
	}
	public void setLog_timestamp(Timestamp log_timestamp) {
		this.log_timestamp = log_timestamp;
	}
	public InspectionAuditLog() {
		super();
	}
	public InspectionAuditLog(String serial_number, String log_message, String log_error_code) {
		super();
		this.serial_number = serial_number;
		this.log_message = log_message;
		this.log_error_code = log_error_code;
	}
	@Override
	public String toString() {
		return "InspectionAuditLog [log_id=" + log_id + ", serial_number=" + serial_number + ", log_message="
				+ log_message + ", log_error_code=" + log_error_code + ", log_timestamp=" + log_timestamp + "]";
	}
	
}
