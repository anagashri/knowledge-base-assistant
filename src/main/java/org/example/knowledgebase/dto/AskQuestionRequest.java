package org.example.knowledgebase.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AskQuestionRequest {
    @NotBlank(message =  "Question cannot be empty")
    private String question;
}
