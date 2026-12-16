ALTER TABLE departments
    ADD CONSTRAINT uq_departments_organization_id UNIQUE (organization_id, id);
ALTER TABLE items
    ADD CONSTRAINT uq_items_organization_id UNIQUE (organization_id, id);
ALTER TABLE suppliers
    ADD CONSTRAINT uq_suppliers_organization_id UNIQUE (organization_id, id);

CREATE TABLE purchase_requisitions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    department_id UUID NOT NULL,
    requester_user_id UUID NOT NULL,
    requisition_number VARCHAR(50) NOT NULL,
    justification VARCHAR(2000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    submitted_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_requisitions_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_requisitions_department FOREIGN KEY (organization_id, department_id)
        REFERENCES departments (organization_id, id),
    CONSTRAINT fk_requisitions_requester FOREIGN KEY (requester_user_id) REFERENCES user_accounts (id),
    CONSTRAINT uq_requisitions_organization_number UNIQUE (organization_id, requisition_number),
    CONSTRAINT uq_requisitions_organization_id UNIQUE (organization_id, id),
    CONSTRAINT ck_requisitions_status CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED', 'CANCELLED'))
);
CREATE INDEX ix_requisitions_organization_status ON purchase_requisitions (organization_id, status);
CREATE INDEX ix_requisitions_department_created ON purchase_requisitions (organization_id, department_id, created_at DESC);

CREATE TABLE requisition_lines (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    requisition_id UUID NOT NULL,
    item_id UUID,
    description VARCHAR(500) NOT NULL,
    quantity NUMERIC(18, 3) NOT NULL,
    estimated_unit_cost NUMERIC(19, 4),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_requisition_lines_requisition FOREIGN KEY (organization_id, requisition_id)
        REFERENCES purchase_requisitions (organization_id, id) ON DELETE CASCADE,
    CONSTRAINT fk_requisition_lines_item FOREIGN KEY (organization_id, item_id)
        REFERENCES items (organization_id, id),
    CONSTRAINT ck_requisition_lines_quantity CHECK (quantity > 0),
    CONSTRAINT ck_requisition_lines_estimated_cost CHECK (estimated_unit_cost IS NULL OR estimated_unit_cost >= 0)
);
CREATE INDEX ix_requisition_lines_requisition ON requisition_lines (organization_id, requisition_id);

CREATE TABLE approval_decisions (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    requisition_id UUID NOT NULL,
    approver_user_id UUID NOT NULL,
    decision VARCHAR(20) NOT NULL,
    comment VARCHAR(1000),
    decided_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_approval_decisions_requisition FOREIGN KEY (organization_id, requisition_id)
        REFERENCES purchase_requisitions (organization_id, id),
    CONSTRAINT fk_approval_decisions_approver FOREIGN KEY (approver_user_id) REFERENCES user_accounts (id),
    CONSTRAINT ck_approval_decisions_decision CHECK (decision IN ('APPROVED', 'REJECTED'))
);
CREATE INDEX ix_approval_decisions_requisition_time ON approval_decisions (organization_id, requisition_id, decided_at);

CREATE TABLE purchase_orders (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    requisition_id UUID NOT NULL,
    supplier_id UUID NOT NULL,
    purchase_order_number VARCHAR(50) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    order_date DATE,
    delivery_address VARCHAR(500),
    notes VARCHAR(2000),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchase_orders_requisition FOREIGN KEY (organization_id, requisition_id)
        REFERENCES purchase_requisitions (organization_id, id),
    CONSTRAINT fk_purchase_orders_supplier FOREIGN KEY (organization_id, supplier_id)
        REFERENCES suppliers (organization_id, id),
    CONSTRAINT uq_purchase_orders_organization_number UNIQUE (organization_id, purchase_order_number),
    CONSTRAINT uq_purchase_orders_requisition UNIQUE (organization_id, requisition_id),
    CONSTRAINT uq_purchase_orders_organization_id UNIQUE (organization_id, id),
    CONSTRAINT ck_purchase_orders_currency CHECK (currency_code ~ '^[A-Z]{3}$'),
    CONSTRAINT ck_purchase_orders_status CHECK (status IN ('DRAFT', 'ISSUED', 'PARTIALLY_RECEIVED', 'RECEIVED', 'CANCELLED'))
);
CREATE INDEX ix_purchase_orders_organization_status ON purchase_orders (organization_id, status);
CREATE INDEX ix_purchase_orders_supplier ON purchase_orders (organization_id, supplier_id);

CREATE TABLE purchase_order_lines (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    purchase_order_id UUID NOT NULL,
    item_id UUID,
    description VARCHAR(500) NOT NULL,
    quantity NUMERIC(18, 3) NOT NULL,
    unit_price NUMERIC(19, 4) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_purchase_order_lines_order FOREIGN KEY (organization_id, purchase_order_id)
        REFERENCES purchase_orders (organization_id, id) ON DELETE CASCADE,
    CONSTRAINT fk_purchase_order_lines_item FOREIGN KEY (organization_id, item_id)
        REFERENCES items (organization_id, id),
    CONSTRAINT ck_purchase_order_lines_quantity CHECK (quantity > 0),
    CONSTRAINT ck_purchase_order_lines_unit_price CHECK (unit_price >= 0)
);
CREATE INDEX ix_purchase_order_lines_order ON purchase_order_lines (organization_id, purchase_order_id);
