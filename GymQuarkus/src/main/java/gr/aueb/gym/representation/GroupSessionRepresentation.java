package gr.aueb.gym.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * REST representation of a specific {@link gr.aueb.gym.domain.GroupSession}.
 * Includes dynamic data like current enrollment numbers.
 */
@RegisterForReflection
public class GroupSessionRepresentation {
    /** Unique identifier for the session */
    public Long id;
    /** The type of program (e.g., YOGA, CROSS_TRAINING) */
    public gr.aueb.gym.domain.ProgramType programType;
    /** The specific date of this session instance */
    public LocalDate date;
    /** The start time of the session */
    public LocalTime time;
    /** ID of the parent GroupClass definition */
    public Long groupClassId;
    /** ID of the room where the session is held */
    public Long roomId;
    /** Current number of confirmed bookings */
    public int currentBookings;
    /** Effective capacity (minimum of class and room capacity) */
    public int capacity;
}
