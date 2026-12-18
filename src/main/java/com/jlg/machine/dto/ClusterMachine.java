package com.jlg.machine.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClusterMachine {
	
	private String sn;
	private String model;
	private Integer na;
	private boolean hib;
	private String eid;
	private BigDecimal copHrs;
	private ClusterLocation loc;

}
