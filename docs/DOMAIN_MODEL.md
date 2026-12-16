# Procura — Domain Model

This document describes the initial conceptual model. Exact columns, enum values, indexes, and relationship mappings will be designed in M3 before implementation.

## 1. Identity and organization

### Organization
A customer organization using Procura.

Key concepts:
- Unique identifier
- Name and organization code
- Status
- Created and updated timestamps

### User
A person who can authenticate to Procura.

Key concepts:
- Unique identifier
- Email address
- Password hash / identity-provider reference
- Account status
- Created and updated timestamps

### Membership
Connects a user to an organization.

Key concepts:
- Organization
- User
- Membership status
- Assigned roles
- Joined and updated timestamps

A user can have memberships in multiple organizations. Organization access is always checked through an active membership.

### Role and Permission
Roles group permissions. Permissions describe allowed actions, such as creating requisitions, approving requests, issuing purchase orders, or posting receipts.

Role assignment is organization-scoped, except for explicitly defined platform-level administration.

## 2. Organization structure and catalogue

### Department
An organization-owned unit that submits and manages requests.

### Warehouse
A physical or logical location where stock is held.

### Item
An organization-owned catalogue item with SKU, name, description, unit of measure, and active status.

### Supplier
An organization-owned supplier record with contact and business details.

## 3. Procurement

### PurchaseRequisition
An internal request to purchase goods or services.

Potential attributes:
- Requisition number
- Organization and requesting department
- Requester
- Justification
- Status
- Submission and decision timestamps

### RequisitionLine
A requested item or service, quantity, description, and optional estimated unit cost.

### ApprovalDecision
A recorded approval or rejection by an authorized actor.

Potential attributes:
- Requisition reference
- Approver
- Decision
- Comment
- Decision timestamp

Approval decisions are historical records, not mutable status fields.

### PurchaseOrder
A formal order issued to a supplier.

Potential attributes:
- Order number
- Supplier
- Source requisition reference
- Currency
- Order date
- Delivery details
- Status
- Subtotal and total amounts

### PurchaseOrderLine
An ordered item or service with quantity, unit price, and received quantity tracking.

Amounts use decimal types and explicit currency codes.

## 4. Receiving and inventory

### GoodsReceipt
A receiving event against a purchase order.

Potential attributes:
- Receipt number
- Purchase order
- Receiving warehouse
- Received by
- Receipt date
- Status

### GoodsReceiptLine
Records ordered, received, accepted, and rejected quantities for an order line.

### InventoryBalance
The current quantity of an item at a warehouse.

Uniqueness: one balance per organization, warehouse, and item.

### StockMovement
An immutable record of a quantity change.

Potential attributes:
- Organization
- Warehouse
- Item
- Movement type
- Quantity delta
- Source reference
- Actor
- Timestamp
- Reason or notes

The balance update and stock movement insertion occur in one transaction.

## 5. Audit

### AuditEvent
Records significant business and security-relevant actions.

Potential attributes:
- Organization (where applicable)
- Actor
- Action
- Entity type and identifier
- Timestamp
- Correlation identifier
- Carefully scoped change metadata

Audit metadata must not contain passwords, tokens, or unnecessary sensitive personal information.

## 6. Relationships

```mermaid
erDiagram
    ORGANIZATION ||--o{ MEMBERSHIP : has
    USER ||--o{ MEMBERSHIP : joins
    ORGANIZATION ||--o{ DEPARTMENT : contains
    ORGANIZATION ||--o{ WAREHOUSE : operates
    ORGANIZATION ||--o{ SUPPLIER : registers
    ORGANIZATION ||--o{ ITEM : catalogs
    DEPARTMENT ||--o{ PURCHASE_REQUISITION : requests
    USER ||--o{ PURCHASE_REQUISITION : creates
    PURCHASE_REQUISITION ||--|{ REQUISITION_LINE : contains
    PURCHASE_REQUISITION ||--o{ APPROVAL_DECISION : receives
    SUPPLIER ||--o{ PURCHASE_ORDER : receives
    PURCHASE_REQUISITION ||--o{ PURCHASE_ORDER : fulfills
    PURCHASE_ORDER ||--|{ PURCHASE_ORDER_LINE : contains
    PURCHASE_ORDER ||--o{ GOODS_RECEIPT : receives
    GOODS_RECEIPT ||--|{ GOODS_RECEIPT_LINE : contains
    WAREHOUSE ||--o{ INVENTORY_BALANCE : stores
    ITEM ||--o{ INVENTORY_BALANCE : counted_as
    WAREHOUSE ||--o{ STOCK_MOVEMENT : records
    ITEM ||--o{ STOCK_MOVEMENT : moved
    ORGANIZATION ||--o{ AUDIT_EVENT : records
```

## 7. Important invariants

- Every tenant-owned entity belongs to one organization.
- Related tenant-owned entities must belong to the same organization.
- Requisition line quantities must be positive.
- Purchase order quantities and unit prices must be valid non-negative business values; ordered quantities must be positive.
- A purchase order must originate from an eligible approved requisition in the MVP.
- A receipt line must reference a line on the associated purchase order.
- Accepted and rejected quantities cannot exceed the received quantity.
- Cumulative accepted quantities cannot exceed ordered quantities unless an explicitly authorized exception is later introduced.
- Inventory balances cannot become negative under the default MVP policy.
- Stock movements are append-only through ordinary application operations.
- Workflow state changes must be performed through explicit application operations.

## 8. Statuses

Initial candidate states, to be finalized with workflow implementation:

- Requisition: DRAFT, SUBMITTED, APPROVED, REJECTED, CANCELLED.
- Purchase order: DRAFT, ISSUED, PARTIALLY_RECEIVED, RECEIVED, CANCELLED.
- Goods receipt: DRAFT, POSTED, VOIDED (voiding requires a controlled compensating process).
- Supplier and catalogue item: ACTIVE, INACTIVE.

Do not treat these candidate values as final database enums until transition rules are implemented and tested.
