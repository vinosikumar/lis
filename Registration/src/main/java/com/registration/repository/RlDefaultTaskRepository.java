package com.registration.repository;

import com.registration.model.RlDefaultTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RlDefaultTaskRepository extends JpaRepository<RlDefaultTask, String> {
    @Query(value = "SELECT TASK_CODE, SLIDE_LEVEL_CODE " +
            "FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR, '!!') = 'BL' " +
            "AND TEST_CODE = :testCode " +
            "AND ANATOMY_SITE_CODE = :anatomySiteCode " +
            "AND NVL(STATUS, '!') <> 'S' " +
            "UNION " +
            "SELECT TASK_CODE, SLIDE_LEVEL_CODE " +
            "FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR, '!!') = 'BL' " +
            "AND TEST_CODE = :testCode " +
            "AND ANATOMY_SITE_CODE = '*ALL' " +
            "AND NVL(STATUS, '!') <> 'S' " +
            "UNION " +
            "SELECT TASK_CODE, SLIDE_LEVEL_CODE " +
            "FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR, '!!') = 'BL' " +
            "AND TEST_CODE = '*ALL' " +
            "AND ANATOMY_SITE_CODE = '*ALL' " +
            "AND NVL(STATUS, '!') <> 'S' ",
            nativeQuery = true)
    List<Object[]> findDefaultTasks(@Param("sectionCode") String sectionCode,
                                    @Param("testCode") String testCode,
                                    @Param("anatomySiteCode") String anatomySiteCode);

    @Query(value = "SELECT TASK_CODE, SLIDE_LEVEL_CODE FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR,'!!') = 'SA' " +
            "AND TEST_CODE = :testCode " +
            "AND ANATOMY_SITE_CODE = :anatomySiteCode " +
            "AND NVL(STATUS,'!') <> 'S' " +
            "UNION " +
            "SELECT TASK_CODE, SLIDE_LEVEL_CODE FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR,'!!') = 'SA' " +
            "AND TEST_CODE = :testCode " +
            "AND ANATOMY_SITE_CODE = '*ALL' " +
            "AND NVL(STATUS,'!') <> 'S' " +
            "UNION " +
            "SELECT TASK_CODE, SLIDE_LEVEL_CODE FROM RL_DEFAULT_TASKS " +
            "WHERE SECTION_CODE = :sectionCode " +
            "AND NVL(TASK_INDICATOR,'!!') = 'SA' " +
            "AND TEST_CODE = '*ALL' " +
            "AND ANATOMY_SITE_CODE = '*ALL' " +
            "AND NVL(STATUS,'!') <> 'S'", nativeQuery = true)
    List<Object[]> findDefaultSATasks(@Param("sectionCode") String sectionCode,
                                    @Param("testCode") String testCode,
                                    @Param("anatomySiteCode") String anatomySiteCode);
}
