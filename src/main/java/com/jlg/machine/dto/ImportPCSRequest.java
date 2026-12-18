package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_EMPTY)
public class ImportPCSRequest {
	private List<ImportItem> items;
	
	public List<ImportItem> getItems() {
		return items;
	}


	public void setItems(List<ImportItem> items) {
		this.items = items;
	}


	public ImportPCSRequest() {
		super();
	}
	
	
}
