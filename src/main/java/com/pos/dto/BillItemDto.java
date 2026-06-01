package com.pos.dto;

import java.math.BigDecimal;

public class BillItemDto {
    private String itemNo;
    private String description;
    private String batchNo;
    private BigDecimal rate;
    private int quantity;

    public String getItemNo() { return itemNo; }
    public void setItemNo(String itemNo) { this.itemNo = itemNo; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBatchNo() { return batchNo; }
    public void setBatchNo(String batchNo) { this.batchNo = batchNo; }

    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
