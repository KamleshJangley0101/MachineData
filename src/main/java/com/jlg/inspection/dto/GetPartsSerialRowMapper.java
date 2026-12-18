package com.jlg.inspection.dto;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class GetPartsSerialRowMapper implements RowMapper<PartsManual>{

	@Override
	public PartsManual mapRow(ResultSet rs, int rowNum) throws SQLException {
		PartsManual partsManual = new PartsManual();
		partsManual.setSerial_number(rs.getString("serial_number"));
		partsManual.setModel(rs.getString("model"));
		partsManual.setManual(rs.getString("manual"));
		partsManual.setBrand_code(rs.getString("brand_code"));
		return partsManual;
	}

}
