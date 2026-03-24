package gr.aueb.gym.representation;

import gr.aueb.gym.domain.Booking;
import gr.aueb.gym.persistence.GroupSessionRepository;
import gr.aueb.gym.persistence.MemberRepository;
import jakarta.inject.Inject;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct implementation of Booking mapping logic.
 */
@Mapper(componentModel = "jakarta", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class BookingMapper {

    @Inject
    protected MemberRepository memberRepository;

    @Inject
    protected GroupSessionRepository groupSessionRepository;

    @Mapping(source = "member.id", target = "memberId")
    @Mapping(source = "groupSession.id", target = "groupSessionId")
    public abstract BookingRepresentation toRepresentation(Booking booking);

    @Mapping(target = "member", expression = "java(representation.memberId != null ? memberRepository.findById(representation.memberId) : null)")
    @Mapping(target = "groupSession", expression = "java(representation.groupSessionId != null ? groupSessionRepository.findById(representation.groupSessionId) : null)")
    @Mapping(target = "attendanceRecord", ignore = true)
    public abstract Booking toModel(BookingRepresentation representation);

    public abstract List<BookingRepresentation> toRepresentationList(List<Booking> bookings);
}
