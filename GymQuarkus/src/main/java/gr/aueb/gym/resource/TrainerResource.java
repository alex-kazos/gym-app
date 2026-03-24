package gr.aueb.gym.resource;

import gr.aueb.gym.domain.Trainer;
import gr.aueb.gym.persistence.GroupClassRepository;
import gr.aueb.gym.persistence.TrainerRepository;
import gr.aueb.gym.representation.TrainerMapper;
import gr.aueb.gym.representation.TrainerRepresentation;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Path("/trainers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TrainerResource {

    @Inject
    TrainerRepository trainerRepository;

    @Inject
    TrainerMapper trainerMapper;

    @Inject
    GroupClassRepository groupClassRepository;

    @Inject
    gr.aueb.gym.persistence.GymRepository gymRepository;

    @GET
    public List<TrainerRepresentation> getAllTrainers() {
        return trainerRepository.listAll().stream()
                .map(trainerMapper::toRepresentation)
                .collect(Collectors.toList());
    }

    @GET
    @Path("/{id}")
    public Response getTrainer(@PathParam("id") Long id) {
        Trainer trainer = trainerRepository.findById(id);
        if (trainer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(trainerMapper.toRepresentation(trainer)).build();
    }

    @POST
    @Transactional
    public Response createTrainer(TrainerRepresentation representation) {
        Trainer trainer = trainerMapper.toModel(representation);
        trainer.setGym(gymRepository.findById(1L));

        trainerRepository.persist(trainer);

        URI uri = UriBuilder.fromResource(TrainerResource.class)
                .path(String.valueOf(trainer.getId()))
                .build();

        return Response.created(uri)
                .entity(trainerMapper.toRepresentation(trainer))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateTrainer(@PathParam("id") Long id, TrainerRepresentation representation) {
        Trainer existingTrainer = trainerRepository.findById(id);
        if (existingTrainer == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        existingTrainer.getPersonalInfo().setFirstName(representation.firstName);
        existingTrainer.getPersonalInfo().setLastName(representation.lastName);
        existingTrainer.getPersonalInfo().setEmail(representation.email);


        return Response.ok(trainerMapper.toRepresentation(existingTrainer)).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteTrainer(@PathParam("id") Long id) {
        String query = "set trainer = null where trainer.id = ?1 ";
        groupClassRepository.update(query,id);

        boolean deleted = trainerRepository.deleteById(id);
        if (deleted) {

            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}

