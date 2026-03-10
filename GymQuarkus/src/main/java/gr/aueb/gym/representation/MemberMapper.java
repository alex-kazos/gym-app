package gr.aueb.gym.representation;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.persistence.MemberRepository;
import jakarta.inject.Inject;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "jakarta",
        injectionStrategy = InjectionStrategy.CONSTRUCTOR)
public abstract class MemberMapper {

    @Inject
    MemberRepository memberRepository;

    @Mapping(target = "firstName", source = "personalInfo.firstName")
    @Mapping(target = "lastName", source = "personalInfo.lastName")
    @Mapping(target = "email", source = "personalInfo.email")
    public abstract MemberRepresentation toRepresentation(Member member);

    @Mapping(target = "personalInfo.firstName", source = "firstName")
    @Mapping(target = "personalInfo.lastName", source = "lastName")
    @Mapping(target = "personalInfo.email", source = "email")
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "registerRequest", ignore = true)
    @Mapping(target = "subscriptions", ignore = true)
    @Mapping(target = "attendanceRecords", ignore = true)
    public abstract Member toModel(MemberRepresentation representation);

    public abstract List<MemberRepresentation> toRepresentationList(List<Member> members);

}
