```
---
config:
  layout: elk
---
classDiagram
direction TB
class Member {
FirstName
LastName
Email
/monthlyCharge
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

    class Gym {
	    Name
	    Location
    }

    class RegisterRequest {
	    DateTime
	    Decision
    }

    class GroupClass {
	    Name
	    DayOfWeek
	    Time
	    Capacity
    }

    class Subscription {
	    Status
    }

    class BaseSubscription {
	    MonthlyFee
    }

    class GroupMonthlySubscription {
	    MonthlyFee
    }

    class PayPerAttendanceSubscription {
	    AttendanceFee
	    NoShowFee
    }

    class Booking {
	    DateTime
	    BookingStatus
    }

    class AttendanceRecord {
	    AttendanceType
	    DateTime
    }

    Gym "1" -- "1" Owner : managed by
    Gym "1" -- "*" Trainer : employs
    Gym "1" -- "*" GroupClass : host

    Trainer "1" -- "*" GroupClass : leads

    Owner "1" -- "*" RegisterRequest : approves/rejects

    Member "1" -- "1" RegisterRequest : submits
    Member "1" -- "1" BaseSubscription : owns
    Member "1" -- "*" GroupMonthlySubscription : owns
    Member "1" -- "*" PayPerAttendanceSubscription : owns
    Member "1" -- "*" Booking : makes

    GroupMonthlySubscription "*" -- "1" GroupClass : covers

    Booking "*" -- "1" GroupClass : reserves
    Booking "1" -- "0..1" AttendanceRecord : validated by

    Subscription <|-- BaseSubscription
    Subscription <|-- GroupMonthlySubscription
    Subscription <|-- PayPerAttendanceSubscription
```