package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MachineAConfig {
	
	@JsonProperty("combinedClassCode")
	private String combinedClassCode;
	@JsonProperty("classDescription")
	private String classDescription;	
}
