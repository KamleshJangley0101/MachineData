package com.jlg.inspection.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jlg.inspection.dto.InspectionMachine;

import jakarta.transaction.Transactional;
@Repository
public interface InspectionMachineRepository extends CrudRepository<InspectionMachine, String> {
	@Query(
			value = "SELECT serial_number, customer_asset_number, ship_to_number, department, machine_status, customer_number, customer_name, configuration, model_name FROM inspection.machines WHERE serial_number = :serial_number",
			nativeQuery = true
		)
	InspectionMachineSlimView getMachineDetailsSlim(@Param("serial_number") String serial_number);
	
	@Query(
			value = "SELECT serial_number, customer_asset_number, ship_to_number, department, machine_status, customer_number, customer_name, configuration, model_name FROM inspection.machines WHERE machine_status <> 'SHIPD'",
			nativeQuery = true
		)
	List<InspectionMachineSlimView> getAllMachinesNotShipped();
	
	@Query(
			value = "UPDATE inspection.machines SET machine_hours = :machineHours WHERE serial_number = :serialNumber",
			nativeQuery = true
		)
	@Modifying
    @Transactional
	void updateMachineHoursBySerialNumber(@Param("machineHours") String machineHours, @Param("serialNumber") String serialNumber);
	
	@Query(
			value = "UPDATE inspection.machines SET machine_status = :status, configuration = :configuration WHERE serial_number = :serialNumber",
			nativeQuery = true
		)
	@Modifying
    @Transactional
	void updateMachineStatusAndConfig(@Param("serialNumber") String serialNumber, @Param("status") String status, @Param("configuration") String configuration);
}
