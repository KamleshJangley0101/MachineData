/**
 * 
 */
package com.jlg.machine.dto;

import java.util.List;

/**
 * @author jhines
 * 
 * 
 * "thingResults": {
                "rows": [
                    {
                        "description": "SLC Machine",
                        "name": "19170045256",
                        "parentName": "Things",
                        "parentType": "Things",
                        "type": "Thing"
                    }
                ]
            }
			
 * 
 * 
 */
public class GetAllMachinesByCustomerResponse {

	private String customerNumber;
	private List<MachineData> machines;
	
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public List<MachineData> getMachines() {
		return machines;
	}
	public void setMachines(List<MachineData> machines) {
		this.machines = machines;
	}
	public GetAllMachinesByCustomerResponse(String customerNumber, List<MachineData> machines) {
		super();
		this.customerNumber = customerNumber;
		this.machines = machines;
	}
	public GetAllMachinesByCustomerResponse() {
		super();
	}
	
}
