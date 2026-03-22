package gr.aueb.gym.representation;

import gr.aueb.gym.domain.GroupClass;
import gr.aueb.gym.persistence.GymRepository;
import gr.aueb.gym.persistence.RoomRepository;
import gr.aueb.gym.persistence.TrainerRepository;
import jakarta.inject.Inject;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct implementation of GroupClass mapping logic.
 */
@Mapper(componentModel = "jakarta", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class GroupClassMapper {

    @Inject
    protected TrainerRepository trainerRepository;

    @Inject
    protected GymRepository gymRepository;

    @Inject
    protected RoomRepository roomRepository;

    @Mapping(source = "trainer.id", target = "trainerId")
    @Mapping(source = "room.id", target = "roomId")
    @Mapping(source = "gym.id", target = "gymId")
    public abstract GroupClassRepresentation toRepresentation(GroupClass groupClass);

    @Mapping(target = "trainer", expression = "java(representation.trainerId != null ? trainerRepository.findById(representation.trainerId) : null)")
    @Mapping(target = "room", expression = "java(representation.roomId != null ? roomRepository.findById(representation.roomId) : null)")
    @Mapping(target = "gym", expression = "java(representation.gymId != null ? gymRepository.findById(representation.gymId) : null)")
    @Mapping(target = "groupSessions", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    public abstract GroupClass toModel(GroupClassRepresentation representation);

    public abstract List<GroupClassRepresentation> toRepresentationList(List<GroupClass> groupClasses);
}
