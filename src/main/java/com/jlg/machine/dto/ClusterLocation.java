package com.jlg.machine.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClusterLocation {

	private BigDecimal elev;
	private BigDecimal lat;
	private BigDecimal lng;
}
