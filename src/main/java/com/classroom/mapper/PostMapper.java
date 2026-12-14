package com.classroom.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.ClassroomEntity;
import com.classroom.entity.PostEntity;
import com.classroom.entity.PostMaterialEntity;
import com.classroom.entity.PostReportEntity;
import com.classroom.entity.UserEntity;
import com.classroom.model.PostMaterialModel;
import com.classroom.model.PostModel;
import com.classroom.model.PostReportModel;
import com.classroom.model.PostStatus;
import com.classroom.model.PostVisibility;

public class PostMapper {

    public static PostMaterialModel toPostMaterialModel(PostMaterialEntity entity) {
        if (entity == null) {
            return null;
        }
        PostMaterialModel model = new PostMaterialModel();
        model.setId(entity.getId());
        model.setFileName(entity.getFileName());
        model.setFileUrl(entity.getFileUrl());
        model.setFileType(entity.getFileType());
        model.setUploadedAt(entity.getUploadedAt());
        return model;
    }

    public static PostMaterialEntity toPostMaterialEntity(
            PostEntity post,
            String fileName,
            String fileUrl,
            String fileType) {

        PostMaterialEntity mat = new PostMaterialEntity();
        mat.setId(UUID.randomUUID().toString());
        mat.setPost(post);
        mat.setFileName(fileName);
        mat.setFileUrl(fileUrl);
        mat.setFileType(fileType);
        return mat;
    }

    public static PostModel toPostModel(PostEntity entity) {
        if (entity == null) {
            return null;
        }
        PostModel model = new PostModel();
        model.setId(entity.getId());
        if (entity.getAuthor() != null) {
            model.setAuthorId(entity.getAuthor().getId());
            model.setAuthorName(entity.getAuthor().getUserName());
            model.setAuthorProfilePhoto(entity.getAuthor().getProfilePhoto());
        }
        if (entity.getClassroom() != null) {
            model.setClassroomId(entity.getClassroom().getId());
            model.setClassroomName(entity.getClassroom().getClassName());
        }
        if (entity.getTaggedClassroom() != null) {
            model.setTaggedClassroomId(entity.getTaggedClassroom().getId());
            model.setTaggedClassroomName(entity.getTaggedClassroom().getClassName());
        }
        model.setTaggedClassroomRole(entity.getTaggedClassroomRole());
        model.setCustomTag(entity.getCustomTag());
        model.setTitle(entity.getTitle());
        model.setContent(entity.getContent());
        model.setStatus(entity.getStatus());
        model.setVisibility(entity.getVisibility());
        model.setScheduledAt(entity.getScheduledAt());
        model.setCreatedAt(entity.getScheduledAt() != null ? entity.getScheduledAt() : entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getMaterials() != null) {
            for (PostMaterialEntity mat : entity.getMaterials()) {
                model.getMaterials().add(toPostMaterialModel(mat));
            }
        }
        return model;
    }

    public static List<PostModel> toPostModelList(List<PostEntity> entities) {
        List<PostModel> models = new ArrayList<>();
        if (entities != null) {
            for (PostEntity entity : entities) {
                models.add(toPostModel(entity));
            }
        }
        return models;
    }

    public static PostEntity toClassroomPostEntity(String title, String content, UserEntity author, ClassroomEntity classroom) {
        PostEntity entity = new PostEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setAuthor(author);
        entity.setClassroom(classroom);
        entity.setTitle(title);
        entity.setContent(content);
        entity.setStatus(PostStatus.PUBLISHED);
        entity.setVisibility(PostVisibility.CLASS_ONLY);
        return entity;
    }

    public static PostEntity toCommunityPostEntity(
            String title,
            String content,
            UserEntity author,
            PostVisibility visibility,
            PostStatus status,
            ClassroomEntity taggedClassroom,
            String taggedClassroomRole,
            String customTag) {
        PostEntity entity = new PostEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setAuthor(author);
        entity.setClassroom(null);
        entity.setTaggedClassroom(taggedClassroom);
        entity.setTaggedClassroomRole(taggedClassroomRole);
        entity.setCustomTag(customTag != null && !customTag.trim().isEmpty() ? customTag.trim() : null);
        entity.setTitle(title);
        entity.setContent(content);
        entity.setStatus(status != null ? status : PostStatus.PUBLISHED);
        entity.setVisibility(visibility != null ? visibility : PostVisibility.PUBLIC);
        return entity;
    }

    public static PostReportModel toPostReportModel(PostReportEntity entity) {
        if (entity == null) {
            return null;
        }
        PostReportModel model = new PostReportModel();
        model.setId(entity.getId());
        if (entity.getPost() != null) {
            model.setPostId(entity.getPost().getId());
            model.setPostTitle(entity.getPost().getTitle());
        }
        if (entity.getReporter() != null) {
            model.setReporterId(entity.getReporter().getId());
            model.setReporterName(entity.getReporter().getUserName());
            model.setReporterEmail(entity.getReporter().getEmail());
        }
        model.setReason(entity.getReason());
        model.setDetails(entity.getDetails());
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<PostReportModel> toPostReportModelList(List<PostReportEntity> entities) {
        List<PostReportModel> list = new ArrayList<>();
        if (entities != null) {
            for (PostReportEntity e : entities) {
                list.add(toPostReportModel(e));
            }
        }
        return list;
    }

}