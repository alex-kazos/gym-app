package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Initializer {

    private EntityManager em;

    public Initializer() {
        em = JPAUtil.getCurrentEntityManager();
    }

    public void eraseData() {
        EntityTransaction tx = em.getTransaction();
        if (!tx.isActive())
            tx.begin();

        em.createNativeQuery("SET REFERENTIAL_INTEGRITY FALSE").executeUpdate();
        em.createNativeQuery("delete from attendance_records").executeUpdate();
        em.createNativeQuery("delete from payments").executeUpdate();
        em.createNativeQuery("delete from bookings").executeUpdate();
        em.createNativeQuery("delete from group_sessions").executeUpdate();
        em.createNativeQuery("delete from group_class_subscriptions").executeUpdate();
        em.createNativeQuery("delete from subscription").executeUpdate();
        em.createNativeQuery("delete from group_class").executeUpdate();
        em.createNativeQuery("delete from trainers").executeUpdate();
        em.createNativeQuery("delete from rooms").executeUpdate();
        em.createNativeQuery("delete from register_request").executeUpdate();
        em.createNativeQuery("delete from members").executeUpdate();
        em.createNativeQuery("delete from owners").executeUpdate();
        em.createNativeQuery("delete from gyms").executeUpdate();
        em.createNativeQuery("SET REFERENTIAL_INTEGRITY TRUE").executeUpdate();

        tx.commit();
    }

    public void prepareData() {
        eraseData();

        EntityTransaction tx = em.getTransaction();
        if (!tx.isActive())
            tx.begin();

        PersonalInfo ownerInfo = new PersonalInfo("George", "Smith", "owner@gym.com");
        Owner owner = new Owner();
        owner.setPersonalInfo(ownerInfo);

        Gym gym = new Gym();
        gym.setName("The Iron Gym");
        gym.setLocation("Athens");
        gym.setOwner(owner);
        owner.setGym(gym);

        PersonalInfo trainerInfo = new PersonalInfo("Jack", "Black", "jack.black@gym.com");
        Trainer trainer = new Trainer();
        trainer.setPersonalInfo(trainerInfo);
        trainer.setGym(gym);
        trainer.setTrainerType(TrainerType.GROUP_TRAINER);

        PersonalInfo memberInfo = new PersonalInfo("Alice", "Wonderland", "alice@gym.com");
        Member member = new Member();
        member.setPersonalInfo(memberInfo);

        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setDateTime(LocalDateTime.now());
        registerRequest.setDecision(DecisionType.ACCEPTED);
        registerRequest.setMember(member);
        member.setRegisterRequest(registerRequest);

        Room room = new Room();
        room.setRoomName("Room A");
        room.setCapacity(20);

        GroupClass groupClass = new GroupClass();
        groupClass.setProgramType(ProgramType.YOGA);
        groupClass.setWeekDay(DayOfWeek.MONDAY);
        groupClass.setCapacity(15);
        groupClass.setGym(gym);
        groupClass.setTrainer(trainer);

        GroupSession session = new GroupSession();
        session.setDate(LocalDate.now());
        session.setTime(LocalTime.of(10, 0));
        session.setGroupClass(groupClass);
        session.setRoom(room);

        Booking booking = new Booking();
        booking.setLocalDateTime(LocalDateTime.now());
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setGroupSession(session);
        booking.setMember(member);

        AttendanceRecord attendance = new AttendanceRecord();
        attendance.setDateTime(LocalDateTime.now());
        attendance.setAttendanceStatus(AttendanceStatus.ATTENDED);
        attendance.setAttendanceType(AttendanceType.GROUP_CLASS);
        attendance.setBooking(booking);
        attendance.setMember(member);

        Subscription sub = new Subscription();
        sub.setStartDate(LocalDate.now());
        sub.setEndDate(LocalDate.now().plusMonths(1));
        sub.setStatus(SubscriptionStatus.ACTIVE);
        sub.setMonthlyFee(new BigDecimal("50.00"));
        sub.setMember(member);

        GroupMonthlySubscription groupMonthly = new GroupMonthlySubscription();
        groupMonthly.setSubscription(sub);
        groupMonthly.setGroupClass(groupClass);
        groupMonthly.setMonthlyFee(new BigDecimal("20.00"));

        PayPerAttendanceSubscription payPerAttendance = new PayPerAttendanceSubscription();
        payPerAttendance.setSubscription(sub);
        payPerAttendance.setGroupClass(groupClass);
        payPerAttendance.setAttendanceFee(new BigDecimal("10.00"));
        payPerAttendance.setNoShowFee(new BigDecimal("5.00"));

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setMonth(LocalDate.now());
        payment.setTotalAmount(new BigDecimal("70.00"));
        payment.setPaymentStatus(PaymentStatus.PAID);

        em.persist(gym);
        em.persist(owner);
        em.persist(trainer);
        em.persist(member);
        em.persist(registerRequest);
        em.persist(room);
        em.persist(groupClass);
        em.persist(session);
        em.persist(booking);
        em.persist(attendance);
        em.persist(sub);
        em.persist(groupMonthly);
        em.persist(payPerAttendance);
        em.persist(payment);

        tx.commit();
    }
}
