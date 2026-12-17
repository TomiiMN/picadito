package com.tomasmendez.picadito.club;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CourtRepository extends JpaRepository<Court, Long> {

    boolean existsByClubIdAndName(Long clubId, String name);

    boolean existsByClubIdAndNameAndIdNot(Long clubId, String name, Long id);

    List<Court> findByClubIdAndActiveTrueOrderByName(Long clubId);
}
