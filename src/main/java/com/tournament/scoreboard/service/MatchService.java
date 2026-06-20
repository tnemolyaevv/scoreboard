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

    // Получить все матчи
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    // Сохранить новый матч
    public Match saveMatch(Match match) {
        // Здесь позже можно добавить валидацию (например, счет не может быть отрицательным)
        return matchRepository.save(match);
    }
    public List<TeamStats> getTournamentTable(LocalDate date) {
    // 1. Берем матчи из БД до указанной даты
    List<Match> matches = matchRepository.findByMatchDateLessThanEqual(date);

    // 2. Карта для аккумулирования статистики по названию команды
    Map<String, TeamStats> table = new HashMap<>();

    for (Match match : matches) {
        // Если команды еще нет в карте — создаем пустую запись
        table.putIfAbsent(match.getHomeTeam(), new TeamStats(match.getHomeTeam(), 0, 0));
        table.putIfAbsent(match.getAwayTeam(), new TeamStats(match.getAwayTeam(), 0, 0));

        TeamStats homeStats = table.get(match.getHomeTeam());
        TeamStats awayStats = table.get(match.getAwayTeam());

        // 3. Считаем очки по правилам футбола
        if (match.getHomeScore() > match.getAwayScore()) {
            homeStats.addGame(3); // Победа хозяев
            awayStats.addGame(0);
        } else if (match.getHomeScore() < match.getAwayScore()) {
            homeStats.addGame(0); 
            awayStats.addGame(3); // Победа гостей
        } else {
            homeStats.addGame(1); // Ничья
            awayStats.addGame(1);
        }
    }

    // 4. Сортируем команды по очкам (descending) и возвращаем список
    return table.values().stream()
            .sorted((t1, t2) -> Integer.compare(t2.getPoints(), t1.getPoints()))
            .collect(Collectors.toList());
}
}