package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DirectMessageModel {

    private String id;
    private String senderId;
    private String senderName;
    private String senderProfilePhoto;
    private String receiverId;
    private String receiverName;
    private String receiverProfilePhoto;
    private String content;
    private String fileName;
    private String fileUrl;
    private String fileType;
    private LocalDateTime createdAt;

}
