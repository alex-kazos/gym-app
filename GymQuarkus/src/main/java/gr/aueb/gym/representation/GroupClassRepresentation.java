package gr.aueb.gym.representation;

import gr.aueb.gym.domain.ProgramType;
import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.DayOfWeek;

/**
 * REST representation of a {@link gr.aueb.gym.domain.GroupClass}.
 * Encapsulates the fixed weekly schedule and trainer/room requirements.
 */
@RegisterForReflection
public class GroupClassRepresentation {
    /** Unique identifier for the group class */
    public Long id;
    /** The type of program (e.g., YOGA, CROSS_TRAINING) */
    public ProgramType programType;
    /** The recurring day of the week for this class */
    public DayOfWeek weekDay;
    /** The recurring start time for this class */
    public java.time.LocalTime startTime;
    /** Maximum participant capacity defined for this program */
    public int capacity;
    /** ID of the assigned trainer */
    public Long trainerId;
    /** ID of the default room where the class takes place */
    public Long roomId;
    /** ID of the gym hosting this class */
    public Long gymId;
}
