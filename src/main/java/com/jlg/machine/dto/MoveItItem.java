package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class MoveItItem {	
	private String path;
	private String uploadStamp;
	private Boolean isNew;
	private String name;
	private Integer size;
	private String id;
}
