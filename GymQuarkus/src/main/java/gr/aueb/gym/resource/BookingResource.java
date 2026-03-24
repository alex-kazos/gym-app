package gr.aueb.gym.resource;

import gr.aueb.gym.domain.Booking;
import gr.aueb.gym.domain.BookingStatus;
import gr.aueb.gym.domain.Member;
import gr.aueb.gym.persistence.BookingRepository;
import gr.aueb.gym.persistence.GroupSessionRepository;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.representation.BookingMapper;
import gr.aueb.gym.representation.BookingRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

/**
 * REST resource for managing session Bookings.
 * Supports manual booking for Pay-Per-Attendance members and booking cancellations.
 */
@Path("bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class BookingResource {

    @Inject
    BookingRepository bookingRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    GroupSessionRepository groupSessionRepository;

    @Inject
    BookingMapper bookingMapper;

    /**
     * Lists all bookings in the system.
     * @return List of booking representations.
     */
    @GET
    public List<BookingRepresentation> listAll() {
        return bookingMapper.toRepresentationList(bookingRepository.listAll());
    }

    /**
     * Retrieves a specific booking.
     * @param id The booking ID.
     * @return 200 OK with representation, or 404 NOT FOUND.
     */
    @GET
    @Path("/{id:[0-9]+}")
    public Response get(@PathParam("id") Long id) {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(bookingMapper.toRepresentation(booking)).build();
    }

    /**
     * Creates a manual booking for a member.
     * Performs detailed validation to provide informative error messages.
     * @param representation Data for the booking (memberId and groupSessionId).
     * @return 201 CREATED on success, or 400 BAD REQUEST with specific error details.
     */
    @POST
    @Transactional
    public Response create(BookingRepresentation representation) {
        Member member = memberRepository.findById(representation.memberId);
        if (member == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Member not found").build();
        }

        if (member.getRegisterRequest() == null || member.getRegisterRequest().getDecision() != gr.aueb.gym.domain.DecisionType.ACCEPTED) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Member registration is not approved").build();
        }

        gr.aueb.gym.domain.GroupSession session = groupSessionRepository.findById(representation.groupSessionId);
        if (session == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Group session not found").build();
        }

        if (session.isFull()) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Session has reached maximum capacity").build();
        }

        if (session.getBookings().stream().anyMatch(b -> b.getMember().equals(member))) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Member already has a booking for this session").build();
        }

        if (!member.hasActiveBaseSubscription(session.getDate())) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Member does not have an active base subscription for this date").build();
        }

        boolean hasClassSub = member.getSubscriptions().stream()
                .filter(s -> s.isActive(session.getDate()))
                .flatMap(s -> s.getGroupSubscriptions().stream())
                .anyMatch(groupClassSubscription -> {
                    if (groupClassSubscription instanceof gr.aueb.gym.domain.PayPerAttendanceSubscription) {
                        return groupClassSubscription.getGroupClass().getProgramType().equals(session.getGroupClass().getProgramType());
                    }
                    return groupClassSubscription.getGroupClass().equals(session.getGroupClass());
                });

        if (!hasClassSub) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Member is not subscribed to this group program").build();
        }

        Booking booking = new Booking();
        booking.setMember(member);
        booking.setGroupSession(session);
        booking.setLocalDateTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        session.addBooking(member, booking);
        bookingRepository.persist(booking);

        URI uri = UriBuilder.fromResource(BookingResource.class).path(String.valueOf(booking.getId())).build();
        return Response.created(uri).entity(bookingMapper.toRepresentation(booking)).build();
    }

    /**
     * Cancels a booking and removes it from the session.
     * Frees up capacity for other members.
     * @param id The booking ID to cancel.
     * @return 204 NO CONTENT on success.
     */
    @DELETE
    @Path("/{id:[0-9]+}")
    @Transactional
    public Response cancel(@PathParam("id") Long id) {
        Booking booking = bookingRepository.findById(id);
        if (booking == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (booking.getGroupSession() != null) {
            booking.getGroupSession().removeBooking(booking);
        }
        
        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.delete(booking);

        return Response.noContent().build();
    }
}
