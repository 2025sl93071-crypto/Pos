package com.pos.dto;

import java.math.BigDecimal;
import java.util.List;

public class BillRequest {
    private List<BillItemDto> items;
    private BigDecimal amountReceived;

    public List<BillItemDto> getItems() { return items; }
    public void setItems(List<BillItemDto> items) { this.items = items; }

    public BigDecimal getAmountReceived() { return amountReceived; }
    public void setAmountReceived(BigDecimal amountReceived) { this.amountReceived = amountReceived; }
}
