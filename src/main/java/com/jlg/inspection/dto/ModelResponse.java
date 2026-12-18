package com.jlg.inspection.dto;

import lombok.Data;

@Data
public class ModelResponse {
	
	private String publicationModel;

	public ModelResponse(String publicationModel) {
		super();
		this.publicationModel = publicationModel;
	}

}
