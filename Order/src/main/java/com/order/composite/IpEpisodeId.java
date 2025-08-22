package com.order.composite;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Embeddable
public class IpEpisodeId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "ENCOUNTER_ID")
    private Long encounterId;

    @Column(name = "FACILITY_ID", length = 6)
    private String facilityId;

}
