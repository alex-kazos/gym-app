package gr.aueb.gym.util;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.domain.PersonalInfo;
import gr.aueb.gym.representation.MemberRepresentation;
import gr.aueb.gym.resource.dto.PaymentRequest;
import gr.aueb.gym.resource.dto.SubscriptionRequest;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Fixture {

    public static String API_ROOT = "http://localhost:8081";

    public static MemberRepresentation getMemberRepresentation() {
        MemberRepresentation dto = new MemberRepresentation();
        dto.id = 1000L;
        dto.firstName = "John";
        dto.lastName = "Doe";
        dto.email = "jdoe@example.com";
        return dto;
    }

    public static Member getMember() {
        Member member = new Member();
        member.setId(1000L);
        member.setPersonalInfo(new PersonalInfo("John", "Doe", "jdoe@example.com"));
        return member;
    }

    public static PaymentRequest getPaymentRequest(Long memberId, BigDecimal amount, String paymentMethod) {
        PaymentRequest request = new PaymentRequest();
        request.memberId = memberId;
        request.amount = amount;
        request.paymentMethod = paymentMethod;
        return request;
    }

    public static SubscriptionRequest getSubscriptionRequest(String startDate, String endDate, BigDecimal monthlyFee) {
        SubscriptionRequest request = new SubscriptionRequest();
        request.startDate = LocalDate.parse(startDate);
        request.endDate = LocalDate.parse(endDate);
        request.monthlyFee = monthlyFee;
        return request;
    }
}
