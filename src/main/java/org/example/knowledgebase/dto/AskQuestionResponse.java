package org.example.knowledgebase.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AskQuestionResponse {
    private String requestId;
    private String answer;
    private String status;
}
