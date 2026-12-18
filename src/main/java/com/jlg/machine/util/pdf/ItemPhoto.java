package com.jlg.machine.util.pdf;

public class ItemPhoto {

	private String base64Photo; //byte[] base64 encoded
	
	public ItemPhoto() {
		
	}

	
	public ItemPhoto(String base64Photo) {
		super();
		this.base64Photo = base64Photo;
	}


	public String getBase64Photo() {
		return base64Photo;
	}

	public void setBase64Photo(String base64Photo) {
		this.base64Photo = base64Photo;
	}
	
	

}
