package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompressNoteDto {
    private String compressNoteContentYn;
    private byte[] compressNoteContent;
}