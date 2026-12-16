# Procura

**Enterprise Procurement & Inventory Management Platform**

Procura is a portfolio-grade, multi-organization business application for managing procurement operations, supplier relationships, approval workflows, purchase orders, goods receiving, and inventory.

The project demonstrates enterprise application engineering with **Angular**, **Java / Spring Boot**, and **PostgreSQL**. It will begin as a modular monolith with clear domain boundaries rather than introducing premature microservices.

## Product goals

- Provide a controlled, traceable procurement lifecycle from requisition to goods receipt.
- Support departments, suppliers, warehouses, and stock movements.
- Enforce organization-level data isolation and role-based permissions.
- Model approval workflows and important business invariants in the backend.
- Maintain auditable records of sensitive business actions.
- Deliver a responsive, accessible web interface for operational users.

## Technology

| Area | Technology |
|---|---|
| Frontend | Angular + TypeScript |
| Backend | Java 21 + Spring Boot |
| API | REST / JSON |
| Database | PostgreSQL |
| Persistence | Spring Data JPA / Hibernate |
| Authentication and authorization | Spring Security |
| Database migrations | Flyway |
| Backend tests | JUnit 5, Testcontainers |
| Build | Maven |
| Local infrastructure | Docker Compose |
| CI | GitHub Actions |

Versions will be pinned when the application skeleton is generated so the frontend, backend, database, and CI environments remain reproducible.

## Initial user roles

- **Platform Administrator** — platform-level operational administration.
- **Organization Administrator** — manages organization settings and membership.
- **Procurement Officer** — manages suppliers, requisitions, and purchase orders.
- **Department Manager** — reviews and approves department requests.
- **Storekeeper** — records receipts and manages warehouse stock.
- **Finance Officer** — reviews financial controls and purchasing expenditure.
- **Auditor** — read-only access to permitted records and audit history.

Permissions will be enforced by the backend. Hiding a frontend control is not an authorization boundary.

## Core modules

1. Identity, organizations, and membership
2. Departments and warehouses
3. Supplier management
4. Purchase requisitions
5. Approval workflows
6. Purchase orders
7. Goods receiving
8. Inventory and stock movements
9. Audit history
10. Operational reporting

## Procurement lifecycle

1. A department member creates a purchase requisition.
2. The request is submitted for approval.
3. An authorized manager approves or rejects it.
4. Procurement converts an approved request into a purchase order.
5. Authorized staff record goods received against the order.
6. Accepted quantities are posted to warehouse inventory.
7. The system retains an audit trail of the actions and state changes.

The backend will validate each transition; clients cannot directly set privileged workflow states.

## Architecture

Procura starts as a **modular monolith**. The backend will separate business capabilities into modules with explicit responsibilities and controlled dependencies. A single deployable backend and relational database keep the first release manageable while preserving room to scale.

Multi-tenancy will use a shared database with organization-scoped records. Every organization-owned query and mutation must be scoped to the authenticated organization context. Cross-organization access must be denied by default and covered by integration tests.

See:
- [Product requirements](docs/PRODUCT_REQUIREMENTS.md)
- [System architecture](docs/SYSTEM_ARCHITECTURE.md)
- [Domain model](docs/DOMAIN_MODEL.md)
- [Development roadmap](docs/ROADMAP.md)

## Development status

**Current milestone: M3 — Database and persistence model**

The Spring Boot API foundation and initial identity/access persistence model are in place. Organization-scoped departments, warehouses, units of measure, catalogue items, suppliers, purchase requisitions, approval decisions, and purchase orders have been added through Flyway migrations. PostgreSQL integration tests cover tenant-scoped master data, cross-organization relationship constraints, and the requisition-to-order persistence structure. The latest CI run is pending verification.

## Intended repository layout

```text
procura/
├── apps/
│   ├── api/                 # Spring Boot application
│   └── web/                 # Angular application
├── docs/
│   ├── PRODUCT_REQUIREMENTS.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── DOMAIN_MODEL.md
│   └── ROADMAP.md
├── infra/                   # Local infrastructure and deployment assets
├── .github/
│   └── workflows/           # CI pipelines
├── .gitignore
└── README.md
```

The layout is a target structure; directories will be introduced as their corresponding milestones begin.

## Engineering principles

- Validate business rules at the application/domain boundary.
- Enforce authorization and tenant isolation on the server.
- Use database constraints and transactions to protect data integrity.
- Keep workflow transitions explicit and auditable.
- Test critical business rules and persistence behavior against PostgreSQL.
- Prefer maintainable modular design over premature distributed complexity.
- Document setup, decisions, and operational procedures.

## License

A license will be selected before public reuse or distribution.
