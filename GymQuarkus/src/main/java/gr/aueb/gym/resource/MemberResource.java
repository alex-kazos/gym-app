package gr.aueb.gym.resource;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.persistence.MemberRepository;
import gr.aueb.gym.representation.MemberMapper;
import gr.aueb.gym.representation.MemberRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.net.URI;
import java.util.List;

@Path("members")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequestScoped
public class MemberResource {

    @Inject
    MemberMapper memberMapper;

    @Inject
    MemberRepository memberRepository;

    @GET
    public List<MemberRepresentation> listAll() {
        return memberMapper.toRepresentationList(memberRepository.listAll());
    }

    @GET
    @Path("/{id:[0-9]+}")
    public Response get(@PathParam("id") Long id) {
        Member member = memberRepository.findById(id);
        if (member == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(memberMapper.toRepresentation(member)).build();
    }

    @POST
    @Transactional
    public Response create(MemberRepresentation representation) {
        if (representation.email == null) {
            throw new RuntimeException();
        }

        Member member = memberMapper.toModel(representation);
        memberRepository.persist(member);
        
        URI uri = UriBuilder.fromResource(MemberResource.class).path(String.valueOf(member.getId())).build();
        return Response.created(uri).entity(memberMapper.toRepresentation(member)).build();
    }
}
