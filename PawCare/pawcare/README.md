# PawCare

Veterinary clinic web system (ReactJS, Spring Boot, Firebase Cloud Firestore).

## Requirements
Java 17 or later, Maven 3.9+, Node.js 20.19+ or 22.12+, a Firebase project.

## Firebase setup
1. In the Firebase console, create a project.
2. Build > Firestore Database > Create database.
3. Project settings > Service accounts > Generate new private key.
4. Save the file as `backend/serviceAccountKey.json`. It is git-ignored. Never commit it.

## Run the backend (PowerShell)
    cd backend
    $env:TOKEN_SECRET="replace-with-any-random-text-of-32-or-more-characters"
    $env:ADMIN_EMAIL="admin@pawcare.test"
    $env:ADMIN_PASSWORD="Admin1234"
    mvn spring-boot:run

On macOS or Linux, use `export NAME="value"` instead of `$env:NAME="value"`.
The first start creates the admin account and three sample services.

## Run the frontend (second terminal)
    cd frontend
    npm install
    npm run dev

Open http://localhost:5173

## First-time flow
1. Log in as the admin. Users > create a VET account.
2. Working hours > choose the vet and add hours.
3. Log out, register a pet owner, add a pet, then book under Appointments.

## Tests
    cd backend
    mvn test

## Booking rules
- Slots start every 30 minutes, inside the vet's hours, up to 90 days ahead.
- A vet cannot have overlapping appointments.
- Owners can reschedule or cancel only 24 hours or more before the start. The admin can at any time.
- The admin marks started appointments completed or no-show, and can delete cancelled ones.

## Not yet implemented
Online deposit payment (owner bookings are confirmed immediately), SMS reminders, medical records,
pet photo upload, revenue reports, admin editing of user details, temporary passwords,
schedule-change conflict warnings.
