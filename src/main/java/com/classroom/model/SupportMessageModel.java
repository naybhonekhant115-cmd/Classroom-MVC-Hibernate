package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SupportMessageModel {

    private String id;
    private String threadUserId;
    private String threadUserName;
    private String threadUserEmail;
    private String senderId;
    private String senderName;
    private String senderProfilePhoto;
    private Boolean fromAdmin;
    private String content;
    private LocalDateTime createdAt;

}
