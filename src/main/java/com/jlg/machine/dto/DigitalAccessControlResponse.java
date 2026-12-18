package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DigitalAccessControlResponse {

  private String serialNumber;
  private String status;
  private String error;

}
