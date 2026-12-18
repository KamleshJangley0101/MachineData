package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClearskySN {

	private String sn;
	private String eid;
	private String model;
	private String mgroup;
	private String cn;
	private String tid;
}
