package gr.aueb.gym.representation;

import gr.aueb.gym.domain.GroupSession;
import gr.aueb.gym.persistence.GroupClassRepository;
import gr.aueb.gym.persistence.RoomRepository;
import jakarta.inject.Inject;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct implementation of GroupSession mapping logic.
 */
@Mapper(componentModel = "jakarta", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class GroupSessionMapper {

    @Inject
    protected GroupClassRepository groupClassRepository;

    @Inject
    protected RoomRepository roomRepository;

    @Mapping(target = "capacity", expression = "java(groupSession.getEffectiveCapacity())")
    @Mapping(target = "currentBookings", expression = "java(groupSession.getBookings() != null ? groupSession.getBookings().size() : 0)")
    @Mapping(source = "groupClass.id", target = "groupClassId")
    @Mapping(source = "groupClass.programType", target = "programType")
    @Mapping(source = "room.id", target = "roomId")
    public abstract GroupSessionRepresentation toRepresentation(GroupSession groupSession);

    @Mapping(target = "groupClass", expression = "java(representation.groupClassId != null ? groupClassRepository.findById(representation.groupClassId) : null)")
    @Mapping(target = "room", expression = "java(representation.roomId != null ? roomRepository.findById(representation.roomId) : null)")
    @Mapping(target = "bookings", ignore = true)
    public abstract GroupSession toModel(GroupSessionRepresentation representation);

    public abstract List<GroupSessionRepresentation> toRepresentationList(List<GroupSession> sessions);
}
