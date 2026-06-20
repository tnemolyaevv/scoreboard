package com.tournament.scoreboard.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TeamStats {
    private String teamName;
    private int gamesPlayed;
    private int points;

    public String getTeamName(){
        return teamName;
    }

    public int getGamesPlayed(){
        return gamesPlayed;
    }

    public int getPoints(){
        return gamesPlayed;
    }

    public TeamStats(String teamName, int gamesPlayed, int points) {
        this.teamName = teamName;
        this.gamesPlayed = gamesPlayed;
        this.points = points;
    }

    //для быстрого добавления статистики
    public void addGame(int pointsEarned) {
        this.gamesPlayed++;
        this.points += pointsEarned;
    }
}