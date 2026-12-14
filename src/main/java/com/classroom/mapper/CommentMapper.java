package com.classroom.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.CommentEntity;
import com.classroom.entity.UserEntity;
import com.classroom.model.CommentModel;
import com.classroom.model.CommentTargetType;

public class CommentMapper {

    public static CommentModel toCommentModel(CommentEntity entity) {
        if (entity == null) {
            return null;
        }
        CommentModel model = new CommentModel();
        model.setId(entity.getId());
        if (entity.getAuthor() != null) {
            model.setAuthorId(entity.getAuthor().getId());
            model.setAuthorName(entity.getAuthor().getUserName());
            model.setAuthorProfilePhoto(entity.getAuthor().getProfilePhoto());
        }
        model.setTargetType(entity.getTargetType());
        model.setTargetId(entity.getTargetId());
        model.setContent(entity.getContent());
        model.setCreatedAt(entity.getCreatedAt());
        return model;
    }

    public static List<CommentModel> toCommentModelList(List<CommentEntity> entities) {
        List<CommentModel> models = new ArrayList<>();
        if (entities != null) {
            for (CommentEntity entity : entities) {
                models.add(toCommentModel(entity));
            }
        }
        return models;
    }

    public static CommentEntity toCommentEntity(
            UserEntity author,
            CommentTargetType targetType,
            String targetId,
            String content) {

        CommentEntity entity = new CommentEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setAuthor(author);
        entity.setTargetType(targetType);
        entity.setTargetId(targetId);
        entity.setContent(content);
        return entity;
    }

}