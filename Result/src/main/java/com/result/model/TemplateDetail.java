package com.result.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.result.model.compositekeys.BlAmReferralId;
import com.result.model.compositekeys.TemplateDetailId;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "AM_TEMPLATE_DTL")
public class TemplateDetail {

    @EmbeddedId
    private TemplateDetailId id;

    @ManyToOne
    @JoinColumn(name = "TEMPLATE_CODE", referencedColumnName = "TEMPLATE_CODE", insertable = false, updatable = false)
    @ToString.Exclude
    private TemplateHeader templateHeader;

    @Column(name = "ADDED_BY_ID", length = 30)
    private String addedById;

    @Column(name = "MODIFIED_BY_ID", length = 30)
    private String modifiedById;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "ADDED_DATE")
    private LocalDateTime addedDate;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "MODIFIED_DATE")
    private LocalDateTime modifiedDate;

    @Column(name = "ADDED_AT_WS_NO", length = 30)
    private String addedAtWsNo;

    @Column(name = "ADDED_FACILITY_ID", length = 30)
    private String addedFacilityId;

    @Column(name = "MODIFIED_AT_WS_NO", length = 30)
    private String modifiedAtWsNo;

    @Column(name = "MODIFIED_FACILITY_ID", length = 30)
    private String modifiedFacilityId;

    @Column(name = "EFF_STATUS", length = 2)
    private String effStatus;
}
