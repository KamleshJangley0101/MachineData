package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CreateInspectionExistingMachine {
	
	@NotEmpty(message = "serialNumber cannot be empty")
	private String serialNumber;
	private Long newInspectionId;
	
	public CreateInspectionExistingMachine() {
		super();
	}
}
