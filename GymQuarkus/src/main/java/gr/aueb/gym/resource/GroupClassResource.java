package gr.aueb.gym.resource;

import gr.aueb.gym.domain.GroupClass;
import gr.aueb.gym.persistence.GroupClassRepository;
import gr.aueb.gym.representation.GroupClassMapper;
import gr.aueb.gym.representation.GroupClassRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST resource for managing Group Class definitions.
 * Provides full CRUD operations for the gym owner to set up the weekly schedule.
 */
@Path("group-classes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class GroupClassResource {

    @Inject
    GroupClassRepository groupClassRepository;

    @Inject
    gr.aueb.gym.persistence.TrainerRepository trainerRepository;

    @Inject
    gr.aueb.gym.persistence.RoomRepository roomRepository;

    @Inject
    gr.aueb.gym.persistence.GymRepository gymRepository;

    @Inject
    GroupClassMapper groupClassMapper;

    /**
     * Lists all registered group classes.
     * @return List of group class representations.
     */
    @GET
    public List<GroupClassRepresentation> listAll() {
        return groupClassMapper.toRepresentationList(groupClassRepository.listAll());
    }

    /**
     * Retrieves a specific group class by its ID.
     * @param id The group class ID.
     * @return 200 OK with the representation, or 404 NOT FOUND.
     */
    @GET
    @Path("/{id:[0-9]+}")
    public Response get(@PathParam("id") Long id) {
        GroupClass groupClass = groupClassRepository.findById(id);
        if (groupClass == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(groupClassMapper.toRepresentation(groupClass)).build();
    }

    /**
     * Creates a new group class definition.
     * Validates that the referenced trainer, room, and gym exist.
     * @param representation Data for the new group class.
     * @return 201 CREATED with the new representation, or 400 BAD REQUEST.
     */
    @POST
    @Transactional
    public Response create(GroupClassRepresentation representation) {
        if (representation.trainerId == null || trainerRepository.findById(representation.trainerId) == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid trainer ID").build();
        }
        if (representation.roomId == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room ID").build();
        }
        gr.aueb.gym.domain.Room room = roomRepository.findById(representation.roomId);
        if (room == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room ID").build();
        }

        if (representation.capacity > room.getCapacity()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Requested capacity (" + representation.capacity + ") exceeds room capacity (" + room.getCapacity() + ")")
                    .build();
        }

        if (representation.gymId == null || gymRepository.findById(representation.gymId) == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid gym ID").build();
        }

        if (hasSchedulingConflict(null, representation)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Scheduling conflict: The trainer or room is already assigned to another class at this day and time.")
                    .build();
        }

        GroupClass groupClass = groupClassMapper.toModel(representation);
        groupClassRepository.persist(groupClass);

        URI uri = UriBuilder.fromResource(GroupClassResource.class).path(String.valueOf(groupClass.getId())).build();
        return Response.created(uri).entity(groupClassMapper.toRepresentation(groupClass)).build();
    }

    /**
     * Updates an existing group class.
     * Validates that the referenced trainer, room, and gym exist.
     * @param id The ID of the class to update.
     * @param representation Updated data.
     * @return 200 OK with the updated representation, or 400/404.
     */
    @PUT
    @Path("/{id:[0-9]+}")
    @Transactional
    public Response update(@PathParam("id") Long id, GroupClassRepresentation representation) {
        GroupClass groupClass = groupClassRepository.findById(id);
        if (groupClass == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        if (representation.trainerId == null || trainerRepository.findById(representation.trainerId) == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid trainer ID").build();
        }
        if (representation.roomId == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room ID").build();
        }
        gr.aueb.gym.domain.Room room = roomRepository.findById(representation.roomId);
        if (room == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid room ID").build();
        }

        if (representation.capacity > room.getCapacity()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Requested capacity (" + representation.capacity + ") exceeds room capacity (" + room.getCapacity() + ")")
                    .build();
        }

        for (gr.aueb.gym.domain.GroupSession session : groupClass.getGroupSessions()) {
            if (representation.capacity < session.getBookings().size()) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity("Cannot reduce capacity to " + representation.capacity + " because session on " + session.getDate() + " already has " + session.getBookings().size() + " active bookings.")
                        .build();
            }
        }

        if (representation.gymId == null || gymRepository.findById(representation.gymId) == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid gym ID").build();
        }

        if (hasSchedulingConflict(id, representation)) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Scheduling conflict: The trainer or room is already assigned to another class at this day and time.")
                    .build();
        }

        GroupClass updated = groupClassMapper.toModel(representation);
        groupClass.setProgramType(updated.getProgramType());
        groupClass.setWeekDay(updated.getWeekDay());
        groupClass.setStartTime(updated.getStartTime());
        groupClass.setCapacity(updated.getCapacity());
        groupClass.setTrainer(updated.getTrainer());
        groupClass.setRoom(updated.getRoom());
        groupClass.setGym(updated.getGym());

        return Response.ok(groupClassMapper.toRepresentation(groupClass)).build();
    }

    /**
     * Checks if the requested schedule conflicts with an existing class for either the trainer or the room.
     */
    private boolean hasSchedulingConflict(Long excludeId, GroupClassRepresentation rep) {
        String query = "((trainer.id = ?1) OR (room.id = ?2)) AND weekDay = ?3 AND startTime = ?4";
        
        List<GroupClass> conflicts;
        if (excludeId != null) {
            query += " AND id != ?5";
            conflicts = groupClassRepository.list(query, rep.trainerId, rep.roomId, rep.weekDay, rep.startTime, excludeId);
        } else {
            conflicts = groupClassRepository.list(query, rep.trainerId, rep.roomId, rep.weekDay, rep.startTime);
        }

        return !conflicts.isEmpty();
    }

    /**
     * Deletes a group class definition.
     * @param id The ID to delete.
     * @return 204 NO CONTENT on success.
     */
    @DELETE
    @Path("/{id:[0-9]+}")
    @Transactional
    public Response delete(@PathParam("id") Long id) {
        boolean deleted = groupClassRepository.deleteById(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }
}
