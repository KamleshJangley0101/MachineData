package com.jlg.machine.exceptions;

import lombok.Getter;

@Getter
public class ApimErrorResponse {

  private final String error = "An error has occurred. Please try again. If you continue to have issues, please contact support.";
}
