package com.classroom.model.usermanagement;

import javax.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordModel {
	
	private String id;
	@NotBlank(message = "Please enter old password")
	private String oldPassword;
	@NotBlank(message = "Please enter new password")
	private String newPassword;
	@NotBlank(message = "Please enter new password again to confirm")
	private String confirmPassword;

}
