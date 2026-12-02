package com.library.borrowing.repository;

import com.library.borrowing.entity.Borrowing;
import com.library.borrowing.entity.BorrowingStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BorrowingRepository extends JpaRepository<Borrowing, Long> {

    List<Borrowing> findByMemberIdOrderByBorrowDateDesc(Long memberId);

    List<Borrowing> findAllByOrderByBorrowDateDesc();

    List<Borrowing> findByStatusOrderByDueDateAsc(BorrowingStatus status);

    long countByMemberIdAndStatusIn(Long memberId, Collection<BorrowingStatus> statuses);

    boolean existsByMemberIdAndBookIdAndStatusIn(Long memberId, Long bookId, Collection<BorrowingStatus> statuses);

    List<Borrowing> findByStatusInAndDueDateBeforeOrderByDueDateAsc(Collection<BorrowingStatus> statuses,
                                                                   LocalDate date);

    // Popular books report: how many times each book was borrowed.
    @Query("""
            select b.bookId, count(b)
            from Borrowing b
            group by b.bookId
            order by count(b) desc
            """)
    List<Object[]> countBorrowingsPerBook();
}
