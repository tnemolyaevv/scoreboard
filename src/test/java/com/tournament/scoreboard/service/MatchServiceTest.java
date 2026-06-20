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

        when(matchRepository.findByMatchDateLessThanEqual(targetDate))
                .thenReturn(Arrays.asList(match1, match2));

        List<TeamStats> table = matchService.getTournamentTable(targetDate);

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

    @Test
    void testSaveMatch_NegativeScore_ThrowsIllegalArgumentException() {
        // Некорректный матч
        Match invalidMatch = new Match();
        invalidMatch.setHomeTeam("NaVi");
        invalidMatch.setAwayTeam("Virtus.pro");
        invalidMatch.setHomeScore(-5); 
        invalidMatch.setAwayScore(3);
        invalidMatch.setSeason("2025/2026");
        invalidMatch.setMatchDate(LocalDate.now());

        IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class, 
            () -> matchService.saveMatch(invalidMatch),
            "Сервис должен был выбросить ошибку из-за отрицательного счета!"
        );

        assertEquals("Счет команды хозяев не может быть отрицательным.", exception.getMessage());
    }
    
    @Test
    void testSaveMatch_SameTeams_ThrowsIllegalArgumentException() {
        // Команда пытается сыграть сама с собой
        Match invalidMatch = new Match();
        invalidMatch.setHomeTeam("NaVi");
        invalidMatch.setAwayTeam("  navi  ");
        invalidMatch.setHomeScore(2);
        invalidMatch.setAwayScore(1);
        invalidMatch.setSeason("2025/2026");
        invalidMatch.setMatchDate(LocalDate.now());
        
        IllegalArgumentException exception = org.junit.jupiter.api.Assertions.assertThrows(
            IllegalArgumentException.class, 
            () -> matchService.saveMatch(invalidMatch)
        );

        assertEquals("Команда не может играть сама с собой.", exception.getMessage());
    }
}