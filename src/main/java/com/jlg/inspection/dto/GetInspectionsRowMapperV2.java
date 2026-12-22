package com.jlg.inspection.dto;

import java.sql.ResultSet;
import java.sql.SQLException;

public class GetInspectionsRowMapperV2 extends GetInspectionsRowMapper {

	@Override
	public GetInspection mapRow(ResultSet rs, int rowNum) throws SQLException {
		GetInspection inspection = super.mapRow(rs, rowNum);
		inspection.setInspectionType(rs.getString("inspection_type"));
		return inspection;
	}

}

