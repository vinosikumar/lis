package com.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServicePanelDetailsDto {
    private String facilityId;
    private String orderId;
    private String episodeType;
    private String visitNo;
    private Date specRegdDateTime;
    private OrderCatalogResponseDTO orderCatalogDetails;
    private String languageId;
    private String patientId;
}
