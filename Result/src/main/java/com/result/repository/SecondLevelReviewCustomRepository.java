package com.result.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SecondLevelReviewCustomRepository {

    Page<Object[]> getListOfSpecimenResultsForSecondLevel(String facilityId, String sectionCode, String priority,
                                            String searchKeyword, String workGroupCode, String locationAccessType, String performSiteCode,
                                            Pageable pageable);
}
