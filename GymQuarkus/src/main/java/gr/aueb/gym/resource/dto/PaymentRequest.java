package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;

public class PaymentRequest {
    public Long memberId;
    public BigDecimal amount;
    public String paymentMethod;
}
