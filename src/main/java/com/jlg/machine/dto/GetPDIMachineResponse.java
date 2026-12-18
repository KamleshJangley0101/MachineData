package com.jlg.machine.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
"value"
})
public class GetPDIMachineResponse {
	
	private List<PDIMachine> value = new ArrayList<PDIMachine>();
	private String errorDescription;

	@JsonProperty("pdiMachineList")
	public List<PDIMachine> getPdiMachineList() {
	return value;
	}

	@JsonProperty("value")
	public void setPdiMachineList(List<PDIMachine> value) {
	this.value = value;
	}
	
	public void setPdiMachineToList(PDIMachine pdiMachine) {
		List<PDIMachine> pdiMachineList = new ArrayList<PDIMachine>();
		pdiMachineList.add(pdiMachine);
		this.value = pdiMachineList;
	}

	public String getErrorDescription() {
		return errorDescription;
	}

	public void setErrorDescription(String errorDescription) {
		this.errorDescription = errorDescription;
	}

	public GetPDIMachineResponse(String errorDescription) {
		super();
		this.errorDescription = errorDescription;
	}

	public GetPDIMachineResponse() {
		super();
	}
	
}
