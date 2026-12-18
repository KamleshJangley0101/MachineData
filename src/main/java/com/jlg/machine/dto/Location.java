package com.jlg.machine.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/*
 *  "Location": {
                "latitude": 36.749,
                "longitude": -76.035,
                "elevation": 11.953
            }
 */
@JsonInclude(Include.NON_EMPTY)
public class Location {
	
	private BigDecimal latitude;
	private BigDecimal longitude;
	private BigDecimal elevation;
	private String units;
	
	public BigDecimal getLatitude() {
		return latitude;
	}
	public void setLatitude(BigDecimal latitude) {
		this.latitude = latitude;
	}
	public BigDecimal getLongitude() {
		return longitude;
	}
	public void setLongitude(BigDecimal longitude) {
		this.longitude = longitude;
	}
	public BigDecimal getElevation() {
		return elevation;
	}
	public void setElevation(BigDecimal elevation) {
		this.elevation = elevation;
	}
	
	public String getUnits() {
		return units;
	}
	public void setUnits(String units) {
		this.units = units;
	}
	public Location(BigDecimal latitude, BigDecimal longitude, BigDecimal elevation) {
		super();
		this.latitude = latitude;
		this.longitude = longitude;
		this.elevation = elevation;
	}
	public Location(BigDecimal latitude, BigDecimal longitude, BigDecimal elevation, String units) {
		super();
		this.latitude = latitude;
		this.longitude = longitude;
		this.elevation = elevation;
		this.units = units;
	}
	public Location() {
		super();
	}
		
	
}
