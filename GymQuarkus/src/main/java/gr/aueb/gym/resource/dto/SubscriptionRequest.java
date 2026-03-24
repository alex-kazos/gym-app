package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SubscriptionRequest {
    public Long memberId;
    public LocalDate startDate;
    public LocalDate endDate;
    public BigDecimal monthlyFee;
}
