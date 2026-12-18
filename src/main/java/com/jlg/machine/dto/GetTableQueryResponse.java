package com.jlg.machine.dto;

import java.util.List;

public class GetTableQueryResponse {

	private List<DataTableRow> tableRows;

	public List<DataTableRow> getTableRows() {
		return tableRows;
	}

	public void setTableRows(List<DataTableRow> tableRows) {
		this.tableRows = tableRows;
	}

	public GetTableQueryResponse() {
		super();
	}
}
