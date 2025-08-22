package com.registration.repository;

import com.registration.dto.TaskDTO;
import com.registration.model.RlDefaultTasks;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RlDefaultTasksRepository extends JpaRepository<RlDefaultTasks, Long> {

    @Query("SELECT new com.registration.dto.TaskDTO(t.taskCode, t.slideLevelCode) " +
            "FROM RlDefaultTasks t " +
            "WHERE t.sectionCode = :ndSectCode " +
            "AND COALESCE(t.taskIndicator, '!!') = 'SP' " +
            "AND t.testCode = :lTestCode " +
            "AND t.anatomySiteCode = '*ALL' " +
            "AND COALESCE(t.status, '!') <> 'S'")
    List<TaskDTO> findTasksForTestCode(@Param("ndSectCode") String ndSectCode,
                                       @Param("lTestCode") String lTestCode);

    @Query("SELECT new com.registration.dto.TaskDTO(t.taskCode, t.slideLevelCode) " +
            "FROM RlDefaultTasks t " +
            "WHERE t.sectionCode = :ndSectCode " +
            "AND COALESCE(t.taskIndicator, '!!') = 'SP' " +
            "AND t.testCode = '*ALL' " +
            "AND t.anatomySiteCode = '*ALL' " +
            "AND COALESCE(t.status, '!') <> 'S'")
    List<TaskDTO> findTasksForAllTestCodes(@Param("ndSectCode") String ndSectCode);

}
