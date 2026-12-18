package com.jlg.machine.dto;

import java.util.List;

public class GetJLGLocationsResponse {
	
	private List<JLGLocation> locations;

	public List<JLGLocation> getLocations() {
		return locations;
	}

	public void setLocations(List<JLGLocation> locations) {
		this.locations = locations;
	}

	public GetJLGLocationsResponse(List<JLGLocation> locations) {
		super();
		this.locations = locations;
	}

	

}
