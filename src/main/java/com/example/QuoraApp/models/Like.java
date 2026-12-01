package com.example.QuoraApp.models;

import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document(collection = "likes")
public class Like {

    @Id
    private String id;

    private String targetId;

    //add ENUM for targetType
    private String targetType;

    // deciding it is upvote or downvote
    private boolean isLike;

    @CreatedDate
    private LocalDateTime createdAt;

}
