package com.tournament.scoreboard.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tournament.scoreboard.model.Match;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    // Найдет все матчи, где дата проведения меньше или равна переданной
    List<Match> findByMatchDateLessThanEqual(LocalDate date);
}