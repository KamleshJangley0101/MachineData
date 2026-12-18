package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetInspectionTotals {
	
	@JsonProperty("passCount")
	private Long pass_count;
	@JsonProperty("rejectCount")
	private Long reject_count;
	@JsonProperty("naCount")
	private Long na_count;
	@JsonProperty("OpenCount")
	private Long active_count;
	@JsonProperty("correctedCount")
	private Long corrected_count;
	
	public GetInspectionTotals() {
		super();
	}
	

}
