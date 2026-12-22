# Implementation Plan: Integrate Gateway with QAPI Commander Service (`O20R-12407`)

## Overview
Expose a new `POST` passthrough endpoint in the `MachineData` Gateway service at `/machine/api/v1/chargerind/request` that forwards requests to the Connected Solutions QAPI Commander endpoint (`/commander/command/chargerind-req` on `aks-config.serviceBaseUri`) and returns the downstream response as-is, following the exact pattern used by existing Commander endpoints (`digitalAccessControlRequest` and `machineFeatureConfiguration`).

---

## Proposed Minimal Changes

All changes are **purely additive** and reuse existing infrastructure (`AKSConfig`, `exeWebClientRequestPost`, `GenericMachineResponseVO`, `BaseController`).

### 1. Configuration
- **`src/main/resources/application.properties`**
  - Add:
    ```properties
    aks-config.chargerIndRequestUri=/command/chargerind-req
    ```
  - Reuses existing `aks-config.serviceBaseUri`, `aks-config.commanderUri=/commander`, and `aks-config.clusterAppKey`.

- **`src/main/java/com/jlg/machine/config/AKSConfig.java`**
  - Add field:
    ```java
    private String chargerIndRequestUri;
    ```

### 2. Request & Response DTOs (in `com.jlg.machine.dto`)
Follow the existing Lombok `@Data` pattern (matching `DigitalAccessControlRequest`, `DigitalAccessControlResponse`, `MachineFeatureConfigRequest`, `MachineFeatureConfigResponse`), with Swagger `@Schema` annotations to document fields and required parameters:

- **`src/main/java/com/jlg/machine/dto/ChargerIndRequest.java`** *(new)*
  - `userId` (`String`)
  - `source` (`Integer`)
  - `cn` (`String`)
  - `machineSnList` (`List<String>`)
  - `chrgrIndCtrlReq` (`Integer`)

- **`src/main/java/com/jlg/machine/dto/ChargerIndResponse.java`** *(new)*
  - `results` (`List<ChargerIndResult>`)

- **`src/main/java/com/jlg/machine/dto/ChargerIndResult.java`** *(new)*
  - `serialNumber` (`String`)
  - `status` (`String`)
  - *(Optional/TBD)* `error` (`String`, `@JsonInclude(JsonInclude.Include.NON_NULL)`) if per-item errors can be returned.

### 3. Service Layer
- **`src/main/java/com/jlg/machine/services/MachineDataService.java`**
  - Add a new method (mirroring `getDigitalAccessControlRequest` and `getMachineFeatureConfiguration`):
    ```java
    public GenericMachineResponseVO submitChargerIndRequest(ChargerIndRequest request)
    ```
  - Serializes `request` with `ObjectMapper` (throwing `InternalServiceException` on `JsonProcessingException`) and calls:
    ```java
    exeWebClientRequestPost(
        jsonBodyRequest,
        aksConfig.getCommanderUri() + aksConfig.getChargerIndRequestUri(),
        aksConfig.getClusterAppKey());
    ```

### 4. Controller & Swagger Documentation
- **`src/main/java/com/jlg/machine/controllers/MachineController.java`**
  - Add a new `POST` endpoint under the Commander section:
    - Mapping: `API_VERSION_1 + "/chargerind/request"` (resolves to `/machine/api/v1/chargerind/request` via `server.servlet.context-path=/machine`).
    - Consumes/Produces: `MediaType.APPLICATION_JSON_VALUE`.
    - Security: `@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})` *(to be confirmed — see Open Questions)*.
    - Swagger annotations: `@Operation` and `@ApiResponses` referencing `ChargerIndResponse.class`, plus Javadoc matching the existing Commander endpoints.
    - Delegates to `mdService.submitChargerIndRequest(request)` and returns `ResponseEntity<String>(response.getJsonResponse(), response.getStatus())`.

---

## Impact Analysis (Affected Code & Features)

| Area | Change Type | Impact on Existing Features |
| :--- | :--- | :--- |
| `application.properties` | Additive property | **None.** Existing properties and URIs are untouched. |
| `AKSConfig.java` | Additive field | **None.** Existing getters/setters and bindings are untouched. |
| `com.jlg.machine.dto.*` | 3 new DTO classes | **None.** No existing DTOs are modified. |
| `MachineDataService.java` | 1 new method | **None.** Reuses existing `exeWebClientRequestPost` without modifying it. |
| `MachineController.java` | 1 new endpoint method | **None.** Existing `/dac/request`, `/machineconfig`, OTA, and other endpoints are untouched. |
| Security / Routing | Uses existing `@Secured` & `API_VERSION_1` | **None.** No changes to `WebSecurityConfig` or shared filters. |

---

## Open Questions (Need Confirmation Before Implementation)

1. **Required Parameters in Swagger & Validation:** Which fields in `ChargerIndRequest` (`userId`, `source`, `cn`, `machineSnList`, `chrgrIndCtrlReq`) are **required** vs. optional? Also, should the Gateway only document them in Swagger and pass the request straight through to Commander (like `/dac/request` and `/machineconfig`), or should it enforce `@Valid` / bean validation?
2. **`@Secured` Roles:** Should this endpoint use `@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.OLE_CLIENT_GROUP_ROLE})` (same as `/dac/request` and `/machineconfig`), or does ATG authenticate with a different role?
3. **Response Error Field / Error Statuses:** Can the QAPI Commander `/command/chargerind-req` endpoint return an `error` field inside each item of `results` (like `DigitalAccessControlResponse` does) or HTTP `400` error payloads (like `/machineconfig`) that should also be documented in Swagger `@ApiResponses`?
4. **Unit Tests:** Notice `src/test` currently only contains inspection tests (`InspectionCompleteTest`, `InspectionPrepForCompleteTest`). Would you like new unit tests added for this controller/service method as part of this change?
