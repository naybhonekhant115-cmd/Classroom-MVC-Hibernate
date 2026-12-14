package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaxonomyRequestModel {

    private String id;
    private String requesterId;
    private String requesterName;
    private String requesterEmail;
    private String name;
    private String type; // CATEGORY or TAG
    private String note;
    private String status; // PENDING, ACCEPTED, DECLINED
    private String adminNote;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
