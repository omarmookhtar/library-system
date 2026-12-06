package com.library.fines.service;

import com.library.fines.client.BorrowingClient;
import com.library.fines.dto.FineSummaryResponse;
import com.library.fines.dto.OverdueBorrowingResponse;
import com.library.fines.dto.PopularBookResponse;
import com.library.fines.repository.FineRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final FineRepository repo;
    private final BorrowingClient borrowingClient;

    public ReportService(FineRepository repo, BorrowingClient borrowingClient) {
        this.repo = repo;
        this.borrowingClient = borrowingClient;
    }

    /** Late borrowings, read from borrowing-service (fines-service does not own that data). */
    public List<OverdueBorrowingResponse> overdue() {
        return borrowingClient.overdue();
    }

    public List<PopularBookResponse> popularBooks(int limit) {
        return borrowingClient.popularBooks(limit);
    }

    /** Aggregated with JPQL on the fines table, plus one Feign call for the overdue count. */
    public FineSummaryResponse summary() {
        long unpaidCount = 0;
        long paidCount = 0;
        BigDecimal unpaidAmount = BigDecimal.ZERO;
        BigDecimal paidAmount = BigDecimal.ZERO;

        for (Object[] row : repo.totalsPerStatus()) {
            String status = String.valueOf(row[0]);
            long count = (Long) row[1];
            BigDecimal amount = (BigDecimal) row[2];
            if ("UNPAID".equals(status)) {
                unpaidCount = count;
                unpaidAmount = amount;
            } else {
                paidCount = count;
                paidAmount = amount;
            }
        }
        long overdue = borrowingClient.overdue().size();
        return new FineSummaryResponse(unpaidCount + paidCount, unpaidCount, paidCount,
                unpaidAmount, paidAmount, overdue);
    }
}
