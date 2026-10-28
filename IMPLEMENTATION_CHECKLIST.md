# Implementation checklist

The package structure now includes controllers, services, repositories and a small static API-explorer page. The CRUD layer is a scaffold only; check the examination paper for exact paths, messages, queries and business rules.

- [ ] Confirm CRUD endpoint paths, validation, HTTP statuses and exact messages match the paper.
- [ ] Add all required **derived-query** methods to the repositories; do not replace them with `@Query` when the paper requires a derived query.
- [ ] Add and test all required **JPQL queries** using `@Query`.
- [ ] Implement safe trip creation and allowed trip-status transitions.
- [ ] Implement required driver-route association and driver-bus change rules.
- [ ] Implement fare-receipt rules, including arrived-trip validation and trip-delete protection.
- [ ] Implement trip-status counts and the required bulk cancellation update.
- [ ] Add required reports, optional dashboard and pageable endpoints only when core requirements work.
- [ ] Enter seed data through your own API endpoints if that is required by the paper.
- [ ] Test normal and error cases in Postman; export your own Postman collection.
- [ ] Commit your work in small steps and be able to explain each class and method.
