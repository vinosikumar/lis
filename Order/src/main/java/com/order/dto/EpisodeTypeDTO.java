package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EpisodeTypeDTO {

    private String episodeType;
    private Map<String, ItemPropertyDTO> itemProperties;
}
