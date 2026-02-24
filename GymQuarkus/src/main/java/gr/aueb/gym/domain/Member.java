package gr.aueb.gym.domain;

import gr.aueb.gym.util.SystemDate;
import jakarta.annotation.Nonnull;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "members", 
       uniqueConstraints = @UniqueConstraint(name = "unique_member_email", columnNames = {"email"}))
public class Member {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    @Nonnull
    private PersonalInfo personalInfo;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Booking> bookings = new HashSet<>();

    // Σχέσεις με RegisterRequest
    @OneToOne(mappedBy = "member", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private RegisterRequest registerRequest;

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Subscription> subscriptions = new HashSet<>();

    @OneToMany(mappedBy = "member", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AttendanceRecord> attendanceRecords = new HashSet<>();

    public Member() {
    }

    public Member(Long id, @Nonnull PersonalInfo personalInfo, Set<Booking> bookings, RegisterRequest registerRequest, Set<Subscription> subscriptions) {
        this.id = id;
        this.personalInfo = personalInfo;
        this.bookings = bookings;
        this.registerRequest = registerRequest;
        this.subscriptions = subscriptions;
    }

    public void addAttendanceRecord(AttendanceRecord record) {
        if (record != null) {
            record.setMember(this);
            this.attendanceRecords.add(record);
        }
    }

    public Set<AttendanceRecord> getAttendanceRecords() {
        return attendanceRecords;
    }

    public boolean recordOpenGymVisit() {
        if (!hasActiveBaseSubscription(SystemDate.now())) {
            return false;
        }
        
        AttendanceRecord record = new AttendanceRecord();
        AttendanceType type = AttendanceType.OPEN_GYM;
        record.setDateTime(LocalDateTime.now());
        record.setAttendanceType(type);
        record.setAttendanceStatus(AttendanceStatus.ATTENDED);
        addAttendanceRecord(record);
        return true;
    }

    // Getters και setters
    public Long getId() {
        return id;
    }


    public RegisterRequest getRegisterRequest() {
        return registerRequest;
    }

    public void setRegisterRequest(RegisterRequest registerRequest) {
        this.registerRequest = registerRequest;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Nonnull
    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(@Nonnull PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

    public Set<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(Set<Booking> bookings) {
        this.bookings = bookings;
    }

    public Set<Subscription> getSubscriptions() {
        return subscriptions;
    }


    public boolean hasActiveBaseSubscription(LocalDate date) {
        return subscriptions.stream()
                .anyMatch(s -> s.isActive(date));
    }



    public boolean hasGroupSubscription(GroupClass groupClass, LocalDate date) {
        return subscriptions.stream()
                .filter(subscription -> subscription.isActive(date))
                .flatMap(subscription -> subscription.getGroupSubscriptions().stream())
                .anyMatch(groupClassSubscription -> groupClassSubscription.getGroupClass().equals(groupClass));
    }


    public Set<GroupClassSubscription> getGroupClassSubscriptions() {
        return subscriptions.stream()
                .flatMap(subscription -> subscription.getGroupSubscriptions().stream())
                .collect(Collectors.toSet());
    }

    public void setSubscriptions(Set<Subscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

    public boolean addBooking(Booking booking) {
        if (booking == null || booking.getGroupSession() == null) {
            return false;
        }

        GroupSession session = booking.getGroupSession();

        boolean added = session.addBooking(this, booking);

        if (!added) {
            return false;
        }

        this.bookings.add(booking);
        booking.setMember(this);

        return true;
    }

    public boolean addRegisterRequest(RegisterRequest registerRequest) {
        if (registerRequest == null) {
            return false;
        }
        this.registerRequest = registerRequest;
        registerRequest.setMember(this);
        return true;
    }


    public boolean addSubscription(Subscription subscription) {
        if (subscription == null) {
            return false;
        }

        if (registerRequest == null || registerRequest.getDecision() != DecisionType.ACCEPTED) {
            return false;
        }

        boolean hasOverlap = subscriptions.stream().anyMatch(s -> s.getStatus() == SubscriptionStatus.ACTIVE &&
                        !(subscription.getStartDate().isAfter(s.getEndDate()) ||
                          subscription.getEndDate().isBefore(s.getStartDate())));
        
        if (hasOverlap) {
            return false;
        }

        this.subscriptions.add(subscription);
        subscription.setMember(this);
        return true;
    }

    public BigDecimal calculateTotalCharges(LocalDate billingMonth) {
        if (billingMonth == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;
        
        LocalDate startOfMonth = billingMonth.withDayOfMonth(1);
        LocalDate endOfMonth = billingMonth.withDayOfMonth(billingMonth.lengthOfMonth());
        
        List<Subscription> activeSubs = subscriptions.stream()
                .filter(subscription -> !(subscription.getStartDate().isAfter(endOfMonth) || subscription.getEndDate().isBefore(startOfMonth)))
                .toList();

        for (Subscription subscription : activeSubs) {
            if (subscription.getMonthlyFee() != null) {
                total = total.add(subscription.getMonthlyFee());
            }
            
            for (GroupClassSubscription groupClassSubscription : subscription.getGroupSubscriptions()) {
                total = total.add(groupClassSubscription.calculateFee(new java.util.ArrayList<>(this.bookings), billingMonth));
            }
        }

        return total;
    }


    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}