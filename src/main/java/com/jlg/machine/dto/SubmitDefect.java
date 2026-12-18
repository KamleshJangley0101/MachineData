package com.jlg.machine.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubmitDefect {

	@NotBlank(message = "Product Type is mandatory")
	private String productType;
	@NotBlank(message = "Component is mandatory")
	private String component;
	@NotBlank(message = "Sub Component is mandatory")
	private String subcomponent;
	@NotBlank(message = "Defect is mandatory")
	private String defect;
}
