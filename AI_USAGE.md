# AI Usage Disclosure

In accordance with the course AI policy, this document records how AI assistance was used during development:

- **Architecture & Scaffolding:** Used Gemini to structure the layered Jakarta EE 11 architecture (Entities, JPQL Repositories, Stateless/Singleton/SessionScoped Services, Filters, Servlets, JSPs, and JAX-RS DTOs).
- **Hard Part & Concurrency:** Used AI to review half-open date interval overlap logic, `PESSIMISTIC_WRITE` room locking, and the automated post-checkout housekeeping state machine.
- **Debugging & Testing:** Used an AI coding agent to resolve Java 27 ByteBuddy/Mockito test flags and Hibernate 6 standalone H2 test dependencies so `mvn test` passes cleanly.
- **Verification:** All generated code was manually reviewed, assembled, tested via JUnit 5/H2 integration tests, and verified end-to-end on WildFly.