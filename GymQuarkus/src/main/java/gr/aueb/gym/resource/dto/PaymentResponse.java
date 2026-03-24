package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PaymentResponse {
    public Long id;
    public Long memberId;
    public BigDecimal amount;
    public LocalDate paymentDate;
    public String status;
}
