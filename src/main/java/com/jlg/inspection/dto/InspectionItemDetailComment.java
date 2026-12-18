package com.jlg.inspection.dto;

import java.sql.Timestamp;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inspection_item_detail_comments", schema = "inspection")
public class InspectionItemDetailComment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("inspectionItemDetailCommentId")
	private Long inspection_item_detail_comment_id;
	@JsonProperty("inspectionItemDetailId")
	private Long inspection_item_detail_id;	
	@JsonProperty("username")
	private String username;
	@JsonProperty("comment")
	private String comment;
	@CreationTimestamp
	@JsonProperty("comment_date")
	private Timestamp comment_date;
	public Long getInspection_item_detail_comment_id() {
		return inspection_item_detail_comment_id;
	}
	public void setInspection_item_detail_comment_id(Long inspection_item_detail_comment_id) {
		this.inspection_item_detail_comment_id = inspection_item_detail_comment_id;
	}
	public Long getInspection_item_detail_id() {
		return inspection_item_detail_id;
	}
	public void setInspection_item_detail_id(Long inspection_item_detail_id) {
		this.inspection_item_detail_id = inspection_item_detail_id;
	}
	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	
	public Timestamp getComment_date() {
		return comment_date;
	}
	public void setComment_date(Timestamp comment_date) {
		this.comment_date = comment_date;
	}
	public InspectionItemDetailComment() {
		super();
	
	}
	public InspectionItemDetailComment(Long inspection_item_detail_id, String username, String comment,
			Timestamp comment_date) {
		super();
		this.inspection_item_detail_id = inspection_item_detail_id;
		this.username = username;
		this.comment = comment;
		this.comment_date = comment_date;
	}
	
}
