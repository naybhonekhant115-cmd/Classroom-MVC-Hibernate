package com.classroom.model;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaxonomyModel {

    private String id;
    private String name;
    private String type; // CATEGORY or TAG
    private LocalDateTime createdAt;

}
