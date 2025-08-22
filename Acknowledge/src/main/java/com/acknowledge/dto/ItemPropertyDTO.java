package com.acknowledge.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemPropertyDTO {
    private boolean enabled;
    private boolean navigable;
    private boolean updateable;
    private boolean insertAllowed;
}
