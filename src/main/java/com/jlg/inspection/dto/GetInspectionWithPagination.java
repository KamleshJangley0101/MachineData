package com.jlg.inspection.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonPropertyOrder({"pagination", "inspections"})
public class GetInspectionWithPagination {
	
	private List<GetInspection> inspections;
	private InspectionPagination pagination;
	
	public GetInspectionWithPagination() {
		super();
	}

	public GetInspectionWithPagination(List<GetInspection> inspections, InspectionPagination pagination) {
		super();
		this.inspections = inspections;
		this.pagination = pagination;
	}
}
