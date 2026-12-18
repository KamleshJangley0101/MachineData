package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
"ClassCode",
"ClassCodeDescription"
})
public class PDIMachineConfig {

	@JsonProperty("ClassCode")
	private String classCode;
	@JsonProperty("ClassCodeDescription")
	private String classCodeDescription;

	@JsonProperty("ClassCode")
	public String getClassCode() {
	return classCode;
	}

	@JsonProperty("ClassCode")
	public void setClassCode(String classCode) {
	this.classCode = classCode;
	}

	@JsonProperty("ClassCodeDescription")
	public String getClassCodeDescription() {
	return classCodeDescription;
	}

	@JsonProperty("ClassCodeDescription")
	public void setClassCodeDescription(String classCodeDescription) {
	this.classCodeDescription = classCodeDescription;
	}
}
