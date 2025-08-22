package com.acknowledge.repository;

import com.acknowledge.model.SyOnlinePrintId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SyOnlinePrintIdRepository extends JpaRepository<SyOnlinePrintId, String> {

    List<SyOnlinePrintId> findByPrinterType(String printerType);

    @Query(value = "SELECT NVL(printer_type, '1') " + "FROM SY_ONLINE_PRINT_ID " + "WHERE module_id = :moduleId "
            + "AND online_print_name = :onlinePrintName", nativeQuery = true)
    Optional<String> findPrinterTypeByModuleAndName(@Param("moduleId") String moduleId,
                                                    @Param("onlinePrintName") String onlinePrintName);
}
