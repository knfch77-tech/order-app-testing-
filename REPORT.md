# Automated Testing Pipeline Report

## 1. Defect Detection and Fix

The first defect discovered was in the discount calculation
inside OrderService.java.

The system applied a 10% discount when the subtotal was
exactly 100, while the README specified that the discount
should only apply when the subtotal is greater than 100.

The defect was detected by the unit test:
checkout_shouldNotApplyDiscount_whenSubtotalIsExactly100

The issue was fixed by changing:

subtotal >= 100

to:

subtotal > 100

After the fix, all 11 unit tests passed successfully.

## 2. Fastest and Slowest Test Levels

The unit tests completed successfully with 11 passing tests.

The API tests completed successfully with 7 passing tests.

Actual execution times:

- Unit Testing: TODO seconds
- API Testing: TODO seconds

The fastest level was: TODO
The slowest level was: TODO

## 3. Pipeline Job Order

The pipeline runs Unit Tests before API Tests.

Unit Tests are executed first because they are faster
and test the business logic directly.

API Tests depend on the backend application being started
and verify the behavior of the REST endpoints.

Running API Tests before Unit Tests could waste execution
time if a basic business logic defect already exists.

The UI Testing job was not implemented in this project,
so no UI execution time or reversed three-job pipeline
comparison is available.

## 4. Changes Required for Pipeline Execution

The project was configured to run tests automatically
using GitHub Actions.

The workflow file is located at:

.github/workflows/ci.yml

The pipeline includes two jobs:

1. Unit Tests:
   - Sets up Java 25.
   - Runs Maven clean test inside the backend directory.

2. API Tests:
   - Depends on the Unit Tests job.
   - Sets up Java 25 and Node.js.
   - Starts the Spring Boot backend.
   - Waits for the backend to respond.
   - Installs dependencies using npm ci.
   - Runs Playwright API tests.

The tests use the configured backend URL:
http://localhost:8080

This allows the tests to execute automatically
in the GitHub Actions environment.

UI Tests and the UI job were not implemented.

## 5. Flaky or Unexpected Test Failure

During unit testing, the test:

checkout_shouldNotApplyDiscount_whenSubtotalIsExactly100

failed because the application returned a total of 90
instead of 100.

The cause was an incorrect comparison operator
in the discount calculation.

The original condition was:

subtotal >= 100

The correct condition is:

subtotal > 100

After correcting the condition, all 11 unit tests passed.

This was a genuine business logic defect rather than
a random or flaky test failure.

## 6. Test Execution Summary

Unit Testing:

- 11 tests passed.
- 0 failures.
- 0 errors.

API Testing:

- 7 tests passed.

Total:

- 18 successful tests.

UI Testing:

- Not implemented.

## 7. Continuous Integration Failure Test

A deliberate change was made to the API endpoint mapping
to verify that the CI pipeline detects failures.

The Unit Tests job passed, while the API Tests job failed
because the expected endpoint was no longer available.

The original endpoint was restored:

/api/orders

The changes were pushed again, and the GitHub Actions
pipeline completed successfully with both jobs passing.
