package com.esd.academicerp.repo;

import com.esd.academicerp.entity.Domain;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DomainRepo extends JpaRepository<Domain, Integer> {

    List<Domain> findAllByOrderByBatchDescProgramAsc();

    /**
     * SELECT ... FOR UPDATE on every domain of a batch.
     * Holding these row locks serialises admissions of the same batch, so two
     * admissions running at the same moment can neither exceed a domain's
     * capacity nor receive the same roll number.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Domain d where d.batch = :batch order by d.domainId")
    List<Domain> lockAllByBatch(@Param("batch") Integer batch);
}
