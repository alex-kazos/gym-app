---
config:
  layout: elk
---
classDiagram
    class Member {
        FirstName
        LastName
        Email
    }

    class Owner {
        FirstName
        LastName
    }

    class Trainer {
        FirstName
        LastName
        TrainerType
    }

    class RegisterRequest {
        DateTime
        Decision
    }

    class Gym {
        Name
        Location
    }

    class GroupClass {
        Name
        ClassType
        DateTime
        Attendance Fee
    }

    class Subscription {
        SubscriptionCategory
        Status
        Price
    }

    class Booking {
        DateTime
        BookingStatus
    }

    class AttendanceRecord {
        AttendanceType
        DateTime
    }
    class MonthlyCost {
        Month
        Year
        TotalAmount
        PaymentStatus
    }

    Gym "1" -- "1" Owner : managed by
    Gym "1" -- "*" Trainer : employs
    Gym "1" -- "*" GroupClass : hosts

    Trainer "1" -- "*" GroupClass : manage

    Member "1" -- "1" RegisterRequest : submits
    Member "1" -- "*" Subscription : owns
    Member "1" -- "*" MonthlyCost : billed to
    Member "1" -- "*" Booking : makes

    Owner "1" -- "*" RegisterRequest : approves/rejects

    Subscription "*" -- "0..1" GroupClass : covers

    Booking "*" -- "1" GroupClass : reserves
    Booking "0..1" -- "0..1" AttendanceRecord : validated by