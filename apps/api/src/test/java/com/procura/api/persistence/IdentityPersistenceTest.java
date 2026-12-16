package com.procura.api.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import com.procura.api.identity.UserAccount;
import com.procura.api.identity.UserAccountRepository;
import com.procura.api.organization.Organization;
import com.procura.api.organization.OrganizationMembership;
import com.procura.api.organization.OrganizationMembershipRepository;
import com.procura.api.organization.OrganizationRepository;

@SpringBootTest
@Transactional
class IdentityPersistenceTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private OrganizationMembershipRepository membershipRepository;

    @Test
    void flywaySeedsDefaultOrganizationRolesAndPermissions() {
        Integer roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM roles", Integer.class);
        Integer permissionCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM permissions", Integer.class);

        assertThat(roleCount).isEqualTo(7);
        assertThat(permissionCount).isEqualTo(15);
    }

    @Test
    void persistsOrganizationUserAndMembership() {
        Organization organization = organizationRepository.save(
                new Organization("Procura Demo Ltd", "PROCURA-DEMO"));
        UserAccount user = userAccountRepository.save(
                new UserAccount("admin@example.test", "test-only-password-hash"));

        OrganizationMembership membership = membershipRepository.save(
                new OrganizationMembership(organization, user));

        assertThat(organization.getId()).isNotNull();
        assertThat(user.getId()).isNotNull();
        assertThat(membership.getId()).isNotNull();
        assertThat(membershipRepository.findByOrganizationIdAndUserId(
                organization.getId(), user.getId())).isPresent();
    }
}
