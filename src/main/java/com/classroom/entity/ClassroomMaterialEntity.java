package com.classroom.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.CreationTimestamp;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "classroom_materials")
@Getter
@Setter
public class ClassroomMaterialEntity {
	
	@Id
	private String id;
	@Column(name = "title", nullable = false, length = 200)
	private String title;
	@Column(name = "description", length = 500)
	private String description;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "classroom_id", nullable = false)
	private ClassroomEntity classroom;
	@Column(name = "file_name", nullable = false, length = 255)
	private String fileName;
	@Column(name = "file_url", nullable = false, length = 500)
	private String fileUrl;
	@Column(name = "file_type", length = 100)
	private String fileType;
	@Column(name = "assigned_student_ids", length = 2000)
	private String assignedStudentIds;
	@CreationTimestamp
	@Column(name = "uploaded_at", nullable = false, updatable = false)
	private LocalDateTime uploadedAt;
}
