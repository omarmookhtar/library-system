package com.library.fines.repository;

import com.library.fines.entity.Fine;
import com.library.fines.entity.FineStatus;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FineRepository extends JpaRepository<Fine, Long> {

    List<Fine> findByMemberIdOrderByCreatedAtDesc(Long memberId);

    List<Fine> findByStatusOrderByCreatedAtDesc(FineStatus status);

    List<Fine> findAllByOrderByCreatedAtDesc();

    Optional<Fine> findByBorrowingId(Long borrowingId);

    // BR-3 in borrowing-service asks this before a new borrowing.
    @Query("select coalesce(sum(f.amount), 0) from Fine f where f.memberId = :memberId and f.status = 'UNPAID'")
    BigDecimal sumUnpaidByMember(@Param("memberId") Long memberId);

    // Counts and totals per status, used by the summary report.
    @Query("select f.status, count(f), coalesce(sum(f.amount), 0) from Fine f group by f.status")
    List<Object[]> totalsPerStatus();
}
