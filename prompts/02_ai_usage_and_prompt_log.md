# AI Usage and Prompt Documentation
## Event Ticket Booking System

## 1. Introduction

During the development of the Event Ticket Booking System, I used ChatGPT as an AI-assisted development tool to support my learning, problem-solving, implementation, and debugging process.

My primary purpose in using AI was to understand technical concepts, explore implementation approaches, identify errors, improve code quality, and learn how different components of a full-stack application work together.

AI assistance was used as a development companion. I reviewed the suggestions, integrated relevant changes into my project, and verified functionality through testing and application execution.

## 2. Areas Where AI Was Used

### 2.1 Backend Development

AI assistance was used to understand and implement different backend components using Java and Spring Boot.

Areas included:
- Designing RESTful APIs.
- Understanding Controller, Service, and Repository layers.
- Creating and managing JPA entities.
- Establishing relationships between entities.
- Implementing CRUD operations.
- Understanding request and response handling.
- Implementing DTOs for structured API responses.
- Applying validation and business rules.

### 2.2 Authentication and Authorization

AI helped me understand Spring Security and JWT-based authentication.

Topics included:
- User registration and login.
- Password encryption using BCrypt.
- JWT generation and validation.
- JWT authentication filters.
- Spring Security configuration.
- Role-based access control.
- Restricting administrative operations to ADMIN users.

### 2.3 Event Management

AI assistance was used while developing event management functionality.

Features discussed included:
- Creating events.
- Updating event information.
- Deleting events safely.
- Retrieving event details.
- Searching events by name and category.
- Filtering events using different criteria.
- Validating event dates, ticket prices, and available seats.

### 2.4 Booking Management

AI helped me understand the booking workflow and related business logic.

Topics included:
- Booking tickets for an event.
- Checking ticket availability.
- Preventing bookings when seats are insufficient.
- Calculating booking amounts.
- Maintaining booking information.
- Viewing personal booking history.
- Cancelling bookings.
- Restoring available seats after cancellation.
- Preventing unauthorized booking cancellation.
- Displaying booking information to administrators.

### 2.5 Exception Handling

AI assistance was used to improve application error handling.

This included:
- Understanding Java exceptions.
- Implementing centralized exception handling.
- Returning appropriate HTTP status codes.
- Providing meaningful error messages.
- Handling invalid requests and business rule violations.

### 2.6 Testing and Test-Driven Development

AI helped me understand and apply the Test-Driven Development approach.

The workflow followed for applicable backend features was:

**RED**
- Write a test before implementing the feature.
- Run the test and verify that it fails for the expected reason.
- Commit the failing test separately.

**GREEN**
- Implement the minimum code required to pass the test.
- Run the relevant tests.
- Commit the implementation separately.

**REFACTOR**
- Improve the code structure without changing its behavior.
- Run the tests again.
- Commit the refactoring separately.

JUnit and Mockito were used for backend testing.

The actual Git history and test results provide evidence of the stages completed for individual features. Additional tests written after implementation are treated as verification tests rather than genuine RED-stage tests.

### 2.7 Frontend Development

AI assistance was also used to understand and improve the React frontend.

Areas included:
- React components and state management.
- API integration.
- Login and registration flows.
- Event discovery and filtering.
- Ticket booking functionality.
- Booking history.
- Administrative functionality.
- Loading and success/error messages.
- Responsive design and user experience.

## 3. Representative AI Prompts

The following examples represent the types of prompts used during development.

### Prompt 1: Backend Feature Implementation

"Help me implement this feature in my existing Spring Boot project. First explain the required changes and the files involved. Preserve my existing project structure and guide me step by step."

### Prompt 2: Test-Driven Development

"Help me implement this feature using the RED, GREEN, and REFACTOR approach. First write a failing test, then implement the minimum code to pass it, and finally refactor the implementation. Keep the stages in separate Git commits."

### Prompt 3: Debugging

"I am getting this error in my Spring Boot application. Analyze the error and the code I provide, explain the reason in simple terms, and suggest the smallest appropriate fix."

### Prompt 4: Spring Security

"Explain how JWT authentication works in Spring Security and help me configure registration, login, password encryption, and role-based authorization in my existing project."

### Prompt 5: API Testing

"Review this REST API and suggest test cases for successful requests, invalid input, unauthorized access, and business rule violations."

### Prompt 6: Booking Business Logic

"Help me implement ticket booking and cancellation while maintaining correct seat availability, booking totals, ownership validation, and booking status."

### Prompt 7: Frontend Improvements

"Review my existing React code and suggest improvements to the UI and user experience. Preserve existing functionality and API integration. Guide me through the changes step by step."

### Prompt 8: Code Review

"Review this code for readability, maintainability, validation, error handling, and possible edge cases. Explain the improvements before suggesting changes."

## 4. Developer Responsibilities

Although AI assistance was used during development, I remained responsible for the project and its implementation.

My responsibilities included:

- Understanding the suggested solutions before applying them.
- Integrating code into the existing project.
- Running the application and checking its behavior.
- Executing unit and controller tests.
- Debugging errors and resolving implementation issues.
- Reviewing AI suggestions and modifying them when necessary.
- Maintaining the project structure.
- Managing Git commits and version control.
- Ensuring that the implemented features matched the project requirements.

AI suggestions were not considered correct automatically. They were reviewed and verified wherever applicable.

## 5. Git and Version Control

Git was used to maintain the development history.

Descriptive commits were created to track feature implementation, test additions, and code improvements.

For applicable backend features, separate commits were maintained for RED, GREEN, and REFACTOR stages.

AI-assisted commits also included a co-author trailer where appropriate.

## 6. Limitations of AI Assistance

AI-generated suggestions may contain errors, overlook edge cases, or require modifications to work with the existing project structure and framework versions.

Therefore, I treated AI as a supporting tool rather than an authority.

The final implementation was evaluated through code review, test execution, and application-level verification.

## 7. Conclusion

Using AI assistance helped me improve my understanding of full-stack application development, Spring Boot, Spring Security, REST APIs, React, testing, debugging, and software engineering practices.

The development process also helped me learn how to evaluate AI-generated suggestions, identify mistakes, and take responsibility for the final implementation.

**AI was used to support my learning and development process, while the final code, integration, testing, and project decisions remained my responsibility.**