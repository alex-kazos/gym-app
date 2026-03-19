package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SubscriptionResponse {
    public Long id;
    public Long memberId;
    public LocalDate startDate;
    public LocalDate endDate;
    public String status;
    public BigDecimal monthlyFee;
}
