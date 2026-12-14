package com.classroom.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;

import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "posts")
@Getter
@Setter
public class PostEntity {

	@Id
	private String id;
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private UserEntity author;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "classroom_id")
	private ClassroomEntity classroom;
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "tagged_classroom_id")
	private ClassroomEntity taggedClassroom;
	@Column(name = "tagged_classroom_role", length = 30)
	private String taggedClassroomRole;
	@Column(name = "custom_tag", length = 500)
	private String customTag;
	@Column(name = "title", length = 200, nullable = false)
	private String title;
	@Column(name = "content", nullable = false, columnDefinition = "TEXT")
	private String content;
	@BatchSize(size = 32)
	@OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostMaterialEntity> materials = new ArrayList<>();
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private PostStatus status = PostStatus.PUBLISHED;
	@Enumerated(EnumType.STRING)
	@Column(name = "visibility", nullable = false, length = 20)
	private PostVisibility visibility = PostVisibility.CLASS_ONLY;
	@Column(name = "scheduled_at")
	private LocalDateTime scheduledAt;
	@CreationTimestamp
	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt;
	@UpdateTimestamp
	@Column(name = "updated_at", nullable = false)
	private LocalDateTime updatedAt;

}
