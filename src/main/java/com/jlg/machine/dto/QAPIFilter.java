package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
"column",
"filterType",
"values"
})
public class QAPIFilter {
	
	@JsonProperty("column")
	private String column;
	@JsonProperty("filterType")
	private String filterType;
	@JsonProperty("values")
	private List<Object> values = null;
	@JsonProperty("operator")
	private String operator;
	
	
	@JsonProperty("column")
	public String getColumn() {
	return column;
	}

	@JsonProperty("column")
	public void setColumn(String column) {
	this.column = column;
	}

	@JsonProperty("filterType")
	public String getFilterType() {
	return filterType;
	}

	@JsonProperty("filterType")
	public void setFilterType(String filterType) {
	this.filterType = filterType;
	}

	@JsonProperty("values")
	public List<Object> getValues() {
	return values;
	}

	@JsonProperty("values")
	public void setValues(List<Object> values) {
	this.values = values;
	}

	@JsonProperty("operator")
	public String getOperator() {
	return operator;
	}

	@JsonProperty("operator")
	public void setOperator(String operator) {
	this.operator = operator;
	}
	
	@Override
	public String toString() {
		return "QAPIFilter [column=" + column + ", filterType=" + filterType + ", values=" + values + ", operator="
				+ operator + "]";
	}

	public QAPIFilter() {
		super();	
	}

	
}
