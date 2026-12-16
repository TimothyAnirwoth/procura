CREATE TABLE departments (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(40) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_departments_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uq_departments_organization_code UNIQUE (organization_id, code)
);
CREATE INDEX ix_departments_organization_active ON departments (organization_id, active);

CREATE TABLE warehouses (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    name VARCHAR(120) NOT NULL,
    code VARCHAR(40) NOT NULL,
    location VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_warehouses_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uq_warehouses_organization_code UNIQUE (organization_id, code)
);
CREATE INDEX ix_warehouses_organization_active ON warehouses (organization_id, active);

CREATE TABLE units_of_measure (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    name VARCHAR(80) NOT NULL,
    symbol VARCHAR(16) NOT NULL,
    CONSTRAINT fk_units_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uq_units_organization_symbol UNIQUE (organization_id, symbol)
);

CREATE TABLE items (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    sku VARCHAR(60) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    unit_of_measure_id UUID NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_items_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT fk_items_unit FOREIGN KEY (unit_of_measure_id) REFERENCES units_of_measure (id),
    CONSTRAINT uq_items_organization_sku UNIQUE (organization_id, sku)
);
CREATE INDEX ix_items_organization_active ON items (organization_id, active);
CREATE INDEX ix_items_organization_name ON items (organization_id, name);

CREATE TABLE suppliers (
    id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(160) NOT NULL,
    contact_name VARCHAR(120),
    email VARCHAR(254),
    phone VARCHAR(40),
    address VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_suppliers_organization FOREIGN KEY (organization_id) REFERENCES organizations (id),
    CONSTRAINT uq_suppliers_organization_code UNIQUE (organization_id, code),
    CONSTRAINT ck_suppliers_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED'))
);
CREATE INDEX ix_suppliers_organization_status ON suppliers (organization_id, status);
CREATE INDEX ix_suppliers_organization_name ON suppliers (organization_id, name);
