package gr.aueb.gym.resource;

import gr.aueb.gym.domain.DecisionType;
import gr.aueb.gym.domain.RegisterRequest;
import gr.aueb.gym.persistence.RegisterRequestRepository;
import gr.aueb.gym.resource.dto.RegisterRequestDecisionResponse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("register-requests")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class RegisterRequestResource {

    @Inject
    RegisterRequestRepository registerRequestRepository;

    @POST
    @Path("/{id:[0-9]+}/accept")
    @Transactional
    public Response accept(@PathParam("id") Long id) {
        RegisterRequest rr = registerRequestRepository.findById(id);
        if (rr == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        rr.setDecision(DecisionType.ACCEPTED);

        RegisterRequestDecisionResponse response = new RegisterRequestDecisionResponse();
        response.id = rr.getId();
        response.memberId = rr.getMember().getId();
        response.decision = rr.getDecision();
        response.dateTime = rr.getDateTime();
        return Response.ok(response).build();
    }

    @POST
    @Path("/{id:[0-9]+}/decline")
    @Transactional
    public Response decline(@PathParam("id") Long id) {
        RegisterRequest rr = registerRequestRepository.findById(id);
        if (rr == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        rr.setDecision(DecisionType.REJECTED);

        gr.aueb.gym.domain.Member member = rr.getMember();
        if (member != null) {
            member.getSubscriptions().forEach(s -> {
                if (s.getStatus() == gr.aueb.gym.domain.SubscriptionStatus.ACTIVE) {
                    s.setStatus(gr.aueb.gym.domain.SubscriptionStatus.CANCELLED);
                }
            });

            java.time.LocalDate today = gr.aueb.gym.util.SystemDate.now();
            member.getBookings().forEach(b -> {
                if (b.getGroupSession() != null && !b.getGroupSession().getDate().isBefore(today)) {
                    if (b.getBookingStatus() == gr.aueb.gym.domain.BookingStatus.CONFIRMED) {
                        b.setBookingStatus(gr.aueb.gym.domain.BookingStatus.CANCELLED);
                        b.getGroupSession().removeBooking(b);
                    }
                }
            });
        }

        RegisterRequestDecisionResponse response = new RegisterRequestDecisionResponse();
        response.id = rr.getId();
        response.memberId = rr.getMember().getId();
        response.decision = rr.getDecision();
        response.dateTime = rr.getDateTime();
        return Response.ok(response).build();
    }
}

