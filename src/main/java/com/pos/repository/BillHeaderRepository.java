package com.pos.repository;

import com.pos.entity.BillHeader;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface BillHeaderRepository extends JpaRepository<BillHeader, Long> {
    List<BillHeader> findByBillDateBetween(LocalDateTime start, LocalDateTime end);
    List<BillHeader> findByBilledByAndBillDateBetween(String billedBy, LocalDateTime start, LocalDateTime end);
}
