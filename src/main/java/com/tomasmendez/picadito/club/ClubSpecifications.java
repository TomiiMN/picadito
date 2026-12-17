package com.tomasmendez.picadito.club;

import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

final class ClubSpecifications {

    private ClubSpecifications() {
    }

    static Specification<Club> isActive() {
        return (root, query, cb) -> cb.isTrue(root.get("active"));
    }

    static Specification<Club> inCity(String city) {
        if (city == null || city.isBlank()) {
            return Specification.unrestricted();
        }
        String normalizedCity = SearchText.normalize(city);
        return (root, query, cb) -> cb.equal(root.get("cityNormalized"), normalizedCity);
    }

    static Specification<Club> hasActiveCourtFor(Sport sport) {
        if (sport == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> courts = query.subquery(Long.class);
            var court = courts.from(Court.class);
            courts.select(court.get("id"))
                    .where(cb.equal(court.get("clubId"), root.get("id")),
                            cb.equal(court.get("sport"), sport),
                            cb.isTrue(court.get("active")));
            return cb.exists(courts);
        };
    }
}
