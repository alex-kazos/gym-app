package gr.aueb.gym.resource;

import gr.aueb.gym.domain.*;
import gr.aueb.gym.persistence.BookingRepository;
import gr.aueb.gym.persistence.GroupClassRepository;
import gr.aueb.gym.persistence.GroupSessionRepository;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.representation.GroupSessionMapper;
import gr.aueb.gym.representation.GroupSessionRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * REST resource for managing concrete Group Sessions instances.
 * Handles the generation of sessions from recurring schedules and availability search.
 */
@Path("group-sessions")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class GroupSessionResource {

    @Inject
    GroupSessionRepository groupSessionRepository;

    @Inject
    GroupClassRepository groupClassRepository;

    @Inject
    MemberRepository memberRepository;

    @Inject
    BookingRepository bookingRepository;

    @Inject
    gr.aueb.gym.persistence.RoomRepository roomRepository;

    @Inject
    GroupSessionMapper groupSessionMapper;

    /**
     * Lists group sessions with optional filters for availability search.
     * @param startStr Optional start date filter (ISO).
     * @param endStr Optional end date filter (ISO).
     * @param programType Optional program type filter.
     * @param onlyAvailable If true, returns only sessions with remaining capacity.
     * @param timeStr Optional specific time preference filter.
     * @return List of filtered session representations.
     */
    @GET
    public List<GroupSessionRepresentation> listAll(@QueryParam("startDate") String startStr,
                                                   @QueryParam("endDate") String endStr,
                                                   @QueryParam("programType") ProgramType programType,
                                                   @QueryParam("onlyAvailable") @DefaultValue("false") boolean onlyAvailable,
                                                   @QueryParam("time") String timeStr) {
        List<GroupSession> sessions = groupSessionRepository.listAll();

        if (startStr != null) {
            LocalDate start = LocalDate.parse(startStr);
            sessions = sessions.stream().filter(s -> !s.getDate().isBefore(start)).collect(Collectors.toList());
        }

        if (endStr != null) {
            LocalDate end = LocalDate.parse(endStr);
            sessions = sessions.stream().filter(s -> !s.getDate().isAfter(end)).collect(Collectors.toList());
        }

        if (programType != null) {
            sessions = sessions.stream().filter(s -> s.getGroupClass().getProgramType() == programType).collect(Collectors.toList());
        }

        if (onlyAvailable) {
            sessions = sessions.stream().filter(s -> !s.isFull()).collect(Collectors.toList());
        }

        if (timeStr != null) {
            java.time.LocalTime time = java.time.LocalTime.parse(timeStr);
            sessions = sessions.stream().filter(s -> s.getTime().equals(time)).collect(Collectors.toList());
        }

        return groupSessionMapper.toRepresentationList(sessions);
    }

    /**
     * Retrieves a specific group session.
     * @param id The session ID.
     * @return 200 OK with representation, or 404 NOT FOUND.
     */
    @GET
    @Path("/{id:[0-9]+}")
    public Response get(@PathParam("id") Long id) {
        GroupSession session = groupSessionRepository.findById(id);
        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(groupSessionMapper.toRepresentation(session)).build();
    }

    /**
     * Updates an existing group session instance.
     * Allows for one-off changes to room, time, or capacity for a specific date.
     * @param id The session ID.
     * @param representation Updated session data.
     * @return 200 OK with the updated representation.
     */
    @PUT
    @Path("/{id:[0-9]+}")
    @Transactional
    public Response update(@PathParam("id") Long id, GroupSessionRepresentation representation) {
        GroupSession session = groupSessionRepository.findById(id);
        if (session == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (representation.roomId != null) {
            Room room = roomRepository.findById(representation.roomId);
            if (room == null) {
                return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room ID").build();
            }
            session.setRoom(room);
        }

        if (session.getRoom() != null) {
            if (representation.capacity > session.getRoom().getCapacity()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Requested capacity (" + representation.capacity + ") exceeds room capacity (" + session.getRoom().getCapacity() + ")")
                        .build();
            }
        }

        if (representation.capacity < session.getBookings().size()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Cannot reduce capacity to " + representation.capacity + " because there are already " + session.getBookings().size() + " active bookings.")
                    .build();
        }

        session.setDate(representation.date);
        session.setTime(representation.time);
        session.setCapacity(representation.capacity);

        return Response.ok(groupSessionMapper.toRepresentation(session)).build();
    }

    /**
     * Deletes a specific group session instance.
     * Automatically removes all associated bookings due to cascading rules.
     * @param id The session ID to delete.
     * @return 204 NO CONTENT on success.
     */
    @DELETE
    @Path("/{id:[0-9]+}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = groupSessionRepository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    /**
     * Generates session instances for a specified date range based on fixed class schedules.
     * Automatically enrolls members who have a {@link GroupMonthlySubscription} for the corresponding class.
     * @param startStr The start date (inclusive) for generation.
     * @param endStr The end date (inclusive) for generation.
     * @return 200 OK upon successful generation.
     */
    @POST
    @Path("/generate")
    @Transactional
    public Response generateSessions(@QueryParam("startDate") String startStr, @QueryParam("endDate") String endStr) {
        LocalDate start = LocalDate.parse(startStr);
        LocalDate end = LocalDate.parse(endStr);

        if (start.plusMonths(1).isBefore(end)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Generation period cannot exceed one month for performance and integrity reasons.")
                    .build();
        }

        List<GroupClass> groupClasses = groupClassRepository.listAll();
        int generatedCount = 0;
        int skippedCount = 0;

        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            DayOfWeek dayOfWeek = date.getDayOfWeek();
            for (GroupClass groupClass : groupClasses) {
                if (groupClass.getWeekDay() == dayOfWeek) {
                    long count = groupSessionRepository.count("date = ?1 and time = ?2 and groupClass = ?3", date, groupClass.getStartTime(), groupClass);
                    if (count == 0) {
                        GroupSession session = new GroupSession();
                        session.setDate(date);
                        session.setTime(groupClass.getStartTime());
                        session.setGroupClass(groupClass);
                        session.setRoom(groupClass.getRoom());
                        groupSessionRepository.persist(session);

                        enrollMonthlySubscribers(session);
                        generatedCount++;
                    } else {
                        skippedCount++;
                    }
                }
            }
        }
        
        String message = String.format("Generation complete. Created %d sessions, skipped %d existing sessions.", generatedCount, skippedCount);
        return Response.ok().entity(message).build();
    }

    /**
     * Internal helper to automatically enroll members with fixed monthly subscriptions.
     * Validates membership status and subscription activity before creating bookings.
     */
    private void enrollMonthlySubscribers(GroupSession session) {
        GroupClass sessionGroupClass = session.getGroupClass();
        LocalDate date = session.getDate();

        List<Member> members = memberRepository.listAll();
        for (Member member : members) {
            if (member.getRegisterRequest() != null && member.getRegisterRequest().getDecision() == DecisionType.ACCEPTED) {
                for (Subscription memberSub : member.getSubscriptions()) {
                    if (memberSub.isActive(date)) {
                        for (GroupClassSubscription memberGroupSubs : memberSub.getGroupSubscriptions()) {
                            if (memberGroupSubs instanceof GroupMonthlySubscription && memberGroupSubs.getGroupClass().equals(sessionGroupClass)) {
                                Booking booking = new Booking();
                                booking.setGroupSession(session);
                                booking.setMember(member);
                                booking.setLocalDateTime(LocalDateTime.now());
                                booking.setBookingStatus(BookingStatus.CONFIRMED);
                                
                                if (session.addBooking(member, booking)) {
                                    bookingRepository.persist(booking);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
