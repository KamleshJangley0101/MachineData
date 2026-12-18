package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkUserProfileResult {

  public static final String STATUS_PASS = "PASS";
  public static final String STATUS_FAIL = "FAIL";

  private String userIdentifier;
  private String status;
  private UserProfileSummary user;
  private String errorMessage;

}
