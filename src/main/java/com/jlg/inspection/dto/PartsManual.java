package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Entity
@Table(name = "parts_manual_serial_number_look_up", schema = "manuals")
public class PartsManual {

	@Id
	@JsonProperty("serialNumber")
	@NotBlank(message = "Serial Number is mandatory")
	private String serial_number;
	@JsonProperty("model")
	@NotBlank(message = "Model is mandatory")
	private String model;
	@JsonProperty("manual")
	@NotBlank(message = "Manual is mandatory")
	private String manual;
	@JsonProperty("brandCode")
	@NotBlank(message = "brandCode is mandatory")
	private String brand_code;
	
	public PartsManual() {
		super();
	}

	public PartsManual(@NotBlank(message = "Serial Number is mandatory") String serial_number,
			@NotBlank(message = "Model is mandatory") String model,
			@NotBlank(message = "Manual is mandatory") String manual,
			@NotBlank(message = "brandCode is mandatory") String brand_code) {
		super();
		this.serial_number = serial_number;
		this.model = model;
		this.manual = manual;
		this.brand_code = brand_code;
	}
	
}
