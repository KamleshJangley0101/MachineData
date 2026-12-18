package com.jlg.inspection.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AddRemoveInspectionItemsToPlanRequest {
	
	@NotNull
	private Long inspectionPlanId;
	@NotEmpty(message = "The list of inspection item ids cannot be empty")
	private List<Long> inspectionItemIds;
	private String message;
}
