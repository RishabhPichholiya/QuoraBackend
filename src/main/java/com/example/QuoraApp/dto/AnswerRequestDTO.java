package com.example.QuoraApp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AnswerRequestDTO {

    @NotBlank(message = "Content is required")
    @Size(min = 10, max = 10000, message = "The answer content should be between 10 to 10000 characters.")
    private String content;

    @NotBlank(message = "Question ID is required")
    private String questionId;
}
