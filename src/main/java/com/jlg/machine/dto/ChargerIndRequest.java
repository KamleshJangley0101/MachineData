package com.jlg.machine.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChargerIndRequest {

    @NotBlank(message = "userId is required")
    @Schema(description = "User identifier", example = "tharris@jlg.com", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userId;

    @Schema(description = "Request source identifier", example = "3", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
    private Integer source;

    @NotBlank(message = "cn is required")
    @Schema(description = "Customer number", example = "1097801", requiredMode = Schema.RequiredMode.REQUIRED)
    private String cn;

    @NotEmpty(message = "machineSnList is required")
    @Schema(description = "List of machine serial numbers", example = "[\"M130019600\", \"M130019607\"]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<String> machineSnList;

    @NotNull(message = "chrgrIndCtrlReq is required")
    @Schema(description = "Charger indicator control request value", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer chrgrIndCtrlReq;
}
