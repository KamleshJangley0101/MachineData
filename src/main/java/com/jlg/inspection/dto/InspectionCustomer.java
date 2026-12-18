package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customer", schema = "inspection")
@Getter
@Setter
public class InspectionCustomer {

	@Id
	@JsonProperty("customerNumber")
	@NotBlank(message = "customerNumber is required")
	private String customer_number;
	@JsonProperty("customerName")
	@NotBlank(message = "customerName is required")
	private String customer_name;		  
	@JsonProperty("contactEmail")
	@NotBlank(message = "contactEmail is required")
	private String contact_email;	  
	@JsonProperty("notificationEmail")
	@NotBlank(message = "notificationEmail is required")
	private String notification_email;
	@JsonProperty("streetAddress")
	private String street_address;
	@JsonProperty("city")
	private String city;
	@JsonProperty("state")
	private String state;
	@JsonProperty("zipCode")
	private String zip_code;
	@JsonProperty("country")
	private String country;
	@JsonProperty("isActive")
	private String active_flag;
	
	public InspectionCustomer(String customer_number, String customer_name, String contact_email,
			String notification_email, String street_address, String city, String state,
			String zip_code, String country) {
		super();
		this.customer_number = customer_number;
		this.customer_name = customer_name;
		this.contact_email = contact_email;
		this.notification_email = notification_email;
		this.street_address = street_address;
		this.city = city;
		this.state = state;
		this.zip_code = zip_code;
		this.country = country;
	}

	public InspectionCustomer() {
		super();
	}

	@Override
	public String toString() {
		return "InspectionCustomer [customer_number=" + customer_number + ", customer_name=" + customer_name
				+ ", contact_email=" + contact_email + ", notification_email=" + notification_email
				+ ", street_address=" + street_address + ", city=" + city + ", state=" + state + ", zip_code="
				+ zip_code + ", country=" + country + ", active_flag=" + active_flag + "]";
	}
	
}
