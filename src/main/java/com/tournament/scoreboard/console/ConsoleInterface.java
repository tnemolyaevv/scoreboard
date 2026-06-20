package com.tournament.scoreboard.console;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.tournament.scoreboard.dto.TeamStats;
import com.tournament.scoreboard.model.Match;
import com.tournament.scoreboard.service.MatchService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ConsoleInterface implements CommandLineRunner {

    private final MatchService matchService;

    @Override
    public void run(String... args) throws Exception {
        Thread consoleThread = new Thread(() -> {
            Scanner scanner = new Scanner(System.in);
            System.out.println("\n=== СИСТЕМА УПРАВЛЕНИЯ ТУРНИРНОЙ ТАБЛИЦЕЙ ===");

            while (true) {
                System.out.println("\nДоступные действия:");
                System.out.println("1. Показать список всех матчей");
                System.out.println("2. Вывести таблицу на СЕГОДНЯ");
                System.out.println("3. Вывести таблицу на ОПРЕДЕЛЕННУЮ ДАТУ");
                System.out.println("4. Зарегистрировать новый матч");
                System.out.println("5. Выйти");
                System.out.print("Введите пункт меню: ");

                String choice = scanner.nextLine();

                switch (choice) {
                    case "1":
                        showAllMatches();
                        break;
                    case "2":
                        printTableAtDate(LocalDate.now());
                        break;
                    case "3":
                        showScoreboardForSpecificDate(scanner);
                        break;
                    case "4":
                        registerNewMatch(scanner);
                        break;
                    case "5":
                        System.out.println("Консольный интерфейс отключен. Сервер продолжает работу на порту 8080...");
                        return;
                    default:
                        System.out.println("Ошибка: Неверный пункт меню. Попробуйте снова.");
                }
            }
        });

        consoleThread.start();
    }

    private void showAllMatches() {
        List<Match> matches = matchService.getAllMatches();
        if (matches.isEmpty()) {
            System.out.println("В базе данных пока нет записанных матчей.");
            return;
        }
        System.out.println("\n--- ИСТОРИЯ ВСЕХ МАТЧЕЙ В БД ---");
        for (Match m : matches) {
            System.out.printf("[%d] %s %d:%d %s | Сезон: %s | Дата: %s\n",
                    m.getId(), m.getHomeTeam(), m.getHomeScore(),
                    m.getAwayScore(), m.getAwayTeam(), m.getSeason(), m.getMatchDate());
        }
    }

    private void showScoreboardForSpecificDate(Scanner scanner) {
        System.out.print("Введите целевую дату в формате ГГГГ-ММ-ДД (например, 2026-06-19): ");
        String dateInput = scanner.nextLine();
        try {
            LocalDate targetDate = LocalDate.parse(dateInput);
            printTableAtDate(targetDate);
        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты! Используйте шаблон ГГГГ-ММ-ДД.");
        }
    }

    private void registerNewMatch(Scanner scanner) {
        try {
            Match match = new Match();

            System.out.println("\n--- РЕГИСТРАЦИЯ РЕЗУЛЬТАТА МАТЧА ---");
            System.out.print("Введите сезон (например, 2025/2026): ");
            match.setSeason(scanner.nextLine());

            System.out.print("Введите дату матча (ГГГГ-ММ-ДД) или нажмите Enter для текущей даты: ");
            String dateInput = scanner.nextLine();
            if (dateInput.trim().isEmpty()) {
                match.setMatchDate(LocalDate.now());
            } else {
                match.setMatchDate(LocalDate.parse(dateInput));
            }

            System.out.print("Команда хозяев: ");
            match.setHomeTeam(scanner.nextLine());

            System.out.print("Команда гостей: ");
            match.setAwayTeam(scanner.nextLine());

            System.out.print("Счет хозяев (голы/очки): ");
            match.setHomeScore(Integer.parseInt(scanner.nextLine()));

            System.out.print("Счет гостей (голы/очки): ");
            match.setAwayScore(Integer.parseInt(scanner.nextLine()));

            // Сохраняем матч через сервис (тот же метод, что использует контроллер)
            matchService.saveMatch(match);
            System.out.println("🎉 Матч успешно сохранен в PostgreSQL!");

        } catch (DateTimeParseException e) {
            System.out.println("Ошибка: Неверный формат даты. Матч не сохранен.");
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: Счет должен быть целым числом! Матч не сохранен.");
        } catch (Exception e) {
            System.out.println("Произошла ошибка при сохранении: " + e.getMessage());
        }
    }

    private void printTableAtDate(LocalDate date) {
        List<TeamStats> table = matchService.getTournamentTable(date);
        if (table.isEmpty()) {
            System.out.println("Нет сыгранных матчей на дату " + date + " для расчета таблицы.");
            return;
        }
        System.out.printf("\n--- ТУРНИРНАЯ ТАБЛИЦА НА ДАТУ: %s ---\n", date);
        System.out.printf("%-4s | %-18s | %-12s | %-6s\n", "№", "Команда", "Игры", "Очки");
        System.out.println("-----------------------------------------------------");
        for (int i = 0; i < table.size(); i++) {
            TeamStats stats = table.get(i);
            System.out.printf("%-4d | %-18s | %-12d | %-6d\n",
                    (i + 1), stats.getTeamName(), stats.getGamesPlayed(), stats.getPoints());
        }
    }
}