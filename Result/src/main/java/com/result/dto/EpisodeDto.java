package com.result.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@Getter
@NoArgsConstructor
public class EpisodeDto {
    private String episodeType;
    private String blEpisodeType;
    private String foundYn;
}
