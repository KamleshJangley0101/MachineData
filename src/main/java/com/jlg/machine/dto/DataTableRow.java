/**
 * 
 */
package com.jlg.machine.dto;

/**
 * @author jhines
 * Thingworx Response
 * {
        "LABEL": "Restricted at 135 feet",
        "OLE_DETAILS_ID": 4,
        "OLE_ID": 1,
        "VALUE": "135"
    }
 *
 */
public class DataTableRow {

	private int OleId;
	private int OleDetailId;
	private String label;
	private String value;
	public int getOleId() {
		return OleId;
	}
	public void setOleId(int oleId) {
		OleId = oleId;
	}
	public int getOleDetailId() {
		return OleDetailId;
	}
	public void setOleDetailId(int oleDetailId) {
		OleDetailId = oleDetailId;
	}
	public String getLabel() {
		return label;
	}
	public void setLabel(String label) {
		this.label = label;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public DataTableRow() {
		super();
	}
	public DataTableRow(int oleId, int oleDetailId, String label, String value) {
		super();
		OleId = oleId;
		OleDetailId = oleDetailId;
		this.label = label;
		this.value = value;
	}
	
	
}
