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
@Table(name = "assignment_materials")
@Getter
@Setter
public class AssignmentMaterialEntity {
	
	@Id
	private String id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "assignment_id", nullable = false)
	private AssignmentEntity assignment;
	@Column(name = "file_name", nullable = false, length = 255)
	private String fileName;
	@Column(name = "file_url", nullable = false, length = 500)
	private String fileUrl;
	@Column(name = "file_type", length = 100)
	private String fileType;
	@CreationTimestamp
	@Column(name = "uploaded_at", nullable = false, updatable = false)
	private LocalDateTime uploadedAt;
}
