package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
"widget",
"cns",
"filters",
"expect"
})
public class GetQAPIMachinesRequest {
	@JsonProperty("widget")
	private String widget;
	@JsonProperty("cns")
	private List<String> cns = null;
	@JsonProperty("filters")
	private List<QAPIFilter> filters = null;
	@JsonProperty("expect")
	private String expect;
	
	@JsonProperty("operator")
	private String operator;
	
	

	@JsonProperty("widget")
	public String getWidget() {
	return widget;
	}

	@JsonProperty("widget")
	public void setWidget(String widget) {
	this.widget = widget;
	}

	@JsonProperty("cns")
	public List<String> getCns() {
	return cns;
	}

	@JsonProperty("cns")
	public void setCns(List<String> cns) {
	this.cns = cns;
	}

	@JsonProperty("filters")
	public List<QAPIFilter> getFilters() {
	return filters;
	}

	@JsonProperty("filters")
	public void setFilters(List<QAPIFilter> filters) {
	this.filters = filters;
	}
	
	@JsonProperty("operator")
	public String getOperator() {
	return operator;
	}

	@JsonProperty("operator")
	public void setOperator(String operator) {
	this.operator = operator;
	}

	@JsonProperty("expect")
	public String getExpect() {
	return expect;
	}

	@JsonProperty("expect")
	public void setExpect(String expect) {
	this.expect = expect;
	}
	
	
	@Override
	public String toString() {
		return "GetQAPIMachinesRequest [widget=" + widget + ", cns=" + cns + ", filters=" + filters + ", expect="
				+ expect + ", operator=" + operator + "]";
	}

	public GetQAPIMachinesRequest() {
		super();
	}
	
	

}