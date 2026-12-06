package com.library.fines.service;

import com.library.fines.aspects.LogExecutionTime;
import com.library.fines.common.ApiException;
import com.library.fines.common.UserContext;
import com.library.fines.dto.CalculateFineRequest;
import com.library.fines.dto.FineResponse;
import com.library.fines.entity.Fine;
import com.library.fines.entity.FineStatus;
import com.library.fines.repository.FineRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FineService {

    /** BR-6: 5 EGP for every late day. */
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5.00");

    private final FineRepository repo;

    public FineService(FineRepository repo) {
        this.repo = repo;
    }

    @Transactional
    @LogExecutionTime
    public FineResponse calculate(CalculateFineRequest request) {
        return repo.findByBorrowingId(request.borrowingId())
                .map(FineResponse::from)
                .orElseGet(() -> {
                    Fine fine = Fine.builder()
                            .borrowingId(request.borrowingId())
                            .memberId(request.memberId())
                            .daysLate(request.daysLate())
                            .amount(FINE_PER_DAY.multiply(BigDecimal.valueOf(request.daysLate())))   // BR-6
                            .status(FineStatus.UNPAID)
                            .build();
                    return FineResponse.from(repo.save(fine));
                });
    }

    public BigDecimal unpaidTotal(Long memberId) {
        return repo.sumUnpaidByMember(memberId);
    }

    public List<FineResponse> myFines() {
        Long memberId = UserContext.userId();
        if (memberId == null) {
            throw ApiException.badRequest("Missing X-User-Id header (call through the gateway)");
        }
        return repo.findByMemberIdOrderByCreatedAtDesc(memberId).stream().map(FineResponse::from).toList();
    }

    public List<FineResponse> list(String status) {
        List<Fine> fines = (status == null || status.isBlank())
                ? repo.findAllByOrderByCreatedAtDesc()
                : repo.findByStatusOrderByCreatedAtDesc(parseStatus(status));
        return fines.stream().map(FineResponse::from).toList();
    }

    /** BR-7: a fine can be paid only once. */
    @Transactional
    public FineResponse pay(Long id) {
        Fine fine = find(id);
        if (fine.getStatus() == FineStatus.PAID) {
            throw ApiException.conflict("This fine is already paid");
        }
        fine.setStatus(FineStatus.PAID);
        fine.setPaidAt(LocalDateTime.now());
        return FineResponse.from(repo.save(fine));
    }

    private FineStatus parseStatus(String status) {
        try {
            return FineStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Unknown status " + status + " (use UNPAID or PAID)");
        }
    }

    private Fine find(Long id) {
        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Fine " + id + " not found"));
    }
}
