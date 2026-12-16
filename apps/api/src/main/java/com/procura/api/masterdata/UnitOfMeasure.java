package com.procura.api.masterdata;

import java.util.UUID;
import com.procura.api.organization.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "units_of_measure", uniqueConstraints = @UniqueConstraint(
        name = "uq_units_organization_symbol", columnNames = {"organization_id", "symbol"}))
public class UnitOfMeasure {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, length = 16)
    private String symbol;

    protected UnitOfMeasure() {}
    public UnitOfMeasure(Organization organization, String name, String symbol) {
        this.organization = organization;
        this.name = name;
        this.symbol = symbol;
    }
    public UUID getId() { return id; }
    public Organization getOrganization() { return organization; }
    public String getName() { return name; }
    public String getSymbol() { return symbol; }
}
