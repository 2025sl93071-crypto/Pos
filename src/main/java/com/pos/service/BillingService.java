package com.pos.service;

import com.pos.dto.BillItemDto;
import com.pos.entity.BillHeader;
import com.pos.entity.BillItem;
import com.pos.repository.BillHeaderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BillingService {

    private final BillHeaderRepository billRepo;

    public BillingService(BillHeaderRepository billRepo) {
        this.billRepo = billRepo;
    }

    public BillHeader saveBill(List<BillItemDto> items, BigDecimal amountReceived, String billedBy) {
        BillHeader bill = new BillHeader();
        bill.setBillDate(LocalDateTime.now());
        bill.setBilledBy(billedBy);

        BigDecimal total = BigDecimal.ZERO;
        for (BillItemDto dto : items) {
            BillItem item = new BillItem();
            item.setItemNo(dto.getItemNo());
            item.setDescription(dto.getDescription());
            item.setBatchNo(dto.getBatchNo());
            item.setRate(dto.getRate());
            item.setQuantity(dto.getQuantity());
            BigDecimal price = dto.getRate().multiply(BigDecimal.valueOf(dto.getQuantity()));
            item.setPrice(price);
            item.setBillHeader(bill);
            bill.getItems().add(item);
            total = total.add(price);
        }

        bill.setTotalAmount(total);
        bill.setAmountReceived(amountReceived);
        bill.setBalance(amountReceived.subtract(total));
        return billRepo.save(bill);
    }

    public BillHeader findById(Long id) {
        return billRepo.findById(id).orElseThrow();
    }

    public List<BillHeader> findByDateRange(LocalDateTime start, LocalDateTime end) {
        return billRepo.findByBillDateBetween(start, end);
    }

    public List<BillHeader> findByUserAndDateRange(String billedBy, LocalDateTime start, LocalDateTime end) {
        return billRepo.findByBilledByAndBillDateBetween(billedBy, start, end);
    }
}
