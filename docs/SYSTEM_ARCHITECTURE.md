# Procura — System Architecture

## 1. Architectural approach

Procura will begin as a modular monolith with a separate Angular web client and Spring Boot API.

The modular monolith is chosen to keep deployment and local development manageable while maintaining strong boundaries between business capabilities. Microservices are not an MVP requirement.

## 2. High-level components

```mermaid
flowchart TD
    U[Business users] --> WEB[Angular web application]
    WEB -->|HTTPS REST / JSON| API[Spring Boot API]
    API --> SEC[Authentication and authorization]
    API --> MOD[Application modules]
    MOD --> DB[(PostgreSQL)]
    MOD --> AUD[Audit event recording]
    AUD --> DB
```

### Frontend

Angular is responsible for:

- Routing and feature navigation.
- Forms, tables, filters, and dashboards.
- Client-side validation for usability.
- Authentication session handling.
- Displaying permissions-aware actions.
- Calling documented REST endpoints.

The frontend is not a security boundary. All access checks and business rules are repeated and enforced by the backend.

### Backend

Spring Boot is responsible for:

- REST API contracts and request validation.
- Authentication and authorization.
- Organization context resolution.
- Business workflows and domain invariants.
- Transaction management.
- Persistence and migrations.
- Audit event creation.
- Health, readiness, and operational logging.

### Database

PostgreSQL is the system of record. Foreign keys, unique constraints, check constraints, and transactions protect data integrity.

Flyway owns schema evolution. Hibernate schema auto-update will not be used in production.

## 3. Proposed backend modules

The exact package structure will be finalized during M2, but the intended capabilities are:

| Module | Responsibility |
|---|---|
| identity | Users, credentials, authentication |
| organization | Organizations, memberships, active organization context |
| access | Roles, permissions, authorization policies |
| structure | Departments and warehouses |
| catalogue | Items and units of measure |
| supplier | Supplier records |
| procurement | Requisitions and requisition lines |
| approval | Approval policies, decisions, workflow transitions |
| purchasing | Purchase orders and order lines |
| receiving | Goods receipts and receipt lines |
| inventory | Balances and stock movements |
| audit | Immutable application audit events |
| reporting | Read models and operational summaries |

Modules should expose application-level operations rather than allowing arbitrary cross-module repository access.

## 4. Multi-tenancy and organization isolation

The MVP uses a shared database and shared schema with an `organization_id` on organization-owned records.

Security requirements:

1. Resolve the authenticated user from the security context.
2. Resolve the active organization from a validated membership or organization-selection mechanism.
3. Verify the membership is active.
4. Scope every organization-owned read, update, and delete to that organization.
5. Derive organization identity on the server; never trust a client-supplied organization ID alone.
6. Ensure relationships cannot connect records belonging to different organizations.
7. Test cross-organization access attempts, including guessed identifiers.

Where practical, composite unique constraints and foreign keys will include organization identity to protect tenant consistency at the database level.

PostgreSQL row-level security may be evaluated as defense in depth, but it does not replace application authorization and transaction-safe tenant context.

## 5. Authentication and authorization

Spring Security will protect API endpoints.

- Authentication establishes the user identity.
- Organization membership establishes which organizations the user may access.
- Roles and permissions establish allowed operations.
- Business policies enforce contextual restrictions, such as who can approve a requisition.
- Sensitive actions are recorded in the audit module.

JWT or another stateless access-token mechanism will be selected and documented during the authentication milestone. Token storage and refresh behavior must be designed for browser security; tokens must not be placed in local storage by default without a documented threat assessment.

## 6. Transaction boundaries

Transactions are required for operations that change multiple related records.

Examples:

- Approving a requisition and recording its decision.
- Issuing a purchase order and reserving its reference number.
- Posting a goods receipt, stock movements, and inventory balance changes.
- Applying a stock adjustment and recording its reason.

Concurrency controls must protect against duplicate decisions, over-receipt, and lost inventory updates. The implementation may use optimistic locking, pessimistic row locks, unique constraints, or a combination chosen for each operation.

## 7. Inventory design principle

Stock movements are the traceable record of inventory changes. Balances are maintained as a query-friendly projection that is updated in the same database transaction as each movement.

A receipt must not increase inventory until the accepted quantity is confirmed and posted. Rejected quantities are recorded but do not increase available stock.

## 8. API conventions

- Version the API under a stable prefix such as `/api/v1`.
- Use resource-oriented URLs and appropriate HTTP methods.
- Validate request payloads and return consistent error responses.
- Use pagination for potentially large collections.
- Use stable identifiers rather than exposing database implementation details.
- Document endpoints with OpenAPI.
- Apply authorization to individual operations, not only broad URL groups.

## 9. Observability and operations

- Structured application logs.
- Correlation/request IDs.
- Health and readiness endpoints.
- Database connection and migration visibility.
- No secrets, passwords, or raw authentication tokens in logs.
- CI checks for formatting, compilation, unit tests, integration tests, and frontend lint/build.

## 10. Deployment shape

Initial deployment:

- Angular static frontend.
- Spring Boot API container.
- PostgreSQL database.
- Environment-based configuration and managed secrets.
- Reverse proxy or platform ingress providing HTTPS.

Docker Compose will support local development. Production deployment topology will be documented when the application is deployable.

## 11. Architecture decisions

| Decision | Choice | Reason |
|---|---|---|
| Backend architecture | Modular monolith | Clear boundaries without distributed-system overhead |
| Tenant model | Shared database/schema | Practical initial operating model |
| API style | REST/JSON | Straightforward Angular integration |
| Database | PostgreSQL | Strong relational integrity and transaction support |
| Schema migrations | Flyway | Explicit, versioned database changes |
| Inventory record | Movement ledger + balance | Traceability and efficient reads |
| Testing | Unit + PostgreSQL integration | Validate logic and real persistence behavior |

Architecture decisions will be revisited when actual product requirements justify a change.
