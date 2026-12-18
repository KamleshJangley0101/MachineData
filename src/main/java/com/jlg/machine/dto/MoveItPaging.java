package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@JsonPropertyOrder({
"page",
"perPage",
"totalItems",
"totalPages"
})
public class MoveItPaging {
	private Integer page;
	private Integer perPage;
	private Integer totalItems;
	private Integer totalPages;
}
