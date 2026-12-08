# Testing Strategy

## Overview

The project uses JUnit 5 and Mockito for automated testing.

## Test Classes

### ProductServiceTest

Covers:
- Successful product creation
- Duplicate SKU handling
- Retrieving a product by ID
- Handling a product that does not exist
- Retrieving all products
- Searching products
- Updating a product
- Deleting a product

### CartServiceTest

Covers:
- Adding a new cart item
- Increasing quantity when adding an existing item
- Rejecting unavailable products
- Retrieving a cart
- Handling a missing cart
- Updating a cart item
- Handling a missing cart item during update
- Removing a cart item

### EcommerceBackendApplicationTests

- Verifies that the Spring application context loads successfully.

## Running Tests

Run the complete test suite from the project root:

    ./mvnw clean test

## Latest Test Results

The latest verified test execution reported:

- Tests run: 17
- Failures: 0
- Errors: 0
- Skipped: 0
- Build result: SUCCESS

## Test Configuration

Test-specific configuration is maintained in
`src/test/resources/application.properties`.

The automated tests use the configured test database environment,
separate from the main PostgreSQL application configuration.

## Scope

The current automated suite covers product and cart service logic
and application context loading. It does not claim comprehensive
controller, security, payment, inventory, or end-to-end integration
test coverage.
