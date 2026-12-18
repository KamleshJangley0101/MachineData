package com.jlg.machine.util.pdf;

public class InspectionItem {

	private String itemText;
	private String result;
	private String resultCode;
	private String inputValue;

	public InspectionItem() {
	}


	public InspectionItem(String itemText, String result, String resultCode, String inputValue) {
		super();
		this.itemText = itemText;
		this.result = result;
		this.resultCode = resultCode;
		this.inputValue = inputValue;
	}


	public String getItemText() {
		return itemText;
	}

	public void setItemText(String itemText) {
		this.itemText = itemText;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public String getResultCode() {
		return resultCode;
	}

	public void setResultCode(String resultCode) {
		this.resultCode = resultCode;
	}

	public String getInputValue() {
		return inputValue;
	}

	public void setInputValue(String inputValue) {
		this.inputValue = inputValue;
	}



}
