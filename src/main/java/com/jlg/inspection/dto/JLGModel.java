package com.jlg.inspection.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Table(name = "jlg_models_look_up", schema = "manuals")
@Data
public class JLGModel {

	@Id
	@JsonProperty("xaModel")
	@NotBlank(message = "XA Model is mandatory")
	private String xa_model;
	@JsonProperty("publicationModel")
	@NotBlank(message = "Publication Model is mandatory")
	private String publication_model;
}
