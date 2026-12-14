package com.classroom.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.classroom.entity.UserEntity;
import com.classroom.model.Role;
import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.RegisterModel;
import com.classroom.entity.EmailVerificationEntity;

public class UserMapper {

	
    public static UserEntity fromEmailVerification(EmailVerificationEntity verification) {
        if (verification == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setUserName(verification.getUserName());
        entity.setEmail(verification.getEmail());
        entity.setPassword(verification.getPassword());
        entity.setRole(Role.USER);
        return entity;
    }
    
    public static UserModel toUserModel(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        UserModel model = new UserModel();
        model.setId(entity.getId());
        model.setUserName(entity.getUserName());
        model.setEmail(entity.getEmail());
        model.setRole(entity.getRole());
        model.setProfilePhoto(entity.getProfilePhoto());
        model.setCoverPhoto(entity.getCoverPhoto());
        model.setBio(entity.getBio());
        model.setBanned(Boolean.TRUE.equals(entity.getBanned()));
        model.setBanReason(entity.getBanReason());
        model.setBanMessage(entity.getBanMessage());
        model.setCreditBalance(entity.getCreditBalance() != null ? entity.getCreditBalance() : 0L);
        model.setCreatedAt(entity.getCreatedAt());
        model.setUpdatedAt(entity.getUpdatedAt());
        return model;
    }

    public static List<UserModel> toUserModelList(List<UserEntity> entities) {
        List<UserModel> models = new ArrayList<>();
        if (entities != null) {
            for (UserEntity entity : entities) {
                models.add(toUserModel(entity));
            }
        }
        return models;
    }

    public static UserEntity toUserEntity(RegisterModel registerModel) {
        if (registerModel == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(UUID.randomUUID().toString());
        entity.setUserName(registerModel.getUserName());
        entity.setEmail(registerModel.getEmail());
        entity.setPassword(registerModel.getPassword());
        entity.setRole(Role.USER);
        return entity;
    }
}