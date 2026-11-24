# Secure IT Helpdesk

A role-based Android IT support ticket management application built with Kotlin and Jetpack Compose. The application provides a centralized platform for users to report technical issues, administrators to manage support requests, and technicians to handle and resolve assigned tickets.

## Overview

Secure IT Helpdesk is designed to simplify IT support operations by providing an organized ticket management workflow.

Users can create and track support tickets, administrators can manage requests and assign technicians, while technicians can accept assigned work and update ticket progress.

The application integrates Firebase for authentication and cloud data storage, alongside Room Database for local data persistence.

## Features
### Authentication and User Management
- User registration and login using Firebase Authentication.
- Role-based access for Users, Administrators and Technicians.
- User profile management through Cloud Firestore.

### Ticket Management
- Create support tickets with titles, descriptions and categories.
- View submitted support tickets.
- Track ticket status throughout its lifecycle.
- Support ticket statuses:
    - Open
    - In Progress
    - Resolved

### Administrator Dashboard
- View and manage support tickets.
- Sort tickets by date and status.
- Assign available technicians to support requests.
- Update ticket statuses.
- Add resolution notes.

### Technician Dashboard
- View available support tickets.
- Accept unassigned tickets.
- View assigned tickets.
- Update ticket progress.
- Mark tickets as resolved with resolution notes.

### Audit Logging
- Record important ticket-related actions.
- Capture the identity and role of the actor.
- Record ticket references and status transitions.
- Store event timestamps.
- Provide administrators with a dedicated audit log viewing screen.
- Restrict audit log reading and client-side modification through Firestore Security Rules.

### Local Data Persistence
- Room Database for local ticket storage.
- Firestore as the cloud data source.
- Repository-based data access.

## Technology Stack

| Technology              | Purpose                            |
|-------------------------|------------------------------------|
| Kotlin                  | Primary programming language       |
| Jetpack Compose         | Android user interface             |
| Material 3              | UI components and styling          |
| Firebase Authentication | User authentication                |
| Cloud Firestore         | Cloud database                     |
| Room Database           | Local data persistence             |
| Kotlin Coroutines       | Asynchronous operations            |
| Kotlin Flow             | Reactive data streams              |
| Navigation Compose      | Screen navigation                  |
| Android Studio          | Development environment            |
| Git and GitHub          | Version control                    |

## Application Architecture

The application follows a separation-of-concerns approach using ViewModels and repositories.

The main components include:

- **UI Layer:** Jetpack Compose screens.
- **ViewModel Layer:** Manages UI state and application logic.
- **Repository Layer:** Handles data operations.
- **Cloud Data Source:** Firebase Authentication and Cloud Firestore.
- **Local Data Source:** Room Database.

## Ticket Workflow

1. A user registers and logs into the application.
2. The user creates a support ticket.
3. The administrator views incoming tickets.
4. The administrator assigns a technician.
5. The technician accepts the ticket.
6. The technician works on the issue and updates its status.
7. The technician resolves the ticket and submits resolution notes.
8. Relevant actions are recorded in the audit logs.

### User Roles

The application supports three roles:

| Role       | Responsibilities                                 |
|------------|--------------------------------------------------|
| USER       | Create and track support tickets                 |
| ADMIN      | Manage tickets and assign technicians            |
| TECHNICIAN | Accept, manage and resolve assigned tickets      |

Administrator and technician accounts require the appropriate role to be configured in their Firestore user profiles.

## Security Considerations

The application uses Firebase Authentication and Firestore Security Rules to control access to application data.

Audit log creation is restricted to authenticated users, while audit log reading is restricted to administrators. Client-side updates and deletions of audit records are prohibited by the configured rules.

**Note:** Audit events are submitted by the Android application. This implementation provides application-level audit logging but does not guarantee tamper-proof records against a modified client or privileged Firebase project access. A trusted backend would be required for stronger audit integrity.

## Project Status

The core authentication, ticket management, administrator and technician workflows, and audit logging features have been implemented.

Further improvements may include enhanced user identity management, additional audit log filtering, reporting and stronger backend-enforced security.

## Author

Developed as part of an Industrial Training (SIWES) software development project.

## License

This project is currently intended for educational and demonstration purposes.