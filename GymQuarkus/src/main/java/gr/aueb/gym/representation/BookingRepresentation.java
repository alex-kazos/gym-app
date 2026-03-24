package gr.aueb.gym.representation;

import gr.aueb.gym.domain.BookingStatus;
import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.LocalDateTime;

/**
 * REST representation of a {@link gr.aueb.gym.domain.Booking}.
 * Used for both manual Pay-Per-Attendance bookings and automatic enrollments.
 */
@RegisterForReflection
public class BookingRepresentation {
    /** Unique identifier for the booking */
    public Long id;
    /** ID of the member making the booking */
    public Long memberId;
    /** ID of the target group session */
    public Long groupSessionId;
    /** Timestamp of when the booking was made */
    public LocalDateTime localDateTime;
    /** Status of the booking (CONFIRMED or CANCELLED) */
    public BookingStatus bookingStatus;
}
