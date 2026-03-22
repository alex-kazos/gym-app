package gr.aueb.gym.representation;

import gr.aueb.gym.domain.Member;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct implementation of Member mapping logic.
 */
@Mapper(componentModel = "jakarta", injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public interface MemberMapper {

    @Mapping(source = "personalInfo.firstName", target = "firstName")
    @Mapping(source = "personalInfo.lastName", target = "lastName")
    @Mapping(source = "personalInfo.email", target = "email")
    MemberRepresentation toRepresentation(Member member);

    @Mapping(target = "personalInfo.firstName", source = "firstName")
    @Mapping(target = "personalInfo.lastName", source = "lastName")
    @Mapping(target = "personalInfo.email", source = "email")
    @Mapping(target = "registerRequest", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "attendanceRecords", ignore = true)
    @Mapping(target = "groupClassSubscriptions", ignore = true)
    Member toModel(MemberRepresentation representation);

    List<MemberRepresentation> toRepresentationList(List<Member> members);
}
