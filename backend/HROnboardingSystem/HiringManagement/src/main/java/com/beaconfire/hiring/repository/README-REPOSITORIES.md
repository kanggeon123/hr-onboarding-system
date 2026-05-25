# Repository layer

This version is fully MongoDB-backed. The repository interfaces extend `MongoRepository`, not `JpaRepository`.

- `OnboardingApplicationRepository` reads/writes employee onboarding application data from the MongoDB `Employee` collection.
- `RegistrationTokenRepository` reads/writes HR registration tokens from the MongoDB `RegistrationToken` collection.

Spring Data MongoDB generates the implementation classes at runtime, the same way Spring Data JPA generated SQL repository implementations before.
