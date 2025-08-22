    package com.registration.dto;

    import lombok.AllArgsConstructor;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.time.LocalDateTime;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public class IntervalTestSpecimenDTO {
        private Long specimenNo;
        private Long intervalTestSpecimenNo;
        private String groupTestCode;
        private String testCode;
        private LocalDateTime specimenCollectDateTime;
        private Integer seqNo;
    }
