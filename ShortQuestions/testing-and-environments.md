# Testing and Environment Concepts

## Testing Related

1. **Unit Testing**
   - Tests one small piece of code in isolation, such as a function or class method.
   - Example: test `add(a, b)` returns `5` for `2 + 3`.

2. **Functional Testing**
   - Tests whether a feature works according to business requirements.
   - Example: verify a login form accepts valid credentials and rejects invalid ones.

3. **Integration Testing**
   - Tests whether multiple modules or services work together correctly.
   - Example: verify the order service can call the payment service and save the order.

4. **Regression Testing**
   - Re-runs tests after a change to make sure old features still work.
   - Example: after fixing checkout, re-test login, cart, and payment flows.

5. **Smoke Testing**
   - A quick basic check to see whether the build is stable enough for deeper testing.
   - Example: start the app, open the homepage, and confirm the main API responds.

6. **Performance Testing**
   - Measures speed, responsiveness, and resource usage under expected load.
   - Example: check the API can respond within 200 ms for 1,000 normal users.

7. **Stress Testing**
   - Pushes the system beyond normal limits to see when and how it fails.
   - Example: send 20,000 requests per second and observe crashes or bottlenecks.

8. **A/B Testing**
   - Compares two versions to see which performs better with real users.
   - Example: show 50% of users a green "Buy" button and 50% a blue one, then compare conversion rates.

9. **End-to-End Testing**
   - Tests a full user workflow across the entire system from start to finish.
   - Example: sign up, log in, add item to cart, pay, and receive confirmation.

10. **User Acceptance Testing**
   - Done by business users or clients to confirm the system meets their needs before release.
   - Example: the product owner checks that the invoice export matches the required format.

## Quick Comparison

- **Unit vs Integration vs End-to-End**
  - Unit: one method in isolation.
  - Integration: several components working together.
  - End-to-End: the complete real workflow across the whole app.

- **Smoke vs Regression**
  - Smoke: a fast "is this build usable?" check.
  - Regression: broader retesting to ensure nothing broke after a change.

- **Performance vs Stress**
  - Performance: behavior under normal or expected load.
  - Stress: behavior under extreme or unexpected load.

- **Functional Testing vs UAT**
  - Functional: checks the feature against the spec.
  - UAT: checks the feature against what the user actually needs.

- **A/B Testing vs Other Testing**
  - A/B testing is not mainly about correctness; it is about choosing the better business outcome between two variants.

## Environment Related

1. **Development**
   - Used by developers to build and debug code.
   - Example: running the app locally with mock data and debug logs.

2. **QA (Quality Assurance)**
   - Used for formal testing by QA engineers.
   - Example: testers verify bug fixes and run test cases on a stable test build.

3. **Pre-prod / Staging**
   - A production-like environment used for final validation before release.
   - Example: confirm the new payment flow works with real integrations but test data.

4. **Production**
   - The live environment used by real users.
   - Example: customers browse the website and place actual orders here.

## Environment Comparison

- **Development** is for building and debugging.
- **QA** is for verifying correctness.
- **Staging** is for release rehearsal and final checks.
- **Production** is for real users and real business traffic.
