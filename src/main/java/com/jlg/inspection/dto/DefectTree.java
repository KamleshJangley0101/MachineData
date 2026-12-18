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
@Table(name = "defect_tree_james", schema = "inspection")
public class DefectTree {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@JsonProperty("treeId")
	private Long tree_id;
	@JsonProperty("treeVersion")
	private Long tree_version;
	@JsonProperty("treeJson")
	private String tree_json;
	@CreationTimestamp
	@JsonProperty("createDate")
	private Timestamp create_date;
	
	public Long getTree_id() {
		return tree_id;
	}
	public void setTree_id(Long tree_id) {
		this.tree_id = tree_id;
	}
	public Long getTree_version() {
		return tree_version;
	}
	public void setTree_version(Long tree_version) {
		this.tree_version = tree_version;
	}
	public String getTree_json() {
		return tree_json;
	}
	public void setTree_json(String tree_json) {
		this.tree_json = tree_json;
	}
	public Timestamp getCreate_date() {
		return create_date;
	}
	public void setCreate_date(Timestamp create_date) {
		this.create_date = create_date;
	}
	public DefectTree(Long tree_version, String tree_json) {
		super();
		this.tree_version = tree_version;
		this.tree_json = tree_json;
	}
	public DefectTree() {
		super();
	}
	public DefectTree(String tree_json) {
		super();
		this.tree_json = tree_json;
	}
	public DefectTree(Long tree_version, String tree_json, Timestamp create_date) {
		super();
		this.tree_version = tree_version;
		this.tree_json = tree_json;
		this.create_date = create_date;
	}
	
}
