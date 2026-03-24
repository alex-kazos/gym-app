package gr.aueb.gym.representation;

import gr.aueb.gym.domain.Trainer;
import gr.aueb.gym.domain.PersonalInfo;
import gr.aueb.gym.domain.TrainerType; // Βεβαιώσου ότι κάνεις import το σωστό Enum
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TrainerMapper {

    public Trainer toModel(TrainerRepresentation representation) {
        if (representation == null) {
            return null;
        }

        Trainer trainer = new Trainer();
        trainer.setPersonalInfo(new PersonalInfo(
                representation.firstName,
                representation.lastName,
                representation.email
        ));

        if (representation.specialty != null && !representation.specialty.isEmpty()) {
            try {
                trainer.setTrainerType(TrainerType.valueOf(representation.specialty.toUpperCase()));
            } catch (IllegalArgumentException e) {
            }
        }

        return trainer;
    }

    public TrainerRepresentation toRepresentation(Trainer trainer) {
        if (trainer == null) {
            return null;
        }

        TrainerRepresentation representation = new TrainerRepresentation();
        representation.id = trainer.getId();

        if (trainer.getPersonalInfo() != null) {
            representation.firstName = trainer.getPersonalInfo().getFirstName();
            representation.lastName = trainer.getPersonalInfo().getLastName();
            representation.email = trainer.getPersonalInfo().getEmail();
        }

        if (trainer.getTrainerType() != null) {
            representation.specialty = trainer.getTrainerType().name();
        }

        return representation;
    }
}