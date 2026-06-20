package com.tournament.scoreboard.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TeamStats {
    private String teamName;
    private int gamesPlayed;
    private int points;

    // Пишем конструктор явно, чтобы обойти капризы процессора аннотаций
    public TeamStats(String teamName, int gamesPlayed, int points) {
        this.teamName = teamName;
        this.gamesPlayed = gamesPlayed;
        this.points = points;
    }

    // Метод-помощник для быстрого добавления статистики
    public void addGame(int pointsEarned) {
        this.gamesPlayed++;
        this.points += pointsEarned;
    }
}