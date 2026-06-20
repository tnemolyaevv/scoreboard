package com.tournament.scoreboard.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.tournament.scoreboard.dto.TeamStats;
import com.tournament.scoreboard.model.Match;
import com.tournament.scoreboard.repository.MatchRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MatchService {
    private final MatchRepository matchRepository;

    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    public Match saveMatch(Match match) {
        if (match == null) {
            throw new IllegalArgumentException("Данные матча не могут быть пустыми.");
        }

        if (match.getHomeTeam() == null || match.getHomeTeam().trim().isEmpty()) {
            throw new IllegalArgumentException("Название команды хозяев не может быть пустым.");
        }
        if (match.getAwayTeam() == null || match.getAwayTeam().trim().isEmpty()) {
            throw new IllegalArgumentException("Название команды гостей не может быть пустым.");
        }

        if (match.getHomeTeam().trim().equalsIgnoreCase(match.getAwayTeam().trim())) {
            throw new IllegalArgumentException("Команда не может играть сама с собой.");
        }

        if (match.getHomeScore() == null || match.getHomeScore() < 0) {
            throw new IllegalArgumentException("Счет команды хозяев не может быть отрицательным.");
        }
        if (match.getAwayScore() == null || match.getAwayScore() < 0) {
            throw new IllegalArgumentException("Счет команды гостей не может быть отрицательным.");
        }

        if (match.getSeason() == null || match.getSeason().trim().isEmpty()) {
            throw new IllegalArgumentException("У матча должен быть указан сезон.");
        }
        
        return matchRepository.save(match);
    }
    public List<TeamStats> getTournamentTable(LocalDate date) {
    List<Match> matches = matchRepository.findByMatchDateLessThanEqual(date);
    Map<String, TeamStats> table = new HashMap<>();

    for (Match match : matches) {
        table.putIfAbsent(match.getHomeTeam(), new TeamStats(match.getHomeTeam(), 0, 0));
        table.putIfAbsent(match.getAwayTeam(), new TeamStats(match.getAwayTeam(), 0, 0));

        TeamStats homeStats = table.get(match.getHomeTeam());
        TeamStats awayStats = table.get(match.getAwayTeam());

        if (match.getHomeScore() > match.getAwayScore()) {
            homeStats.addGame(3); //победа хозяев
            awayStats.addGame(0);
        } else if (match.getHomeScore() < match.getAwayScore()) {
            homeStats.addGame(0); 
            awayStats.addGame(3); //победа гостей
        } else {
            homeStats.addGame(1); //ничья
            awayStats.addGame(1);
        }
    }
    
    return table.values().stream()
            .sorted((t1, t2) -> Integer.compare(t2.getPoints(), t1.getPoints()))
            .collect(Collectors.toList());
}
}