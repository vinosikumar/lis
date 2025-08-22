package com.first_review.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ListOfResultCommentsDTO {

    private String code;
    private String description;
    private String mdroYn;
    private String notifyYn;
    private String promptCommentYn;
    private String reviewYn;
}