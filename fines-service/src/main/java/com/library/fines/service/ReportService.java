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

    private final FineService fineService;


    public ReportService(FineRepository repo, BorrowingClient borrowingClient, FineService fineService) {

        this.repo = repo;

        this.borrowingClient = borrowingClient;

        this.fineService = fineService;

    }


  

    public List<OverdueBorrowingResponse> overdue() {

        List<OverdueBorrowingResponse> rows = borrowingClient.overdue();

        for (OverdueBorrowingResponse row : rows) {

            if (row.daysLate() > 0) {

                fineService.syncOpen(row.id(), row.memberId(), (int) row.daysLate());

            }

        }

        return rows;

    }


    public List<PopularBookResponse> popularBooks(int limit) {

        return borrowingClient.popularBooks(limit);

    }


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

        long overdue = overdue().size();

        return new FineSummaryResponse(unpaidCount + paidCount, unpaidCount, paidCount,

                unpaidAmount, paidAmount, overdue);

    }

}
