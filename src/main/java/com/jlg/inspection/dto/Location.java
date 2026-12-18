package com.jlg.inspection.dto;


import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;


@Entity
@Table(name = "location", schema = "inspection")
public class Location {

	@Id
	@JsonProperty("locationCode")
	@NotBlank(message = "locationCode is required")
	private String location_code;
	@JsonProperty("locationName")
	@NotBlank(message = "locationName is required")
	private String location_name;
	@JsonProperty("warehouseCode")
	@NotBlank(message = "warehouseCode is required")
	private String warehouse_code;
	@JsonProperty("contactName")
	private String contact_name;	
	@JsonProperty("contactEmail")
	private String contact_email;	
	@JsonProperty("isActive")
	private String active_flag;	
	@CreationTimestamp
	@JsonProperty("createDate")
	private Timestamp create_date;
	@JsonProperty("createdBy")
	private String created_by = "System";
	
	public String getLocation_code() {
		return location_code;
	}

	public void setLocation_code(String location_code) {
		this.location_code = location_code;
	}

	public String getWarehouse_code() {
		return warehouse_code;
	}

	public void setWarehouse_code(String warehouse_code) {
		this.warehouse_code = warehouse_code;
	}

	public String getLocation_name() {
		return location_name;
	}

	public void setLocation_name(String location_name) {
		this.location_name = location_name;
	}

	public Timestamp getCreate_date() {
		return create_date;
	}

	public void setCreate_date(Timestamp create_date) {
		this.create_date = create_date;
	}

	public String getCreated_by() {
		return created_by;
	}

	public void setCreated_by(String created_by) {
		this.created_by = created_by;
	}

	public String getActive_flag() {
		return active_flag;
	}

	public void setActive_flag(String active_flag) {
		this.active_flag = active_flag;
	}
	public String getContact_name() {
		return contact_name;
	}

	public void setContact_name(String contact_name) {
		this.contact_name = contact_name;
	}

	public String getContact_email() {
		return contact_email;
	}

	public void setContact_email(String contact_email) {
		this.contact_email = contact_email;
	}

	public Location() {
		
	}

	public Location(String location_code, String location_name, String warehouse_code, Timestamp create_date,
			String created_by) {
		super();
		this.location_code = location_code;
		this.location_name = location_name;
		this.warehouse_code = warehouse_code;
		this.create_date = create_date;
		this.created_by = created_by;
	}

	@Override
	public String toString() {
		return "Location [location_code=" + location_code + ", location_name=" + location_name + ", warehouse_code="
				+ warehouse_code + ", create_date=" + create_date + ", created_by=" + created_by + "]";
	}

		
}