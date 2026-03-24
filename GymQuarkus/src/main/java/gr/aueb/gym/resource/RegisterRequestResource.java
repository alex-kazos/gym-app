package gr.aueb.gym.resource;

import gr.aueb.gym.domain.DecisionType;
import gr.aueb.gym.domain.Member;
import gr.aueb.gym.domain.RegisterRequest;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.persistence.RegisterRequestRepository;
import gr.aueb.gym.representation.MemberMapper;
import gr.aueb.gym.representation.MemberRepresentation;
import gr.aueb.gym.representation.RegisterRequestMapper;
import gr.aueb.gym.representation.RegisterRequestRepresentation;
import gr.aueb.gym.resource.dto.RegisterRequestDecisionResponse;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Path("/register-requests")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RegisterRequestResource {

    @Inject
    RegisterRequestRepository registerRequestRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    MemberMapper memberMapper;

    @Inject
    RegisterRequestMapper registerRequestMapper;


    @GET
    @Path("/pending")
    @Consumes(MediaType.WILDCARD)
    public Response getPendingRequests() {
        List<RegisterRequestRepresentation> pendingRequests = registerRequestRepository
                .find("decision", DecisionType.PENDING)
                .stream()
                .map(registerRequestMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.ok(pendingRequests).build();
    }

    @GET
    @Path("/{id}")
    public Response getRegisterRequest(@PathParam("id") Long id) {
        RegisterRequest registerRequest = registerRequestRepository.findById(id);

        if (registerRequest == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(registerRequestMapper.toRepresentation(registerRequest)).build();
    }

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

