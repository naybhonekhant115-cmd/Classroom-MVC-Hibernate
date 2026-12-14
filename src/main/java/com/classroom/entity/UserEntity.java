package com.classroom.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.Table;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.classroom.model.Role;

import lombok.Getter;
import lombok.Setter;

@Entity
@BatchSize(size = 32)
@Table(name = "users")
@Getter
@Setter
public class UserEntity {

	@Id
	private String id;
	@Column(name = "username", nullable = false)
	private String userName;
	@Column(name = "email", nullable = false, unique = true)
	private String email;
	@Column(name = "password", nullable = false)
	private String password;
	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false, columnDefinition = "ENUM('ADMIN', 'USER')")
	private Role role;
	@Column(name = "profile_photo")
	private String profilePhoto;
	@Column(name = "cover_photo", length = 500)
	private String coverPhoto;
	@Column(name = "bio", length = 500)
	private String bio;
	@Column(name = "banned")
	private Boolean banned = false;
	@Column(name = "ban_reason", length = 160)
	private String banReason;
	@Column(name = "ban_message", length = 500)
	private String banMessage;
	@Column(name = "credit_balance")
	private Long creditBalance = 0L;
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

}