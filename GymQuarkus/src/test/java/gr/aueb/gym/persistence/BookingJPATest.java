package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Booking;
import gr.aueb.gym.domain.BookingStatus;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class BookingJPATest extends JPATest {

    @Test
    public void testBookingCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Booking> bookings = em.createQuery("select b from Booking b", Booking.class).getResultList();
        assertEquals(1, bookings.size());
        Booking booking = bookings.get(0);

        // Update
        booking.setBookingStatus(BookingStatus.CANCELLED);
        em.merge(booking);
        tx.commit();

        tx.begin();
        Booking updatedBooking = em.find(Booking.class, booking.getId());
        assertEquals(BookingStatus.CANCELLED, updatedBooking.getBookingStatus());
        tx.commit();
    }

    @Test
    public void testFetchBookingWithMemberAndSession() {
        List<Booking> results = em
                .createQuery("select b from Booking b join fetch b.member join fetch b.groupSession", Booking.class)
                .getResultList();
        assertEquals(1, results.size());
        Booking booking = results.get(0);

        assertNotNull(booking.getMember());
        assertEquals("Alice", booking.getMember().getPersonalInfo().getFirstName());

        assertNotNull(booking.getGroupSession());
        assertNotNull(booking.getGroupSession().getTime());
    }
}
