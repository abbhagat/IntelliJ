package com.app.redis.repository;

import com.app.redis.dto.DepartmentResponse;
import com.app.redis.model.Department;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {

  /**
   * KeySet (seek) pagination on the primary key: constant cost per batch regardless of how deep we are in the 10M rows, unlike OFFSET paging.
   * The page size is taken from {@code pageable}
   */
  @Query("""
        select new com.app.redis.dto.DepartmentResponse(d.deptId, d.deptName, d.deptLoc) from Department d where d.deptId > :lastId order by d.deptId
        """)
  List<DepartmentResponse> findBatchAfter(@Param("lastId") long lastId, Pageable pageable);

  /**
   * Row lock (SELECT ... FOR UPDATE) used by writers so that concurrent updates of one row are serialized and their cache publications happen in commit order.
   * Bounded wait: a lock timeout surfaces as a retryable 503 instead of piling up blocked request.
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
  @Query("select d from Department d where d.deptId = :id")
  Optional<Department> findByIdForUpdate(@Param("id") Long id);
}
