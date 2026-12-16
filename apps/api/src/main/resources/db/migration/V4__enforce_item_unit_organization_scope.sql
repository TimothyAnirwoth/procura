ALTER TABLE units_of_measure
    ADD CONSTRAINT uq_units_organization_id UNIQUE (organization_id, id);

ALTER TABLE items
    DROP CONSTRAINT fk_items_unit;

ALTER TABLE items
    ADD CONSTRAINT fk_items_unit_same_organization
    FOREIGN KEY (organization_id, unit_of_measure_id)
    REFERENCES units_of_measure (organization_id, id);
