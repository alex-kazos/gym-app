package gr.aueb.gym.resource.dto;

import gr.aueb.gym.domain.DecisionType;

import java.time.LocalDateTime;

public class RegisterRequestDecisionResponse {
    public Long id;
    public Long memberId;
    public DecisionType decision;
    public LocalDateTime dateTime;
}

