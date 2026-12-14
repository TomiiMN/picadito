package com.tomasmendez.picadito.club;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OpeningHoursRepository extends JpaRepository<OpeningHours, Long> {

    List<OpeningHours> findByClubIdOrderByDayOfWeek(Long clubId);
}
