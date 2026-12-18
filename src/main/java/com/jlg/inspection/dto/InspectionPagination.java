package com.jlg.inspection.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class InspectionPagination {
	
	private int pageSize;
	private int pageNumber;
	private int totalPages;
	private String sortByField;
	private String sortDirection;
	private String nextUrl;
	public InspectionPagination() {
		super();
	}
	public InspectionPagination(int pageSize, int pageNumber, int totalPages, String sortByField, String sortDirection,
			String nextUrl) {
		super();
		this.pageSize = pageSize;
		this.pageNumber = pageNumber;
		this.totalPages = totalPages;
		this.sortByField = sortByField;
		this.sortDirection = sortDirection;
		this.nextUrl = nextUrl;
	}
}
