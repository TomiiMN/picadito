package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.jdbc.core.JdbcTemplate;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ClubSearchRepositoryTest {

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private CourtRepository courtRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long ownerId;

    @BeforeEach
    void createOwner() {
        jdbcTemplate.update("""
                INSERT INTO users (email, password_hash, full_name, role, owner_status)
                VALUES ('search-owner@test.com', 'hash', 'Search Owner', 'OWNER', 'APPROVED')
                """);
        ownerId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = 'search-owner@test.com'", Long.class);
    }

    private Club club(String name, String city) {
        return clubRepository.save(new Club(ownerId, name, "Calle 1", city, "3510000000"));
    }

    private void court(Club club, String name, Sport sport, boolean active) {
        Court court = new Court(club.getId(), name, sport, null, true, 60, new BigDecimal("20000.00"));
        if (!active) {
            court.deactivate();
        }
        courtRepository.save(court);
    }

    private List<String> search(String city, Sport sport) {
        Specification<Club> onlyThisTest = (root, query, cb) -> cb.equal(root.get("ownerId"), ownerId);
        Specification<Club> filters = ClubSpecifications.isActive()
                .and(ClubSpecifications.inCity(city))
                .and(ClubSpecifications.hasActiveCourtFor(sport))
                .and(onlyThisTest);
        return clubRepository.findAll(filters, Sort.by("name")).stream()
                .map(Club::getName)
                .toList();
    }

    @Test
    void cityFilterShouldIgnoreCaseAndAccents() {
        club("Alfa", "Córdoba");
        club("Beta", "cordoba");
        club("Gama", "Rosario");

        assertThat(search("  CORDOBA ", null)).containsExactly("Alfa", "Beta");
    }

    @Test
    void sportFilterShouldOnlyCountActiveCourts() {
        Club withPadel = club("Alfa", "Rosario");
        court(withPadel, "Cancha 1", Sport.PADEL, true);
        court(withPadel, "Cancha 2", Sport.PADEL, true);
        Club onlyInactivePadel = club("Beta", "Rosario");
        court(onlyInactivePadel, "Cancha 1", Sport.PADEL, false);
        Club withFootball = club("Gama", "Rosario");
        court(withFootball, "Cancha 1", Sport.FUTBOL5, true);

        assertThat(search(null, Sport.PADEL)).containsExactly("Alfa");
    }

    @Test
    void inactiveClubsShouldNotBeFound() {
        club("Alfa", "Rosario");
        Club inactive = club("Beta", "Rosario");
        clubRepository.flush();
        jdbcTemplate.update("UPDATE clubs SET active = false WHERE id = ?", inactive.getId());

        assertThat(search(null, null)).containsExactly("Alfa");
    }
}
