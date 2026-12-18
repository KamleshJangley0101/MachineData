package com.jlg.machine.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MoveITConfig {
	
	@Value("${moveit-config.serviceBaseUri}")
	private String serviceBaseUri;	
	@Value("${moveit-config.username}")
	private String username;
	@Value("${moveit-config.password}")
	private String password;
	@Value("${moveit-config.tokenUri}")
	private String tokenUri;
	@Value("${moveit-config.foldersUri}")
	private String foldersUri;
	@Value("${moveit-config.folder.pdi.id}")
	private String pdiFolderId;
	@Value("${moveit-config.filesUri}")
	private String filesUri;

	public String getServiceBaseUri() {
		return serviceBaseUri;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getTokenUri() {
		return tokenUri;
	}

	public String getFoldersUri() {
		return foldersUri;
	}

	public String getPdiFolderId() {
		return pdiFolderId;
	}

	public String getFilesUri() {
		return filesUri;
	}
}
