# Procura — Product Requirements

## 1. Product summary

Procura is a multi-organization procurement and inventory management platform. It coordinates purchasing from internal demand through approvals and supplier ordering to goods receipt and inventory updates.

The first release is a focused operational system, not a complete ERP or accounting package.

## 2. Problem

Organizations can struggle with fragmented purchase requests, unclear approval responsibility, limited supplier visibility, disconnected purchase orders, inaccurate stock records, and weak auditability.

Procura aims to provide one controlled workflow and a reliable record of procurement and stock activity.

## 3. Target users

- Small and medium-sized organizations with formal purchasing processes.
- Departments that request goods or services.
- Procurement teams that source and order items.
- Warehouse teams that receive and issue stock.
- Managers and finance staff who review spending.
- Auditors who need traceable records.

## 4. Product objectives

1. Digitize requisition submission and review.
2. Make approval responsibility and status visible.
3. Maintain supplier and purchase-order records.
4. Record goods received against purchase orders.
5. Maintain stock balances through traceable movements.
6. Restrict access by organization, role, and business permission.
7. Provide an audit trail for significant actions.

## 5. Scope

### MVP

- Authentication and organization membership.
- Organization and department administration.
- Role-based permissions.
- Supplier directory.
- Item catalogue and units of measure.
- Warehouse setup.
- Purchase requisition creation, submission, approval, and rejection.
- Purchase order creation from approved requisitions.
- Goods receipt against purchase orders.
- Inventory balances and stock movement history.
- Basic dashboard and operational reports.
- Audit events for important state changes.

### Later releases

- Configurable multi-step approval policies.
- Request for quotation and supplier bid comparison.
- Budget allocation and commitment tracking.
- Returns, transfers, stock counts, and adjustments with approval.
- Invoice matching and external accounting integrations.
- Notifications and reminders.
- Advanced analytics and export scheduling.
- Barcode support and mobile warehouse workflows.

### Explicitly out of scope for the MVP

- Full accounting ledger and payment processing.
- Payroll and human resource management.
- Manufacturing and production planning.
- Public supplier marketplace.
- Microservices deployment.

## 6. Roles and responsibilities

| Role | Main responsibilities |
|---|---|
| Platform Administrator | Platform operations and support |
| Organization Administrator | Organization profile, members, roles, departments, warehouses |
| Procurement Officer | Supplier and catalogue administration, requisitions, purchase orders |
| Department Manager | Review requests and approve or reject within assigned authority |
| Storekeeper | Receive goods and perform permitted stock operations |
| Finance Officer | Review purchasing expenditure and financial information |
| Auditor | Read permitted records and audit history |

A user may hold more than one role where the organization permits it. Role assignment must not bypass separation-of-duties rules for sensitive workflows.

## 7. Functional requirements

### Identity and organization

- Users can authenticate securely.
- A user can belong to one or more organizations.
- A request is executed within an explicit active organization context.
- Organization administrators can invite, deactivate, and assign roles to members.
- Organization-owned data is isolated from other organizations.

### Departments, warehouses, and catalogue

- Administrators can create and manage departments and warehouses.
- Authorized users can maintain an item catalogue with SKU, description, unit of measure, and active status.
- Items and warehouses are organization-scoped.
- Inventory is tracked per item and warehouse.

### Suppliers

- Authorized procurement users can create, view, update, and deactivate suppliers.
- Supplier records include business name, contact details, address, and status.
- Supplier references are unique within an organization where required.
- Historical purchase orders retain their supplier reference even if a supplier is later deactivated.

### Purchase requisitions

- Authorized users can create a draft requisition for a department.
- A requisition contains one or more requested line items, quantities, descriptions, and justification.
- Draft requisitions can be edited by permitted users.
- A requisition can be submitted for approval.
- Submitted requisitions cannot be silently edited; changes require a defined return or revision process.
- Requisitions have explicit states and retain a history of decisions.

### Approvals

- Only an authorized approver can approve or reject a request.
- Approval decisions include actor, timestamp, decision, and optional comment.
- The requester cannot approve their own request when separation of duties applies.
- Rejected requests cannot be converted into purchase orders.
- The MVP may use a simple department-manager approval policy; configurable approval chains are a later capability.

### Purchase orders

- Procurement users can create a purchase order from an approved requisition.
- A purchase order identifies its supplier, line items, quantities, prices, currency, and delivery details.
- Issuing an order is an explicit authorized state transition.
- Issued orders are not freely editable; amendments must be represented explicitly.
- Order status and outstanding quantities are visible.

### Goods receiving and inventory

- Storekeepers can record a receipt against an issued purchase order.
- Received quantities cannot exceed outstanding quantities unless an authorized exception policy is introduced.
- Accepted and rejected quantities are recorded separately.
- Inventory increases only when accepted quantities are posted.
- Every stock change creates an immutable stock movement record.
- Stock balances are updated transactionally with stock movements.
- The system prevents invalid negative stock unless a future policy explicitly allows it.

### Audit and reporting

- Important actions record actor, organization, timestamp, action, entity reference, and relevant change metadata.
- Users can only view audit data permitted by their organization role.
- Reports include requisition status, purchase-order status, supplier activity, and stock balances.
- Dashboard figures must be derived from persisted business records.

## 8. Core business rules

1. Every organization-owned record belongs to exactly one organization.
2. A user must be an active member of the selected organization to access its data.
3. A requisition must be approved before it can become a purchase order.
4. Approval decisions must be made by authorized users.
5. A purchase order must reference an active supplier at issuance.
6. Goods receipts must reference a valid purchase order and its lines.
7. Only accepted received quantities increase available inventory.
8. Inventory balance changes must have corresponding stock movement records.
9. Important workflow transitions must be auditable.
10. Monetary calculations use decimal precision, never floating-point arithmetic.
11. API clients cannot choose their own trusted organization identity or privileged actor identity.
12. Concurrent operations must not produce duplicate approvals, over-receipts, or inconsistent stock balances.

## 9. Non-functional requirements

### Security

- Passwords are stored using a strong adaptive password hash.
- Authentication and authorization are enforced server-side.
- Organization isolation is tested at API and persistence boundaries.
- Sensitive configuration and secrets are not committed to source control.
- Input validation, safe error handling, and secure HTTP defaults are applied.
- Audit records cannot be edited through ordinary application APIs.

### Reliability and integrity

- Multi-record business operations use database transactions.
- Database constraints protect critical relationships and uniqueness.
- Critical workflows have automated tests.
- Migrations are version-controlled and repeatable.

### Maintainability

- Backend modules have clear ownership and dependency boundaries.
- API contracts are documented.
- Frontend features are organized by business capability.
- Code is formatted, linted, and tested in CI.

### Usability and accessibility

- Responsive layouts support desktop and tablet workflows.
- Forms provide clear validation and error messages.
- Statuses and actions are understandable without relying on color alone.
- Keyboard navigation and semantic controls are supported.

### Observability

- Application logs include correlation identifiers.
- Health and readiness endpoints distinguish process health from database availability.
- Important operational failures are diagnosable without exposing secrets or personal data.

## 10. MVP acceptance criteria

The MVP is considered functionally complete when a test organization can:

1. Create departments, warehouses, users, and role assignments.
2. Register a supplier and catalogue items.
3. Submit a department purchase requisition.
4. Approve or reject it as an authorized manager.
5. Create and issue a purchase order from an approved requisition.
6. Receive goods against that order.
7. See accepted quantities reflected in inventory and stock movement history.
8. Review the lifecycle and its audit events.
9. Demonstrate that a user from another organization cannot access these records.
10. Run the automated test suite and deploy the application using documented instructions.

## 11. Assumptions and open decisions

- Initial deployment is a single application environment serving multiple organizations.
- The MVP uses a shared PostgreSQL database with organization-scoped records.
- The first approval policy is intentionally simple and explicit.
- Multi-currency support will be represented in purchase-order data, with detailed exchange-rate handling deferred.
- Tax, budget enforcement, and invoice matching require further domain decisions before implementation.
