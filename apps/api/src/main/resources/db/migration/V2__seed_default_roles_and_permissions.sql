INSERT INTO roles (id, code, name, scope) VALUES
    (gen_random_uuid(), 'PLATFORM_ADMIN', 'Platform Administrator', 'PLATFORM'),
    (gen_random_uuid(), 'ORG_ADMIN', 'Organization Administrator', 'ORGANIZATION'),
    (gen_random_uuid(), 'PROCUREMENT_OFFICER', 'Procurement Officer', 'ORGANIZATION'),
    (gen_random_uuid(), 'DEPARTMENT_MANAGER', 'Department Manager', 'ORGANIZATION'),
    (gen_random_uuid(), 'STOREKEEPER', 'Storekeeper', 'ORGANIZATION'),
    (gen_random_uuid(), 'FINANCE_OFFICER', 'Finance Officer', 'ORGANIZATION'),
    (gen_random_uuid(), 'AUDITOR', 'Auditor', 'ORGANIZATION');

INSERT INTO permissions (id, code, description) VALUES
    (gen_random_uuid(), 'platform.manage', 'Manage platform-level operations'),
    (gen_random_uuid(), 'organization.manage', 'Manage organization settings'),
    (gen_random_uuid(), 'membership.manage', 'Manage organization memberships and roles'),
    (gen_random_uuid(), 'supplier.manage', 'Create and maintain supplier records'),
    (gen_random_uuid(), 'requisition.create', 'Create purchase requisitions'),
    (gen_random_uuid(), 'requisition.read', 'View purchase requisitions'),
    (gen_random_uuid(), 'requisition.submit', 'Submit purchase requisitions'),
    (gen_random_uuid(), 'requisition.approve', 'Approve or reject purchase requisitions'),
    (gen_random_uuid(), 'purchase_order.manage', 'Create and issue purchase orders'),
    (gen_random_uuid(), 'purchase_order.read', 'View purchase orders'),
    (gen_random_uuid(), 'goods_receipt.record', 'Record goods received against purchase orders'),
    (gen_random_uuid(), 'inventory.read', 'View inventory and stock movements'),
    (gen_random_uuid(), 'inventory.adjust', 'Record authorized stock adjustments'),
    (gen_random_uuid(), 'audit.read', 'View permitted audit history'),
    (gen_random_uuid(), 'reports.read', 'View operational and financial reports');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE
    (r.code = 'PLATFORM_ADMIN' AND p.code = 'platform.manage')
    OR (r.code = 'ORG_ADMIN' AND p.code IN (
        'organization.manage', 'membership.manage', 'supplier.manage',
        'requisition.create', 'requisition.read', 'requisition.submit',
        'requisition.approve', 'purchase_order.manage', 'purchase_order.read',
        'goods_receipt.record', 'inventory.read', 'inventory.adjust',
        'audit.read', 'reports.read'
    ))
    OR (r.code = 'PROCUREMENT_OFFICER' AND p.code IN (
        'supplier.manage', 'requisition.read', 'purchase_order.manage', 'purchase_order.read'
    ))
    OR (r.code = 'DEPARTMENT_MANAGER' AND p.code IN (
        'requisition.read', 'requisition.approve'
    ))
    OR (r.code = 'STOREKEEPER' AND p.code IN (
        'goods_receipt.record', 'inventory.read'
    ))
    OR (r.code = 'FINANCE_OFFICER' AND p.code IN (
        'purchase_order.read', 'reports.read'
    ))
    OR (r.code = 'AUDITOR' AND p.code IN (
        'requisition.read', 'purchase_order.read', 'inventory.read', 'audit.read', 'reports.read'
    ));
