package com.jlg.machine.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class ChargerIndResponse {

    @Schema(description = "List of per-machine charger indicator request results")
    private List<ChargerIndResult> results;
}
