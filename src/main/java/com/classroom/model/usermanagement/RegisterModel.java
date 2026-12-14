package com.classroom.model.usermanagement;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import org.hibernate.validator.constraints.Length;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterModel {

	@NotBlank(message = "Name is required")
	@Length(min = 4, max = 25, message = "Name must be at least 4 to 25 characters long")
	private String userName;
	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	private String email;
	@NotBlank(message = "Password is required")
	@Length(min = 8, max = 25, message = "Password must be at least 8 to 25 characters long")
	private String password;
	@NotBlank(message = "Please re-enter your password")
	private String confirmPassword;

}
