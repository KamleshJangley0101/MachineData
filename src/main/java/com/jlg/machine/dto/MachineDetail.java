package com.jlg.machine.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
@JsonInclude(Include.NON_EMPTY)
public class MachineDetail {

	private String dateTime;
	private BigDecimal defRemaining;	
	private String intercoolerTemperature;
	private BigDecimal scrForcedStatus;
	private BigDecimal scrIntakeNox;
	private BigDecimal torqueRequest;
	private Location location;
	private String stateOfCharge;
	private BigDecimal oilPressure;
	private BigDecimal barometricPressure;
	private BigDecimal scrOutletNox;
	private String throttlePosition;
	private BigDecimal requestedTorque;
	private BigDecimal defTemperature;
	private BigDecimal engineSpeed;
	private BigDecimal fuelDeliveryPressure;
	private BigDecimal coolantTemperature;
	private String ecuTemperature;
	private BigDecimal scrCleanStatus;
	private String inletAirPressure;
	private BigDecimal intakeManifold1Pressure;
	private BigDecimal engineIdleFuelUsed;
	private BigDecimal intakeManifold1Temperature;
	private BigDecimal requestedSpeedLimit;
	private BigDecimal fuelConsumptionRate;
	private String batteryVoltage;
	private String timeSinceRegen;
	private BigDecimal fuelLevel;
	private String cumulativeIdleHours;
	private String cumulativeOperatingHours;
	private BigDecimal turboIntakeTemperature;
	private BigDecimal engineLoad;
	private BigDecimal turboIntakePressure;
	private boolean engineStatus;
	private String desiredOperatingSpeed;
	public String getDateTime() {
		return dateTime;
	}
	public void setDateTime(String dateTime) {
		this.dateTime = dateTime;
	}
	public BigDecimal getDefRemaining() {
		return defRemaining;
	}
	public void setDefRemaining(BigDecimal defRemaining) {
		this.defRemaining = defRemaining;
	}
	public String getIntercoolerTemperature() {
		return intercoolerTemperature;
	}
	public void setIntercoolerTemperature(String intercoolerTemperature) {
		this.intercoolerTemperature = intercoolerTemperature;
	}
	public BigDecimal getScrForcedStatus() {
		return scrForcedStatus;
	}
	public void setScrForcedStatus(BigDecimal scrForcedStatus) {
		this.scrForcedStatus = scrForcedStatus;
	}
	public BigDecimal getScrIntakeNox() {
		return scrIntakeNox;
	}
	public void setScrIntakeNox(BigDecimal scrIntakeNox) {
		this.scrIntakeNox = scrIntakeNox;
	}
	public BigDecimal getTorqueRequest() {
		return torqueRequest;
	}
	public void setTorqueRequest(BigDecimal torqueRequest) {
		this.torqueRequest = torqueRequest;
	}
	public Location getLocation() {
		return location;
	}
	public void setLocation(Location location) {
		this.location = location;
	}
	public String getStateOfCharge() {
		return stateOfCharge;
	}
	public void setStateOfCharge(String stateOfCharge) {
		this.stateOfCharge = stateOfCharge;
	}
	public BigDecimal getOilPressure() {
		return oilPressure;
	}
	public void setOilPressure(BigDecimal oilPressure) {
		this.oilPressure = oilPressure;
	}
	public BigDecimal getBarometricPressure() {
		return barometricPressure;
	}
	public void setBarometricPressure(BigDecimal barometricPressure) {
		this.barometricPressure = barometricPressure;
	}
	public BigDecimal getScrOutletNox() {
		return scrOutletNox;
	}
	public void setScrOutletNox(BigDecimal scrOutletNox) {
		this.scrOutletNox = scrOutletNox;
	}
	public String getThrottlePosition() {
		return throttlePosition;
	}
	public void setThrottlePosition(String throttlePosition) {
		this.throttlePosition = throttlePosition;
	}
	public BigDecimal getRequestedTorque() {
		return requestedTorque;
	}
	public void setRequestedTorque(BigDecimal requestedTorque) {
		this.requestedTorque = requestedTorque;
	}
	public BigDecimal getDefTemperature() {
		return defTemperature;
	}
	public void setDefTemperature(BigDecimal defTemperature) {
		this.defTemperature = defTemperature;
	}
	public BigDecimal getEngineSpeed() {
		return engineSpeed;
	}
	public void setEngineSpeed(BigDecimal engineSpeed) {
		this.engineSpeed = engineSpeed;
	}
	public BigDecimal getFuelDeliveryPressure() {
		return fuelDeliveryPressure;
	}
	public void setFuelDeliveryPressure(BigDecimal fuelDeliveryPressure) {
		this.fuelDeliveryPressure = fuelDeliveryPressure;
	}
	public BigDecimal getCoolantTemperature() {
		return coolantTemperature;
	}
	public void setCoolantTemperature(BigDecimal coolantTemperature) {
		this.coolantTemperature = coolantTemperature;
	}
	public String getEcuTemperature() {
		return ecuTemperature;
	}
	public void setEcuTemperature(String ecuTemperature) {
		this.ecuTemperature = ecuTemperature;
	}
	public BigDecimal getScrCleanStatus() {
		return scrCleanStatus;
	}
	public void setScrCleanStatus(BigDecimal scrCleanStatus) {
		this.scrCleanStatus = scrCleanStatus;
	}
	public String getInletAirPressure() {
		return inletAirPressure;
	}
	public void setInletAirPressure(String inletAirPressure) {
		this.inletAirPressure = inletAirPressure;
	}
	public BigDecimal getIntakeManifold1Pressure() {
		return intakeManifold1Pressure;
	}
	public void setIntakeManifold1Pressure(BigDecimal intakeManifold1Pressure) {
		this.intakeManifold1Pressure = intakeManifold1Pressure;
	}
	public BigDecimal getEngineIdleFuelUsed() {
		return engineIdleFuelUsed;
	}
	public void setEngineIdleFuelUsed(BigDecimal engineIdleFuelUsed) {
		this.engineIdleFuelUsed = engineIdleFuelUsed;
	}
	public BigDecimal getIntakeManifold1Temperature() {
		return intakeManifold1Temperature;
	}
	public void setIntakeManifold1Temperature(BigDecimal intakeManifold1Temperature) {
		this.intakeManifold1Temperature = intakeManifold1Temperature;
	}
	public BigDecimal getRequestedSpeedLimit() {
		return requestedSpeedLimit;
	}
	public void setRequestedSpeedLimit(BigDecimal requestedSpeedLimit) {
		this.requestedSpeedLimit = requestedSpeedLimit;
	}
	public BigDecimal getFuelConsumptionRate() {
		return fuelConsumptionRate;
	}
	public void setFuelConsumptionRate(BigDecimal fuelConsumptionRate) {
		this.fuelConsumptionRate = fuelConsumptionRate;
	}
	public String getBatteryVoltage() {
		return batteryVoltage;
	}
	public void setBatteryVoltage(String batteryVoltage) {
		this.batteryVoltage = batteryVoltage;
	}
	public String getTimeSinceRegen() {
		return timeSinceRegen;
	}
	public void setTimeSinceRegen(String timeSinceRegen) {
		this.timeSinceRegen = timeSinceRegen;
	}
	public BigDecimal getFuelLevel() {
		return fuelLevel;
	}
	public void setFuelLevel(BigDecimal fuelLevel) {
		this.fuelLevel = fuelLevel;
	}
	public String getCumulativeIdleHours() {
		return cumulativeIdleHours;
	}
	public void setCumulativeIdleHours(String cumulativeIdleHours) {
		this.cumulativeIdleHours = cumulativeIdleHours;
	}
	public String getCumulativeOperatingHours() {
		return cumulativeOperatingHours;
	}
	public void setCumulativeOperatingHours(String cumulativeOperatingHours) {
		this.cumulativeOperatingHours = cumulativeOperatingHours;
	}
	public BigDecimal getTurboIntakeTemperature() {
		return turboIntakeTemperature;
	}
	public void setTurboIntakeTemperature(BigDecimal turboIntakeTemperature) {
		this.turboIntakeTemperature = turboIntakeTemperature;
	}
	public BigDecimal getEngineLoad() {
		return engineLoad;
	}
	public void setEngineLoad(BigDecimal engineLoad) {
		this.engineLoad = engineLoad;
	}
	public BigDecimal getTurboIntakePressure() {
		return turboIntakePressure;
	}
	public void setTurboIntakePressure(BigDecimal turboIntakePressure) {
		this.turboIntakePressure = turboIntakePressure;
	}
	public boolean isEngineStatus() {
		return engineStatus;
	}
	public void setEngineStatus(boolean engineStatus) {
		this.engineStatus = engineStatus;
	}
	public String getDesiredOperatingSpeed() {
		return desiredOperatingSpeed;
	}
	public void setDesiredOperatingSpeed(String desiredOperatingSpeed) {
		this.desiredOperatingSpeed = desiredOperatingSpeed;
	}
	public MachineDetail() {
		super();
	}
}
