package com.jlg.machine.dto;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SimpleErrorList {

  private String message;	
  @JsonInclude(JsonInclude.Include.NON_EMPTY)	
  private List<String> errors = new ArrayList<>();
  
  public void addError(String value) {
      this.errors.add(value);
  }
}
