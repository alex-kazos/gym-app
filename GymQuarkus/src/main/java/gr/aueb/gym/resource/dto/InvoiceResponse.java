package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class InvoiceResponse {
    public LocalDate month;
    public BigDecimal baseFee;
    public BigDecimal groupFees;
    public BigDecimal noShowFees;
    public BigDecimal totalAmount;
    public String status; // "PAID", "PENDING", etc.
}
