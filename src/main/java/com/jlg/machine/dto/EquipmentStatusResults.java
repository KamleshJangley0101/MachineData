/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 *
 */
public class EquipmentStatusResults {
	
	private int ignitionOn;
	private int ignitionOff;
	private int fuelLevelFull;
	private int fuelLevelMid;
	private int fuelLevelLow;
	private int stateOfChargeFull;
	private int stateOfChargeMid;
	private int stateOfChargeLow;
	private int alarmsActive;
	private int alarmsNone;
	
	private int equipmentTotal;

	public int getIgnitionOn() {
		return ignitionOn;
	}

	public void setIgnitionOn(int ignitionOn) {
		this.ignitionOn = ignitionOn;
	}

	public int getIgnitionOff() {
		return ignitionOff;
	}

	public void setIgnitionOff(int ignitionOff) {
		this.ignitionOff = ignitionOff;
	}

	public int getFuelLevelFull() {
		return fuelLevelFull;
	}

	public void setFuelLevelFull(int fuelLevelFull) {
		this.fuelLevelFull = fuelLevelFull;
	}

	public int getFuelLevelMid() {
		return fuelLevelMid;
	}

	public void setFuelLevelMid(int fuelLevelMid) {
		this.fuelLevelMid = fuelLevelMid;
	}

	public int getFuelLevelLow() {
		return fuelLevelLow;
	}

	public void setFuelLevelLow(int fuelLevelLow) {
		this.fuelLevelLow = fuelLevelLow;
	}

	public int getStateOfChargeFull() {
		return stateOfChargeFull;
	}

	public void setStateOfChargeFull(int stateOfChargeFull) {
		this.stateOfChargeFull = stateOfChargeFull;
	}

	public int getStateOfChargeMid() {
		return stateOfChargeMid;
	}

	public void setStateOfChargeMid(int stateOfChargeMid) {
		this.stateOfChargeMid = stateOfChargeMid;
	}

	public int getStateOfChargeLow() {
		return stateOfChargeLow;
	}

	public void setStateOfChargeLow(int stateOfChargeLow) {
		this.stateOfChargeLow = stateOfChargeLow;
	}

	public int getAlarmsActive() {
		return alarmsActive;
	}

	public void setAlarmsActive(int alarmsActive) {
		this.alarmsActive = alarmsActive;
	}

	public int getAlarmsNone() {
		return alarmsNone;
	}

	public void setAlarmsNone(int alarmsNone) {
		this.alarmsNone = alarmsNone;
	}

	public int getEquipmentTotal() {
		return equipmentTotal;
	}

	public void setEquipmentTotal(int equipmentTotal) {
		this.equipmentTotal = equipmentTotal;
	}

	public EquipmentStatusResults(int ignitionOn, int ignitionOff, int fuelLevelFull, int fuelLevelMid,
			int fuelLevelLow, int stateOfChargeFull, int stateOfChargeMid, int stateOfChargeLow, int alarmsActive,
			int alarmsNone, int equipmentTotal) {
		super();
		this.ignitionOn = ignitionOn;
		this.ignitionOff = ignitionOff;
		this.fuelLevelFull = fuelLevelFull;
		this.fuelLevelMid = fuelLevelMid;
		this.fuelLevelLow = fuelLevelLow;
		this.stateOfChargeFull = stateOfChargeFull;
		this.stateOfChargeMid = stateOfChargeMid;
		this.stateOfChargeLow = stateOfChargeLow;
		this.alarmsActive = alarmsActive;
		this.alarmsNone = alarmsNone;
		this.equipmentTotal = equipmentTotal;
	}

	public EquipmentStatusResults() {
		super();
	}
	

}
