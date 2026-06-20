package com.tournament.scoreboard.service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import com.tournament.scoreboard.dto.TeamStats;
import com.tournament.scoreboard.model.Match;
import com.tournament.scoreboard.repository.MatchRepository;

public class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService matchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetTournamentTable_CalculatesPointsCorrectly() {
        // Given - готовим тестовые данные (один выиграл, один проиграл, одна ничья)
        LocalDate targetDate = LocalDate.of(2026, 6, 19);
        
        Match match1 = new Match();
        match1.setHomeTeam("NaVi");
        match1.setAwayTeam("Virtus.pro");
        match1.setHomeScore(16);
        match1.setAwayScore(12);
        match1.setMatchDate(targetDate);

        Match match2 = new Match();
        match2.setHomeTeam("Virtus.pro");
        match2.setAwayTeam("Cloud9");
        match2.setHomeScore(10);
        match2.setAwayScore(10); // Ничья
        match2.setMatchDate(targetDate);

        // Обучаем мок репозитория возвращать этот список матчей
        when(matchRepository.findByMatchDateLessThanEqual(targetDate))
                .thenReturn(Arrays.asList(match1, match2));

        // When - вызываем метод подсчета таблицы
        List<TeamStats> table = matchService.getTournamentTable(targetDate);

        // Then - проверяем, что очки и места распределились верно
        assertEquals(3, table.size(), "В таблице должно быть 3 команды");

        // Первое место — NaVi (1 игра, 3 очка)
        assertEquals("NaVi", table.get(0).getTeamName());
        assertEquals(1, table.get(0).getGamesPlayed());
        assertEquals(3, table.get(0).getPoints());

        // Второе место — Virtus.pro (2 игры: 1 поражение, 1 ничья = 1 очко)
        assertEquals("Virtus.pro", table.get(1).getTeamName());
        assertEquals(2, table.get(1).getGamesPlayed());
        assertEquals(1, table.get(1).getPoints());

        // Третье место — Cloud9 (1 игра, 1 ничья = 1 очко)
        assertEquals("Cloud9", table.get(2).getTeamName());
        assertEquals(1, table.get(2).getGamesPlayed());
        assertEquals(1, table.get(2).getPoints());
    }
}