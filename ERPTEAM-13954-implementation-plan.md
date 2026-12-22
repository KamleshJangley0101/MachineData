# Implementation Plan: ERPTEAM-13954 — Create `v2` of `/inspection/inspections/filters` with `inspectionTypeIds` Filter & `inspectionType` Response Field

## 1. Goal
Create a **new `v2` endpoint** (`GET /api/v2/inspection/inspections/filters`) while leaving **`v1` (`GET /api/v1/inspection/inspections/filters`) completely unchanged**.

The `v2` endpoint will:
1. Accept an optional `inspectionTypeIds` query parameter (comma-separated integer IDs, e.g., `1` or `1,2`, matching `inspectionStatusIds`).
2. Filter inspections and total record count by `inspectionTypeIds` via `inspections` → `inspection_plan` → `inspection_type`.
3. Return an additional `inspectionType` field (containing `inspection_type.name`) in each inspection item of the response.

---

## 2. Confirmed Design Decisions
- **Versioning:** Use `API_VERSION_2` (`"/api/v2"`, already defined in `BaseController.java`) for the new endpoint; do **not** modify the `API_VERSION_1` endpoint or its service methods.
- **Query Parameter:** `inspectionTypeIds` (`@RequestParam(required = false)`), accepting comma-separated integer IDs (e.g., `1` or `1,2`), matching `inspectionStatusIds`.
- **Response Field:** CamelCase JSON key `inspectionType` on `GetInspection` (no `@JsonProperty` needed, matching all other fields in `GetInspection`), returning `inspection_type.name`.
- **Database Join Path:**
  - `inspection.inspections` (`i.inspection_plan_id`)
  - → `inspection.inspection_plan` (`ip.inspection_plan_id`, `ip.inspection_type_id`)
  - → `inspection.inspection_type` (`it.inspection_type_id`, `it.name`)
- **Sorting:** No changes to `MachineConstants.INSPECTION_PAGINATION_SORT_FIELDS` (`sortByField` remains unchanged).

---

## 3. Minimal File-by-File Changes

### 3.1 `src/main/java/com/jlg/inspection/dto/GetInspection.java`
- Add the `inspectionType` field (no `@JsonProperty` needed, matching the camelCase convention of all existing fields in `GetInspection`):
  ```java
  private String inspectionType;
  ```
- **Why this does not affect `v1`:** `GetInspection` is annotated with `@JsonInclude(JsonInclude.Include.NON_NULL)`. For `v1` calls, `inspectionType` remains `null`, so Jackson omits `"inspectionType"` from the `v1` JSON response—keeping `v1` output identical.

### 3.2 `src/main/java/com/jlg/inspection/dto/GetInspectionsRowMapperV2.java` (New)
- **Do not modify** `GetInspectionsRowMapper.java` (keeps `v1` and `getInspectionsByFilters` completely untouched).
- Create `GetInspectionsRowMapperV2 extends GetInspectionsRowMapper`:
  ```java
  @Override
  public GetInspection mapRow(ResultSet rs, int rowNum) throws SQLException {
      GetInspection inspection = super.mapRow(rs, rowNum);
      inspection.setInspectionType(rs.getString("inspection_type"));
      return inspection;
  }
  ```

### 3.3 `src/main/java/com/jlg/machine/controllers/InspectionController.java`
- **Add** a new `v2` endpoint method `getInspectionsByFiltersV2` (leaving the existing `v1` `getInspectionsByFilters` method completely untouched):
  - Annotation:
    - `@Secured({MachineConstants.OLE_ADMIN_GROUP_ROLE, MachineConstants.CLEARSKY_MOBILE_GROUP_ROLE})`
    - `@GetMapping(API_VERSION_2 + "/inspection/inspections/filters")`
  - Parameters: same as `v1` (`locationCodes`, `inspectionStatusIds`, `serialNumber`, `pageNumber`, `pageSize`, `sortByField`, `sortDirection`, `HttpServletRequest request`) **plus** `@RequestParam(required = false) String inspectionTypeIds`.
  - Behavior:
    - Log parameters including `inspectionTypeIds`.
    - Call `sqlService.getInspectionsByFiltersWithPaginationV2(locationCodes, inspectionStatusIds, serialNumber, inspectionTypeIds, pageNumber, pageSize, sortByField, sortDirection)`.
    - Call `sqlService.getInspectionsByFiltersWithPaginationTotalRecordsV2(locationCodes, inspectionStatusIds, serialNumber, inspectionTypeIds)`.
    - Compute `totalPages` and return `new GetInspectionWithPagination(inspections, pagination)`.

### 3.4 `src/main/java/com/jlg/machine/services/AzureSqlService.java`
- **Do not modify** the existing `v1` methods (`getInspectionsByFilters`, `getInspectionsByFiltersWithPagination`, `getInspectionsByFiltersWithPaginationTotalRecords`).
- **Add two new methods:**

1. **`getInspectionsByFiltersWithPaginationV2(...)`**
   - Parameters: `locationCodes`, `inspectionStatusIds`, `serialNumber`, `inspectionTypeIds`, `pageNumber`, `pageSize`, `sortByField`, `sortDirection`.
   - `SELECT`: Same columns as `v1` plus `, it.name AS inspection_type`.
   - `FROM` / `JOIN`: Same joins as `v1` plus:
     ```sql
     LEFT JOIN [inspection].[inspection_plan] AS ip ON i.inspection_plan_id = ip.inspection_plan_id
     LEFT JOIN [inspection].[inspection_type] AS it ON ip.inspection_type_id = it.inspection_type_id
     ```
     *(Using `LEFT JOIN` ensures inspections with a `NULL` or missing `inspection_plan_id` are still returned when `inspectionTypeIds` is not provided.)*
   - `WHERE`: Same filter logic as `v1` (`serialNumber`, `locationCodes`, `inspectionStatusIds`, `ms.machine_status NOT IN ('SACHG', 'SCTRN')`), plus when `StringUtils.isNotBlank(inspectionTypeIds)`:
     - Chain with `AND` if any prior condition was appended.
     - Split by `","` (matching `inspectionStatusIds`):
       - Single ID → `it.inspection_type_id = <id>`
       - Multiple IDs → `it.inspection_type_id in (<ids>)`
     - Ensure `ms.machine_status NOT IN ('SACHG', 'SCTRN')` checks `hasCondition` so `AND` is prepended properly.
   - `ORDER BY` / `OFFSET` / `FETCH NEXT`: Same as `v1`.
   - Row mapping: Use `new GetInspectionsRowMapperV2()`.

2. **`getInspectionsByFiltersWithPaginationTotalRecordsV2(...)`**
   - Parameters: `locationCodes`, `inspectionStatusIds`, `serialNumber`, `inspectionTypeIds`.
   - `FROM` / `JOIN`: Add the same `LEFT JOIN`s for `inspection_plan` and `inspection_type`.
   - `WHERE`: Inline the same `WHERE` clause logic (matching `v1`'s style) so `totalRecords` and `totalPages` match `getInspectionsByFiltersWithPaginationV2`.

---

## 4. Impact & Regression Analysis

| Component / Feature | Impact | Details |
| :--- | :--- | :--- |
| **`GET /api/v1/inspection/inspections/filters`** | **None (unchanged)** | Controller method, SQL queries, and `v1` JSON response remain identical (`inspectionType` is `null` and omitted by `@JsonInclude(NON_NULL)`). |
| **`GET /api/v2/inspection/inspections/filters`** | **New endpoint** | Adds `inspectionTypeIds` filter (comma-separated `inspection_type_id` values) and returns `inspectionType` in each `GetInspection` item. |
| **`AzureSqlService.getInspectionsByFilters(...)`** | **None** | Untouched; uses the original `GetInspectionsRowMapper` while `v2` uses `GetInspectionsRowMapperV2`. |
| **Sorting (`MachineConstants.INSPECTION_PAGINATION_SORT_FIELDS`)** | **None** | Untouched as requested. |
| **Other `InspectionController` endpoints & `InspectionService`** | **None** | No other endpoints or services are modified or share the new `V2` methods. |

---

## 5. Verification Plan
1. **Build & Unit Tests:** Run `mvn test` to verify compilation and existing tests pass.
2. **`v1` Regression Check:** Call `GET /api/v1/inspection/inspections/filters` and confirm the response payload and pagination are unchanged (and `"inspectionType"` is not present).
3. **`v2` Functional Checks:**
   - Call `GET /api/v2/inspection/inspections/filters` **without** `inspectionTypeIds` → verify all expected records return and each item includes `"inspectionType": "<name>"`.
   - Call **with** single `inspectionTypeIds=1` → verify only matching inspections return and `totalPages` reflects the filtered count.
   - Call **with** multiple `inspectionTypeIds=1,2` → verify only matching inspections return.
   - Combine `inspectionTypeIds` with `locationCodes`, `inspectionStatusIds`, and `serialNumber` → verify SQL `AND` chaining has no syntax errors.
