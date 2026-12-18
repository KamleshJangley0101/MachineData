package com.jlg.inspection.dto;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspections", schema = "inspection")
public class Inspection {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionId")
	private Long inspection_id;
	@JsonProperty("inspectionPlanId")
	private Long inspection_plan_id;
	@JsonProperty("serialNumber")
	private String serial_number;
	@JsonProperty("customerNumber")
	private String customer_number;
	@JsonProperty("inspectionStatusId")
	private Long inspection_status_id;
	@JsonProperty("locationCode")
	private String location_code;
	@JsonProperty("inspectionPdfName")
	private String inspection_pdf_name;
	@JsonProperty("inspectionStartDate")
	private Timestamp inspection_start_date;
	@JsonProperty("inspectionCompletedDate")
	private Timestamp inspection_completed_date;
	
	public Long getInspection_id() {
		return inspection_id;
	}
	public void setInspection_id(Long inspection_id) {
		this.inspection_id = inspection_id;
	}
	public Long getInspection_plan_id() {
		return inspection_plan_id;
	}
	public void setInspection_plan_id(Long inspection_plan_id) {
		this.inspection_plan_id = inspection_plan_id;
	}
	public String getSerial_number() {
		return serial_number;
	}
	public void setSerial_number(String serial_number) {
		this.serial_number = serial_number;
	}
	public Long getInspection_status_id() {
		return inspection_status_id;
	}
	public void setInspection_status_id(Long inspection_status_id) {
		this.inspection_status_id = inspection_status_id;
	}
	public String getLocation_code() {
		return location_code;
	}
	public void setLocation_code(String location_code) {
		this.location_code = location_code;
	}
	public String getCustomer_number() {
		return customer_number;
	}
	public void setCustomer_number(String customer_number) {
		this.customer_number = customer_number;
	}
	public Timestamp getInspection_start_date() {
		return inspection_start_date;
	}
	public void setInspection_start_date(Timestamp inspection_start_date) {
		this.inspection_start_date = inspection_start_date;
	}
	public Timestamp getInspection_completed_date() {
		return inspection_completed_date;
	}
	public void setInspection_completed_date(Timestamp inspection_completed_date) {
		this.inspection_completed_date = inspection_completed_date;
	}
	public Inspection() {
		super();
	}
	public String getInspection_pdf_name() {
		return inspection_pdf_name;
	}
	public void setInspection_pdf_name(String inspection_pdf_name) {
		this.inspection_pdf_name = inspection_pdf_name;
	}
	public Inspection(Long inspection_id, Long inspection_plan_id, String serial_number, String customer_number,
			Long inspection_status_id, String location_code, Timestamp inspection_start_date,
			Timestamp inspection_completed_date, String inspection_pdf_name) {
		super();
		this.inspection_id = inspection_id;
		this.inspection_plan_id = inspection_plan_id;
		this.serial_number = serial_number;
		this.customer_number = customer_number;
		this.inspection_status_id = inspection_status_id;
		this.location_code = location_code;
		this.inspection_start_date = inspection_start_date;
		this.inspection_completed_date = inspection_completed_date;
		this.inspection_pdf_name = inspection_pdf_name;
	}
	
}
