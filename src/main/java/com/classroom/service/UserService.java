package com.classroom.service;

import java.util.List;

import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.ChangePasswordModel;
import com.classroom.model.usermanagement.ChangeProfileModel;
import com.classroom.model.usermanagement.LoginModel;
import com.classroom.model.usermanagement.RegisterModel;

public interface UserService {

    String registerUser(RegisterModel registerModel);

    UserModel loginUser(LoginModel loginModel);

    List<UserModel> getAllUsers();

    UserModel getById(String id);

    UserModel getByEmail(String email);

    boolean isEmailTaken(String email);

    String updateProfile(String userId, ChangeProfileModel profileModel);

    void changePassword(ChangePasswordModel passwordModel);

    void deleteUser(String id);
    
    boolean verifyCurrentPassword(String userId, String oldPassword);

}