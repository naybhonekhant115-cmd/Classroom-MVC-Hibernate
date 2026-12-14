package com.classroom.repository;

import java.util.List;
import com.classroom.entity.UserEntity;

public interface UserRepository {

    String saveUser(UserEntity entity);

    List<UserEntity> getAllUsers();

    List<UserEntity> getActiveAdmins();

    UserEntity getById(String id);

    UserEntity getByEmail(String email);

    String updateUser(UserEntity entity);

    void deleteUser(String id);

}