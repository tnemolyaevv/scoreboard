package com.tournament.scoreboard.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tournament.scoreboard.dto.TeamStats;
import com.tournament.scoreboard.model.Match;
import com.tournament.scoreboard.service.MatchService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;

    // GET http://localhost:8080/api/matches
    @GetMapping
    public ResponseEntity<List<Match>> getAllMatches() {
        return ResponseEntity.ok(matchService.getAllMatches());
    }

    // POST http://localhost:8080/api/matches
    @PostMapping
    public ResponseEntity<Match> createMatch(@RequestBody Match match) {
        Match savedMatch = matchService.saveMatch(match);
        return ResponseEntity.ok(savedMatch);
    }

    // GET http://localhost:8080/api/matches/scoreboard?date=2026-06-19
    @GetMapping("/scoreboard")
    public ResponseEntity<List<TeamStats>> getScoreboard(
        @RequestParam(required = false) String date) {
    
        // Если дата не передана, берем текущую дату сервера
        LocalDate targetDate = (date != null) ? LocalDate.parse(date) : LocalDate.now();
    
        return ResponseEntity.ok(matchService.getTournamentTable(targetDate));
}
}