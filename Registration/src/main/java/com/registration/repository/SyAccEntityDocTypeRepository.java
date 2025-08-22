package com.registration.repository;


import com.registration.model.SyAccEntityDocType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface SyAccEntityDocTypeRepository extends JpaRepository<SyAccEntityDocType, String> {

    /**
     * Finds a document type by its code with pessimistic locking
     * Equivalent to "SELECT * FROM SY_ACC_ENTITY_DOC_TYPE WHERE DOC_TYPE_CODE = ? FOR UPDATE OF NEXT_DOC_NO"
     *
     * @param docTypeCode the document type code
     * @return the SyAccEntityDocType entity
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM SyAccEntityDocType s WHERE s.docTypeCode = :docTypeCode")
    SyAccEntityDocType findByDocTypeCodeWithLock(@Param("docTypeCode") String docTypeCode);

    /**
     * Updates the next document number for a specific document type
     *
     * @param docTypeCode the document type code
     * @param nextDocNo the next document number to set
     * @return the number of rows affected by the update
     */
    @Modifying
    @Transactional
    @Query("UPDATE SyAccEntityDocType s SET s.nextDocNo = :nextDocNo WHERE s.docTypeCode = :docTypeCode")
    int updateNextDocNo(@Param("docTypeCode") String docTypeCode, @Param("nextDocNo") Long nextDocNo);
}
