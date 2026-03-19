package gr.aueb.gym.resource;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.domain.Payment;
import gr.aueb.gym.domain.PaymentStatus;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.persistence.PaymentRepository;
import gr.aueb.gym.resource.dto.PaymentRequest;
import gr.aueb.gym.resource.dto.PaymentResponse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;

@Path("payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class PaymentResource {

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    MemberRepository memberRepository;

    @POST
    @Transactional
    public Response create(PaymentRequest request) {
        Member member = memberRepository.findById(request.memberId);
        if (member == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setTotalAmount(request.amount);
        payment.setMonth(LocalDate.now().withDayOfMonth(1));
        payment.setPaymentStatus(PaymentStatus.PAID);

        paymentRepository.persist(payment);

        PaymentResponse response = new PaymentResponse();
        response.id = payment.getId();
        response.memberId = member.getId();
        response.amount = payment.getTotalAmount();
        response.paymentDate = payment.getMonth();
        response.status = payment.getPaymentStatus().name();

        return Response.status(Response.Status.CREATED).entity(response).build();
    }
}
