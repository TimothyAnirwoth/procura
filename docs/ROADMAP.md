# Procura — Development Roadmap

Milestones are sequential. Each milestone has an explicit completion gate; do not mark work complete solely because code has been written.

## M1 — Product and architecture foundation
- [x] Define product scope and MVP requirements.
- [x] Define roles and primary workflows.
- [x] Choose modular monolith architecture.
- [x] Document multi-tenancy and security principles.
- [x] Define conceptual domain model.
- [ ] Review repository and documentation baseline.

**Exit gate:** Requirements, architecture, domain model, and roadmap are coherent and committed.

## M2 — Backend foundation
- [ ] Pin Java and Spring Boot versions.
- [ ] Generate Maven Spring Boot application.
- [ ] Establish package/module boundaries.
- [ ] Configure environment-based application settings.
- [ ] Add PostgreSQL connectivity.
- [ ] Add Flyway baseline migration.
- [ ] Add request validation and consistent error handling.
- [ ] Add health and readiness endpoints.
- [ ] Add backend unit-test and integration-test foundations.

**Exit gate:** Application starts, connects to PostgreSQL, applies migrations, exposes health/readiness, and passes automated checks.

## M3 — Database and persistence model
- [ ] Model organization, user, membership, role, and permission.
- [ ] Model departments, warehouses, items, and suppliers.
- [ ] Model requisitions, approvals, and purchase orders.
- [ ] Model goods receipts, balances, and stock movements.
- [ ] Model audit events.
- [ ] Add constraints, indexes, and tenant-consistent relationships.
- [ ] Test migrations against PostgreSQL.

**Exit gate:** Schema is reproducible and persistence integration tests pass.

## M4 — Authentication and authorization
- [ ] Implement authentication.
- [ ] Implement organization membership resolution.
- [ ] Implement organization-scoped access.
- [ ] Implement roles and permissions.
- [ ] Add authorization tests for allowed and denied operations.
- [ ] Add cross-organization isolation tests.

**Exit gate:** Protected API operations enforce identity, membership, permissions, and tenant isolation.

## M5 — Organization administration
- [ ] Organization profile.
- [ ] Membership and role administration.
- [ ] Department management.
- [ ] Warehouse management.

**Exit gate:** Organization administrators can manage their organization without accessing another tenant.

## M6 — Supplier and catalogue management
- [ ] Supplier CRUD and activation lifecycle.
- [ ] Item catalogue and units of measure.
- [ ] Validation and search/filtering.
- [ ] Audit important changes.

**Exit gate:** Authorized users can manage supplier and catalogue records with validation and tenant isolation.

## M7 — Procurement workflows
- [ ] Create and edit draft requisitions.
- [ ] Submit requisitions.
- [ ] Approve/reject with separation-of-duties checks.
- [ ] Record decision history.
- [ ] Create and issue purchase orders from approved requisitions.
- [ ] Protect workflow transitions against concurrent requests.

**Exit gate:** A requisition can be traced through approval to an issued purchase order.

## M8 — Receiving and inventory
- [ ] Record goods receipts against purchase orders.
- [ ] Track accepted and rejected quantities.
- [ ] Post stock movements transactionally.
- [ ] Maintain inventory balances.
- [ ] Prevent over-receipt and invalid negative stock.
- [ ] Test concurrent receiving and stock operations.

**Exit gate:** Goods receipt updates stock correctly and leaves a traceable movement history.

## M9 — Angular frontend
- [ ] Generate Angular application and establish conventions.
- [ ] Add authentication and organization selection flows.
- [ ] Build application shell, navigation, and permission-aware UI.
- [ ] Build dashboards and data tables.
- [ ] Build supplier, catalogue, and organization screens.
- [ ] Build requisition, approval, and purchase-order workflows.
- [ ] Build receiving and inventory screens.
- [ ] Add responsive behavior and accessibility checks.

**Exit gate:** Users can complete the MVP workflows through the UI against the real API.

## M10 — Reporting and audit
- [ ] Audit history views and filters.
- [ ] Procurement status reports.
- [ ] Supplier activity summaries.
- [ ] Inventory summaries.
- [ ] Export and pagination behavior.

**Exit gate:** Reports reconcile with persisted operational data and are permission-scoped.

## M11 — Verification and hardening
- [ ] Backend unit and integration coverage for critical workflows.
- [ ] Frontend unit/component tests.
- [ ] API contract and end-to-end workflow tests.
- [ ] Security and tenant-isolation review.
- [ ] Performance checks for key queries.
- [ ] CI quality gates.

**Exit gate:** Critical scenarios pass reproducibly in CI.

## M12 — Deployment and portfolio release
- [ ] Docker images and local Docker Compose.
- [ ] CI build and test workflows.
- [ ] Deployment configuration and secrets guidance.
- [ ] Production health/readiness and logging.
- [ ] Screenshots and architecture diagrams.
- [ ] Complete setup and user documentation.
- [ ] Publish a portfolio case study with known limitations.

**Exit gate:** Another developer can run the application from the documentation and the deployed demo is verifiable.
