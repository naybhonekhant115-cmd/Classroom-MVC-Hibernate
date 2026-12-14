package com.classroom.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@BatchSize(size = 32)
@Table(name = "classrooms")
@Getter
@Setter
public class ClassroomEntity {

	@Id
	private String id;
	@Column(name = "name")
	private String className;
	@Column(name = "description", length = 500)
	private String description;
	@Column(name = "category", length = 60)
	private String category = "Programming";
	@Column(name = "level", length = 30)
	private String level = "BEGINNER";
	@Column(name = "visibility", length = 20)
	private String visibility = "PUBLIC";
	@Column(name = "pricing_type", length = 20)
	private String pricingType = "FREE";
	@Column(name = "tuition_fee")
	private Long tuitionFee = 0L;
	@Column(name = "currency", length = 10)
	private String currency = "MMK";
	@Column(name = "cover_photo", length = 500)
	private String coverPhoto;
	@Column(name = "requirement_enabled")
	private Boolean requirementEnabled = false;
	@Column(name = "requirement_description", length = 1000)
	private String requirementDescription;
	@Column(name = "enroll_limit_enabled")
	private Boolean enrollLimitEnabled = false;
	@Column(name = "max_students")
	private Integer maxStudents;
	@Column(name = "enroll_duration_enabled")
	private Boolean enrollDurationEnabled = false;
	@Column(name = "enroll_deadline")
	private LocalDateTime enrollDeadline;
	@Column(name = "class_code", unique = true, length = 20)
	private String classCode;
	@Column(name = "invite_hash", length = 128)
	private String inviteHash;
	@Column(name = "archived")
	private Boolean archived = false;
	@Column(name = "banned")
	private Boolean banned = false;
	@Column(name = "ban_reason", length = 160)
	private String banReason;
	@Column(name = "ban_message", length = 500)
	private String banMessage;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "owner_id", nullable = false)
	private UserEntity owner;
	@OneToMany(mappedBy = "classroom", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ClassroomMaterialEntity> materials = new ArrayList<>();
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
	
}
