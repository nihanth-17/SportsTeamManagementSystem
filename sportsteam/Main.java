package sportsteam;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static TeamService service;

    public static void main(String[] args) {
        try {
            FileManager fileManager = new FileManager();
            service = new TeamService(fileManager);
            System.out.println("Data loaded successfully.");
        } catch (IOException ex) {
            System.out.println("Startup error: " + ex.getMessage());
            System.out.println("Fix the data file before running the application again.");
            return;
        }

        System.out.println("====================================================");
        System.out.println("              SPORTS TEAM MANAGEMENT");
        System.out.println("====================================================");

        while (true) {
            showMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> registerPlayer();
                    case 2 -> viewPlayers();
                    case 3 -> updateRatings();
                    case 4 -> assignSlot();
                    case 5 -> clearSlot();
                    case 6 -> viewReport();
                    case 0 -> {
                        System.out.println("Thank you for using Sports Team Management!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please try again.");
                }
            } catch (IllegalArgumentException | IOException ex) {
                System.out.println("Operation failed: " + ex.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n---------------- COACH MENU ----------------");
        System.out.println("1. Register Player");
        System.out.println("2. View All Players");
        System.out.println("3. Update Player Ratings");
        System.out.println("4. Assign Group Slot");
        System.out.println("5. Clear Group Slot");
        System.out.println("6. View Group Report");
        System.out.println("0. Exit");
        System.out.println("--------------------------------------------");
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static int[] readRatings() {
        return new int[] {
            readRating("Fitness"),
            readRating("Speed"),
            readRating("Teamwork")
        };
    }

    private static int readRating(String skill) {
        while (true) {
            int value = readInt("Enter " + skill + " rating (0-10): ");
            if (value >= 0 && value <= 10) return value;
            System.out.println("Rating must be between 0 and 10.");
        }
    }

    private static void registerPlayer() throws IOException {
        System.out.println("\n=============== REGISTER PLAYER ===============");
        System.out.print("Enter player name: ");
        String name = sc.nextLine().trim();
        int jersey = readInt("Enter jersey number (1-99): ");

        System.out.println("1. Attacker");
        System.out.println("2. Defender");
        String type = String.valueOf(readInt("Select player type: "));
        int[] ratings = readRatings();

        Player p = service.registerPlayer(name, jersey, type, ratings);
        System.out.println("\nPLAYER REGISTERED SUCCESSFULLY!");
        System.out.println("Player ID     : " + p.getId());
        System.out.println("Name          : " + p.getName());
        System.out.println("Role          : " + p.getRoleLabel());
        System.out.println("Jersey Number : " + p.getJerseyNumber());
        System.out.println("Total Rating  : " + p.totalRating() + "/30");
    }

    private static void viewPlayers() {
        List<Player> players = service.getPlayers();
        System.out.println("\n================ REGISTERED PLAYERS ================");
        if (players.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.printf("%-5s %-20s %-12s %-10s %-6s%n",
                "ID", "NAME", "ROLE", "JERSEY", "TOTAL");
        System.out.println("-----------------------------------------------------");
        for (Player p : players) {
            System.out.printf("%-5d %-20s %-12s %-10d %-6d%n",
                    p.getId(), p.getName(), p.getRoleLabel(),
                    p.getJerseyNumber(), p.totalRating());
        }
    }

    private static void updateRatings() throws IOException {
        int id = readInt("Enter player ID: ");
        service.updateRatings(id, readRatings());
        System.out.println("Player ratings updated and saved.");
    }

    private static void assignSlot() throws IOException {
        int slot = readInt("Enter group slot (1-5): ");
        int id = readInt("Enter player ID: ");
        service.assignSlot(slot, id);
        System.out.println("Group slot saved successfully.");
    }

    private static void clearSlot() throws IOException {
        int slot = readInt("Enter slot to clear (1-5): ");
        service.clearSlot(slot);
        System.out.println("Group slot cleared successfully.");
    }

    private static void viewReport() throws IOException {
        String report = service.buildReport();
        System.out.println("\n" + report);
        String save = readText("Save this report to report.txt? (y/n): ");
        if (save.equalsIgnoreCase("y")) {
            service.saveReport();
            System.out.println("Report saved successfully.");
        }
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }
}
