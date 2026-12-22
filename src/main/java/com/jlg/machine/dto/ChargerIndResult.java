package com.jlg.machine.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChargerIndResult {

    @Schema(description = "Machine serial number", example = "X122400102")
    private String serialNumber;

    @Schema(description = "Command execution status", example = "SUCCESS")
    private String status;

    @Schema(description = "Error message if the command failed for this machine")
    private String error;
}
