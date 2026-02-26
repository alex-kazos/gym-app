# Gym Management System 🏋️‍♂️

## Project Overview

The **Gym Management System** is designed to organize, manage, and monitor the operations of a modern fitness facility. It provides a comprehensive solution for managing gym members, subscriptions, group training programs, and generating business insights.

The system supports online member registration and subscription payments, group program management with flexible participation options, attendance tracking, and detailed analytics for gym owners.

---

## Table of Contents

- [Features](#features)
- [System Roles](#system-roles)
- [Functional Specifications](#functional-specifications)
  - [Member Registration](#member-registration)
  - [Subscription Management](#subscription-management)
  - [Group Training Programs](#group-training-programs)
  - [Booking System](#booking-system)
  - [Attendance Tracking](#attendance-tracking)
  - [Billing System](#billing-system)
  - [Notifications and Reminders](#notifications-and-reminders)
  - [Analytics and Statistics](#analytics-and-statistics)
- [Domain Model](#domain-model)
- [Assumptions and Constraints](#assumptions-and-constraints)

---

## Features

- **Online Member Registration** – Members can register electronically with approval by the gym owner
- **Electronic Subscription Payments** – Monthly subscriptions can be paid online
- **Group Training Program Management** – Support for programs like Yoga, Spinning, and Cross Training
- **Flexible Group Program Subscriptions** – Monthly subscription or pay-per-attendance options
- **Attendance Tracking and Analysis** – Monitor member presence and workout patterns
- **Automated Notifications** – Reminders for inactive members and attendance streaks
- **Billing Calculation** – Automatic calculation of monthly charges based on base subscription and group program participation
- **Owner Statistics Dashboard** – Monthly revenue, revenue per program, and peak hours analysis

---

## System Roles

The system supports three primary roles:

| **Role**         | **Description**                                                                         |
|------------------| --------------------------------------------------------------------------------------- |
| Gym Owner        | Approves member registrations, manages operations, views statistics and revenue reports |
| Gym Members      | Register online, manage subscriptions, book group activities, track attendance          |
| Trainers         | Lead group training programs, manage session schedules                                  |

---

## Functional Specifications

### Member Registration

The registration process is fully **electronic**:

1. A prospective member submits an online registration request containing:
   - Personal information (name, contact details, address, etc.)
   - User credentials (username, password)
   - Preferred subscription type

2. The **gym owner** reviews the registration request and can:
   - **Approve** – Member gains access to the system
   - **Reject** – Member receives notification with reason (if provided)

3. Upon approval, the member can:
   - Log in to their account
   - Select and pay for subscriptions
   - Book group activities

> **Note**: No registration is complete until approved by the gym owner.

---

### Subscription Management

#### Base Subscription

Each member has a **base monthly subscription** that grants:

- Access to gym facilities
- Use of gym equipment
- Attendance tracking benefits

#### Subscription Payment

- All subscription payments are processed **electronically**
- Members receive invoices based on their calculated monthly charges
- Payment status is tracked (pending, paid, overdue)

---

### Group Training Programs

The system manages group training programs such as:

- 🧘 **Yoga**
- 🚴 **Spinning**
- 💪 **Cross Training**

#### Program Structure

Each **program** consists of one or more **sections (τμήματα)**:

| **Attribute** | **Description**                              |
|---------------|----------------------------------------------|
| Program Name  | Name of the activity (e.g., Yoga, Spinning)  |
| Section       | A specific class within the program          |
| Day of Week   | The day when the section meets               |
| Time          | The scheduled time for the section           |
| Location      | The room/area where the activity takes place |
| Capacity      | Maximum number of participants               |
| Trainer       | The instructor leading the session           |

#### Subscription Types for Group Programs

Members can participate in group programs through **two subscription models**:

##### 1. Monthly Subscription (Μηνιαία Συνδρομή)

- Member subscribes to a specific **section** of a program
- Fixed monthly fee regardless of attendance
- Guaranteed spot in the chosen section
- Suitable for members with regular schedules

##### 2. Pay-Per-Attendance (Βάσει Προσέλευσης)

- Member books individual spots in any available section
- Charged based on actual attendance
- **Attendance fee**: Full fee when member attends
- **No-show fee**: Reduced fee charged if member books but doesn't attend
- Flexible option for members with irregular schedules

> **Important**: Members can subscribe to multiple group programs simultaneously, using either subscription model for each.

---

### Booking System

#### For Monthly Subscribers

- Automatically enrolled in their chosen section
- No need to book individual sessions

#### For Pay-Per-Attendance Members

- Can view available sections and their capacity
- Submit booking requests for specific sessions
- System checks availability and confirms booking
- Can cancel bookings (subject to cancellation policy)

#### Availability Search

The system provides **automatic search functionality** to find available activities based on:

- Program type
- Date and day of week
- Available capacity
- Time preferences

---

### Attendance Tracking

The system tracks and analyzes member presence:

| **Feature**        | **Description**                         |
| ------------------ |-----------------------------------------|
| Daily Attendance   | Records when members visit the gym      |
| Workout Days       | Tracks days when members exercise       |
| Non-Workout Days   | Identifies gaps in attendance           |
| Weekly Patterns    | Analyzes weekly attendance consistency  |
| Attendance Streaks | Monitors consecutive attendance periods |

#### Time Zones

The day is divided into **time zones** for peak hour analysis:

| **Time Zone**  | **Hours**     |
|----------------| ------------- |
| Morning        | 06:00 - 12:00 |
| Afternoon      | 12:00 - 17:00 |
| Evening        | 17:00 - 21:00 |
| Night          | 21:00 - 00:00 |

---

### Billing System

The system automatically calculates **monthly charges** for each member based on:

```
Monthly Charge = Base Subscription
               + Monthly Group Program Fees
               + Pay-Per-Attendance Fees
               + No-Show Fees
```

#### Fee Components

| **Component**       | **Description**                                            |
|---------------------| ---------------------------------------------------------- |
| Base Subscription   | Fixed monthly fee for gym access                           |
| Monthly Program Fee | Fixed fee for each program subscribed monthly              |
| Attendance Fee      | Per-session fee for pay-per-attendance bookings (attended) |
| No-Show Fee         | Reduced fee for booked but missed sessions                 |

#### Payment Processing

- Monthly invoices are generated automatically
- Members can pay electronically
- Payment history is tracked
- Overdue payments trigger notifications

---

### Notifications and Reminders

The system generates automated notifications:

#### For Members

- **Inactivity Reminder**: Notifies members who haven't visited for a specified period (e.g., one week)
- **Attendance Streak**: Celebrates continuous weekly attendance
- **Booking Confirmations**: Confirms successful activity bookings
- **Payment Reminders**: Alerts for pending payments
- **Upcoming Sessions**: Reminds about booked group activities

#### For Owners

- **New Registration Requests**: Alerts when new members apply
- **Payment Status**: Notifications about overdue payments
- **Capacity Alerts**: Warns when programs are near capacity

---

### Analytics and Statistics

The system provides comprehensive statistics for the **gym owner**:

#### Revenue Reports

The Monthly Revenue report provides total income, revenue breakdown per group program, and month\-over\-month comparison for a specified month.

Input: `month` (format `YYYY-MM`). The report returns total revenue, revenue per program, and monthly trend.



| **Report**         | **Description**                    |
|--------------------| ---------------------------------- |
| Monthly Revenue    | Total income for the month         |
| Revenue by Program | Income breakdown per group program |
| Revenue Trends     | Month-over-month comparison        |


##### Example Monthly Revenue Report

Here is an example of a Monthly Revenue Report for January 2026:

```
{
  "report_type": "monthly_revenue",
  "month": "2026-01",
  "currency": "EUR",
  "total_revenue": 125000,
  "revenue_per_program": [
    {
      "program_id": "fitness_basic",
      "program_name": "Fitness Basic",
      "revenue": 45000
    },
    {
      "program_id": "fitness_premium",
      "program_name": "Fitness Premium",
      "revenue": 60000
    },
    {
      "program_id": "personal_training",
      "program_name": "Personal Training",
      "revenue": 20000
    }
  ],
  "monthly_trend": {
    "previous_month_revenue": 113500,
    "change_percentage": 10.1,
    "trend_direction": "up"
  }
}

```
> **Important**: JSON file not finalized yet.



#### Peak Hours Analysis

The Peak Hours Analysis report summarizes attendance patterns and occupancy across time zones and weekdays for a specified month. 

Input:  `month` (format `YYYY-MM`). The report returns total check-ins, peak days by weekday, peak time zones, and average capacity.

| **Report**      | **Description**                        |
|-----------------|----------------------------------------|
| Peak Days       | Days with highest attendance per month |
| Peak Time Zones | Time periods with highest occupancy    |
| Capacity        | Average gym capacity                   |



##### Example Peak Hours Report

Here is an example of a Peak Hours Analysis Report for January 2026:

```
{
  "report_type": "attendance_tracking",
  "month": "2026-01",
  "total_check_ins": 8420,
  "peak_days_by_weekday": [
    {
      "weekday": "Monday",
      "average_check_ins": 420
    },
    {
      "weekday": "Wednesday",
      "average_check_ins": 390
    },
    {
      "weekday": "Saturday",
      "average_check_ins": 510
    }
  ],
  "peak_time_zones": [
    {
      "time_zone": "morning",
      "time_range": "06:00-11:00",
      "average_check_ins": 280
    },
    {
      "time_zone": "evening",
      "time_range": "17:00-21:00",
      "average_check_ins": 360
    }
  ]
}
```
> **Important**: JSON file not finalized yet.

---

## Domain Model

Domain model diagram representing the main entities and their relationships in the Gym Management System:

![Domain Model](img/gym_management_system_domain_model.png)

---

## Assumptions and Constraints

### Assumptions

1. **Single Gym Location & Owner**: The system manages one physical gym location with one owner
2. **Electronic Payments Only**: All payments are processed electronically through the system
3. **Owner Approval Required**: All new member registrations require explicit owner approval
4. **Capacity Limits**: Group programs have strict capacity limits that cannot be exceeded
5. **Open Gym**: Open gym access is available to all members with a valid base subscription, not day passes included

### Constraints

1. **No Walk-in Registration**: Members must register through the electronic system
2. **No Cash Payments**: The system does not support cash or in-person payments
3. **Program Scheduling**: Each Program has a fixed weekly schedule (same day and time each week)
4. **Booking Required**: Pay-per-attendance members must book in advance to attend group activities
5. **No-Show Policy**: Members are charged a reduced fee for missed bookings (non-refundable)
6. **Group Class Joining**: Members can join a group programs only if a base subscription is active
7. **Group Class Cost**: All the costs and fees for group classes are the same

---

## Technical Documentation

## Test coverage
![JaCoCo Coverage Summary](/GymQuarkus/src/main/resources/jacoco/jacoco-index.png)
Coverage report location:
`src/main/resources/jacoco/jacoco/index.html`


---

**AUEB/MSCIS 2025-26**
