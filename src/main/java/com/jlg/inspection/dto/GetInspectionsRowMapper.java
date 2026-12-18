package com.jlg.inspection.dto;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class GetInspectionsRowMapper implements RowMapper<GetInspection>{

	@Override
	public GetInspection mapRow(ResultSet rs, int rowNum) throws SQLException {
		GetInspection inspection = new GetInspection();
		inspection.setInspectionId(rs.getLong("inspection_id"));
		inspection.setInspectionStatusName(rs.getString("inspection_status_name"));
		inspection.setSerialNumber(rs.getString("serial_number"));
		inspection.setCustomerAssetNumber(rs.getString("customer_asset_number"));
		inspection.setModelName(rs.getString("model_name"));
		inspection.setMakeName(rs.getString("make_name"));
		inspection.setShipToNumber(rs.getString("ship_to_number"));
		inspection.setLocation(rs.getString("department"));
		inspection.setXaStatus(rs.getString("machine_status"));
		inspection.setCustomerNumber(rs.getString("customer_number"));
		inspection.setCustomerName(rs.getString("customer_name"));
		inspection.setConfiguration(rs.getString("configuration"));
		inspection.setInspectorUsername(rs.getString("inspector_username"));
		inspection.setRejectedDate(rs.getString("rejected_date"));
		inspection.setRejectedByUsername(rs.getString("rejected_auditor_username"));
		inspection.setApprovedDate(rs.getString("approved_date"));
		inspection.setApprovedByUsername(rs.getString("approved_auditor_username"));		
		if (hasColumn(rs, "inspection_type")) {
			inspection.setInspectionType(rs.getString("inspection_type"));
		}
		inspection.getInspectionTotals().setPass_count(rs.getLong("pass_count"));
		inspection.getInspectionTotals().setReject_count(rs.getLong("reject_count"));
		inspection.getInspectionTotals().setNa_count(rs.getLong("na_count"));
		inspection.getInspectionTotals().setActive_count(rs.getLong("active_count"));
		inspection.getInspectionTotals().setCorrected_count(rs.getLong("corrected_count"));
		return inspection;
	}

	private boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
		ResultSetMetaData metaData = rs.getMetaData();
		int columnCount = metaData.getColumnCount();
		for (int i = 1; i <= columnCount; i++) {
			if (columnName.equalsIgnoreCase(metaData.getColumnLabel(i))) {
				return true;
			}
		}
		return false;
	}

}
