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
@Getter
@Setter
@Table(name = "assignments")
public class AssignmentEntity {
	
	@Id
	private String id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "classroom_id", nullable = false)
	private ClassroomEntity classroom;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	private UserEntity createdBy;
	@Column(name = "title", nullable = false, length = 200)
	private String title;
	@Column(name = "description", nullable = false, columnDefinition = "TEXT")
	private String description;
	@Column(name = "due_date")
	private LocalDateTime dueDate;
	@Column(name = "max_score")
	private Integer maxScore;
	@Column(name = "archived")
	private Boolean archived = false;
	@Column(name = "allow_late_submission")
	private Boolean allowLateSubmission = true;
	@Column(name = "assigned_student_ids", length = 2000)
	private String assignedStudentIds; // null/empty = All students; comma-separated userIds = specific students only
	@BatchSize(size = 32)
	@OneToMany(mappedBy = "assignment", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<AssignmentMaterialEntity> materials = new ArrayList<>();
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;
}
