/**
 * 
 */
package com.jlg.machine.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

/**
 * @author jhines
 *
 *From Thingworx
 *{
    "rows": [
        {
        	"Company": "SesameStreetRentals",
            "Fleet": "789XYZ",
            "FleetOwner": "Big Bird",
            "EquipmentID": "AKT10579",
            "EquipmentSN": "0300258369",
            "Make": "JLG",
            "ModelType": "Telescopic Boom Lifts",        	
            "ModelNumber": "600SLC",
            "OperatingHours": 12.13,            
            "LastReported": 1588222093263,
            "ConnectionProtocol": "wifi",
            "TerminalType": "hub",
            "TerminalNumber": "987654321",
			"Location": {
                "latitude": 0.0,
                "longitude": 0.0,
                "elevation": 0.0
            },       
            "HubName": "Molly Pitcher",
            "MachEnergState": false,
			"fuel_levelConverted": 0.0,
            "StateOfCharge": 0.0,                                            	
            "ActiveAlarm": false,
            
			"name": "19170045256",
            "description": "SLC Machine",
            "platfromHeightLimit": 100,
            "tags": [
                {
                    "vocabulary": "1001001",
                    "vocabularyTerm": "JLG"
                }
            ],    
        }
    ]
}
 *
 */
@JsonInclude(Include.NON_EMPTY)
public class MachineData {
	private String company;
	private String fleet;
	private String fleetOwner;
	private String equipmentID;
	private String equipmentSerialNumber; 
	private String make;
	private String modelType;
	private String modelNumber;
	private int operatingHours;
	private String lastReported;
	private String connectionProtocol;
	private String terminalType;
	private String terminalNumber;
	private String hub;
	private Location location;
	private Address address;
	private Boolean ignitionStatus; //MachEnergState now ignition
	private String fuelLevel;
	private String stateOfCharge;
	private Boolean activeAlarm;
	private int platformHeightLimit;
	private List<ModelTag> modelTags;
	private List<DataTableRow> heightRestrictionDropdown;
	
	private String name; // Thing Name
	private String description;
	private String siteNetwork;
	private EnvelopeHeatMap envelopeHeatMap;
	private int currentPlatformHeight;
	
	public String getCompany() {
		return company;
	}
	public void setCompany(String company) {
		this.company = company;
	}
	public String getFleet() {
		return fleet;
	}
	public void setFleet(String fleet) {
		this.fleet = fleet;
	}
	public String getFleetOwner() {
		return fleetOwner;
	}
	public void setFleetOwner(String fleetOwner) {
		this.fleetOwner = fleetOwner;
	}
	public String getEquipmentID() {
		return equipmentID;
	}
	public void setEquipmentID(String equipmentID) {
		this.equipmentID = equipmentID;
	}
	public String getEquipmentSerialNumber() {
		return equipmentSerialNumber;
	}
	public void setEquipmentSerialNumber(String equipmentSerialNumber) {
		this.equipmentSerialNumber = equipmentSerialNumber;
	}
	public String getMake() {
		return make;
	}
	public void setMake(String make) {
		this.make = make;
	}
	public String getModelType() {
		return modelType;
	}
	public void setModelType(String modelType) {
		this.modelType = modelType;
	}
	public String getModelNumber() {
		return modelNumber;
	}
	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public int getOperatingHours() {
		return operatingHours;
	}
	public void setOperatingHours(int operatingHours) {
		this.operatingHours = operatingHours;
	}
	public String getLastReported() {
		return lastReported;
	}
	public void setLastReported(String lastReported) {
		this.lastReported = lastReported;
	}
	public String getConnectionProtocol() {
		return connectionProtocol;
	}
	public void setConnectionProtocol(String connectionProtocol) {
		this.connectionProtocol = connectionProtocol;
	}
	public String getTerminalType() {
		return terminalType;
	}
	public void setTerminalType(String terminalType) {
		this.terminalType = terminalType;
	}
	public String getTerminalNumber() {
		return terminalNumber;
	}
	public void setTerminalNumber(String terminalNumber) {
		this.terminalNumber = terminalNumber;
	}
	public String getHub() {
		return hub;
	}
	public void setHub(String hub) {
		this.hub = hub;
	}
	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}
	
	public Boolean getIgnitionStatus() {
		return ignitionStatus;
	}
	public void setIgnitionStatus(Boolean ignitionStatus) {
		this.ignitionStatus = ignitionStatus;
	}
	public String getFuelLevel() {
		return fuelLevel;
	}
	public void setFuelLevel(String fuelLevel) {
		this.fuelLevel = fuelLevel;
	}
	public String getStateOfCharge() {
		return stateOfCharge;
	}
	public void setStateOfCharge(String stateOfCharge) {
		this.stateOfCharge = stateOfCharge;
	}
	public Boolean getActiveAlarm() {
		return activeAlarm;
	}
	public void setActiveAlarm(Boolean activeAlarm) {
		this.activeAlarm = activeAlarm;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
		
	public int getPlatformHeightLimit() {
		return platformHeightLimit;
	}
	public void setPlatformHeightLimit(int platformHeightLimit) {
		this.platformHeightLimit = platformHeightLimit;
	}
	public List<ModelTag> getModelTags() {
		return modelTags;
	}
	public void setModelTags(List<ModelTag> modelTags) {
		this.modelTags = modelTags;
	}
	
	
	public List<DataTableRow> getHeightRestrictionDropdown() {
		return heightRestrictionDropdown;
	}
	public void setHeightRestrictionDropdown(List<DataTableRow> heightRestrictionDropdown) {
		this.heightRestrictionDropdown = heightRestrictionDropdown;
	}
	public Address getAddress() {
		return address;
	}
	public void setAddress(Address address) {
		this.address = address;
	}
	
	public String getSiteNetwork() {
		return siteNetwork;
	}
	public void setSiteNetwork(String siteNetwork) {
		this.siteNetwork = siteNetwork;
	}
	
	public EnvelopeHeatMap getEnvelopeHeatMap() {
		return envelopeHeatMap;
	}
	public void setEnvelopeHeatMap(EnvelopeHeatMap envelopeHeatMap) {
		this.envelopeHeatMap = envelopeHeatMap;
	}

	public int getCurrentPlatformHeight() {
		return currentPlatformHeight;
	}
	public void setCurrentPlatformHeight(int currentPlatformHeight) {
		this.currentPlatformHeight = currentPlatformHeight;
	}
	
	public MachineData(String company, String fleet, String fleetOwner, String equipmentID,
			String equipmentSerialNumber, String make, String modelType, String modelNumber, int operatingHours,
			String lastReported, String connectionProtocol, String terminalType, String terminalNumber, String hub,
			Location location, Boolean ignitionStatus, String fuelLevel, String stateOfCharge, Boolean activeAlarm,
			String name, String description) {
		super();
		this.company = company;
		this.fleet = fleet;
		this.fleetOwner = fleetOwner;
		this.equipmentID = equipmentID;
		this.equipmentSerialNumber = equipmentSerialNumber;
		this.make = make;
		this.modelType = modelType;
		this.modelNumber = modelNumber;
		this.operatingHours = operatingHours;
		this.lastReported = lastReported;
		this.connectionProtocol = connectionProtocol;
		this.terminalType = terminalType;
		this.terminalNumber = terminalNumber;
		this.hub = hub;
		this.location = location;
		this.ignitionStatus = ignitionStatus;
		this.fuelLevel = fuelLevel;
		this.stateOfCharge = stateOfCharge;
		this.activeAlarm = activeAlarm;
		this.name = name;
		this.description = description;
	}
	public MachineData() {
		super();
	}
	
	
}
