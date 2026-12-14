package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PostReportModel {

    private String id;
    private String postId;
    private String postTitle;
    private String reporterId;
    private String reporterName;
    private String reporterEmail;
    private String reason;
    private String details;
    private LocalDateTime createdAt;

}
