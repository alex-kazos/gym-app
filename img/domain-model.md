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

class Subscription {
    StartDate
    EndDate
    Status
    MonthlyFee
}

class GroupClassSubscription {
}

class GroupMonthlySubscription {
    MonthlyFee
}

class PayPerAttendanceSubscription {
    AttendanceFee
    NoShowFee
}

class GroupClass {
    Name
    DayOfWeek
}

class GroupSession {
    Date
    Time
    Capacity
}

class Room {
    Name
    Capacity
}

class Booking {
    DateTime
    BookingStatus
}

class AttendanceRecord {
    AttendanceType
    DateTime
}

class Payment {
    Month
    TotalAmount
    PaymentStatus
}

Gym "1" -- "1" Owner : managed by
Gym "1" -- "*" Trainer : employs
Gym "1" -- "*" GroupClass : hosts

Trainer "1" -- "*" GroupClass : leads

Member "1" -- "1" RegisterRequest : submits
Member "1" -- "*" Subscription : owns
Member "1" -- "*" Booking : makes
Member "1" -- "*" Payment : charged
Member "1" -- "*" AttendanceRecord : has

Subscription "1" -- "*" GroupClassSubscription : includes

GroupClassSubscription <|-- GroupMonthlySubscription
GroupClassSubscription <|-- PayPerAttendanceSubscription
GroupClassSubscription "*" -- "1" GroupClass : applies to

GroupClass "1" -- "*" GroupSession : schedules

GroupSession "*" -- "1" Room : takes place in

Booking "*" -- "1" GroupSession : reserves
Booking "1" -- "0..1" AttendanceRecord : validated by
```