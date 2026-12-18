package com.jlg.inspection.dto;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class GetItemDetailCommentRowMapper implements RowMapper<InspectionItemDetailComment>{

	@Override
	public InspectionItemDetailComment mapRow(ResultSet rs, int rowNum) throws SQLException {
		InspectionItemDetailComment itemDetailComment = new InspectionItemDetailComment();
		itemDetailComment.setInspection_item_detail_comment_id(rs.getLong("inspection_item_detail_comment_id"));
		itemDetailComment.setInspection_item_detail_id(rs.getLong("inspection_item_detail_id"));
		itemDetailComment.setUsername(rs.getString("username"));
		itemDetailComment.setComment(rs.getString("comment"));
		itemDetailComment.setComment_date(rs.getTimestamp("comment_date"));		
		return itemDetailComment;
	}

}
