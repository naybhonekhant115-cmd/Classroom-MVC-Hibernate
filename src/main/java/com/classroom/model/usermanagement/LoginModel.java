package com.classroom.model.usermanagement;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginModel {

	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	private String email;
	@NotBlank(message = "Password is required")
	private String password;

}
