package com.classroom.service;

import java.util.List;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.classroom.entity.UserEntity;
import com.classroom.mapper.UserMapper;
import com.classroom.model.UserModel;
import com.classroom.model.usermanagement.ChangePasswordModel;
import com.classroom.model.usermanagement.ChangeProfileModel;
import com.classroom.model.usermanagement.LoginModel;
import com.classroom.model.usermanagement.RegisterModel;
import com.classroom.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepo;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    @Override
    public String registerUser(RegisterModel registerModel) {
        if (userRepo.getByEmail(registerModel.getEmail()) != null) {
            throw new RuntimeException("Email is already registered!");
        }

        UserEntity entity = UserMapper.toUserEntity(registerModel);
        entity.setPassword(passwordEncoder.encode(registerModel.getPassword()));
        return userRepo.saveUser(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public UserModel loginUser(LoginModel loginModel) {
        UserEntity entity = userRepo.getByEmail(loginModel.getEmail());
        if (entity == null || !passwordEncoder.matches(loginModel.getPassword(), entity.getPassword())) {
            throw new RuntimeException("Invalid email or password!");
        }
        if (Boolean.TRUE.equals(entity.getBanned())) {
            String reason = (entity.getBanReason() != null && !entity.getBanReason().isEmpty())
                    ? entity.getBanReason()
                    : "Policy Violation";
            String msg = (entity.getBanMessage() != null && !entity.getBanMessage().isEmpty())
                    ? " — " + entity.getBanMessage()
                    : "";
            throw new RuntimeException("Your account has been suspended (" + reason + ")" + msg);
        }
        return UserMapper.toUserModel(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserModel> getAllUsers() {
        return UserMapper.toUserModelList(userRepo.getAllUsers());
    }

    @Transactional(readOnly = true)
    @Override
    public UserModel getById(String id) {
        return UserMapper.toUserModel(userRepo.getById(id));
    }

    @Transactional(readOnly = true)
    @Override
    public UserModel getByEmail(String email) {
        return UserMapper.toUserModel(userRepo.getByEmail(email));
    }

    @Transactional(readOnly = true)
    @Override
    public boolean isEmailTaken(String email) {
        return userRepo.getByEmail(email) != null;
    }

    @Transactional
    @Override
    public String updateProfile(String userId, ChangeProfileModel profileModel) {
        UserEntity entity = userRepo.getById(userId);
        String cleanEmail = (profileModel.getEmail() != null && !profileModel.getEmail().trim().isEmpty())
                ? profileModel.getEmail().trim()
                : entity.getEmail();
        UserEntity existingByEmail = userRepo.getByEmail(cleanEmail);
        if (existingByEmail != null && !existingByEmail.getId().equals(userId)) {
            throw new RuntimeException("Email is already in use by another account!");
        }
        entity.setUserName(profileModel.getUserName() != null ? profileModel.getUserName().trim() : entity.getUserName());
        entity.setEmail(cleanEmail);
        entity.setBio(profileModel.getBio() != null ? profileModel.getBio().trim() : null);
        if (profileModel.getProfilePhoto() != null && !profileModel.getProfilePhoto().isEmpty()) {
            entity.setProfilePhoto(profileModel.getProfilePhoto());
        }
        if (Boolean.TRUE.equals(profileModel.getRemoveCoverPhoto())) {
            entity.setCoverPhoto(null);
        } else if (profileModel.getCoverPhoto() != null && !profileModel.getCoverPhoto().isEmpty()) {
            entity.setCoverPhoto(profileModel.getCoverPhoto());
        }
        return userRepo.updateUser(entity);
    }

    @Transactional
    @Override
    public void changePassword(ChangePasswordModel passwordModel) {
        UserEntity entity = userRepo.getById(passwordModel.getId());
        if (!passwordEncoder.matches(passwordModel.getOldPassword(), entity.getPassword())) {
            throw new RuntimeException("Current password is incorrect!");
        }
        entity.setPassword(passwordEncoder.encode(passwordModel.getNewPassword()));
        userRepo.updateUser(entity);
    }

    @Transactional
    @Override
    public void deleteUser(String id) {
        userRepo.deleteUser(id);
    }

    @Transactional(readOnly = true)
    @Override
    public boolean verifyCurrentPassword(String userId, String oldPassword) {
        UserEntity entity = userRepo.getById(userId);
        return passwordEncoder.matches(oldPassword, entity.getPassword());
    }

}