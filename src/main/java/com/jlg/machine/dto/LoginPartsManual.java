package com.jlg.machine.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class LoginPartsManual {
		@NotBlank(message = "Username is mandatory")
		private String username;
		@NotBlank(message = "Password is mandatory")
		private String password;
}
