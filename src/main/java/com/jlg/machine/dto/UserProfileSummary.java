package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileSummary {

  private String firstName;
  private String lastName;
  private String emailAddress;

}
