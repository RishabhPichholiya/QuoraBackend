package com.example.QuoraApp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class QuestionRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(min = 10, max = 1000, message = "Content size must be between 10 to 1000 characters")
    private String title;

    @NotBlank(message = "Title is required")
    @Size(min = 10, max = 1000, message = "Content size must be between 10 to 1000 characters")
    private String content;
}
