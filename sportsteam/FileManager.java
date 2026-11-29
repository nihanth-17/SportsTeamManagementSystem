package sportsteam;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    private static final Path DATA = Paths.get("data");
    private static final Path PLAYERS = DATA.resolve("players.txt");
    private static final Path TEAM = DATA.resolve("team.txt");
    private static final Path REPORT = DATA.resolve("report.txt");

    public FileManager() throws IOException {
        Files.createDirectories(DATA);
    }

    public void savePlayers(List<Player> players) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Player p : players) {
            int[] r = p.getRatings();
            String type = p instanceof Attacker ? "ATTACKER" : "DEFENDER";
            String name = p.getName().replace("|", " ").replace("\n", " ");
            lines.add(p.getId() + "|" + type + "|" + name + "|" +
                    p.getJerseyNumber() + "|" + r[0] + "," + r[1] + "," + r[2]);
        }
        atomicWrite(PLAYERS, lines);
    }

    public List<Player> loadPlayers() throws IOException {
        List<Player> players = new ArrayList<>();
        if (!Files.exists(PLAYERS)) return players;

        int lineNumber = 0;
        Set<Integer> ids = new HashSet<>();
        Set<Integer> jerseys = new HashSet<>();

        for (String line : Files.readAllLines(PLAYERS, StandardCharsets.UTF_8)) {
            lineNumber++;
            try {
                String[] f = line.split("\\|", -1);
                if (f.length != 5) throw new IllegalArgumentException();
                int id = Integer.parseInt(f[0]);
                int jersey = Integer.parseInt(f[3]);
                String[] values = f[4].split(",", -1);
                if (id <= 0 || jersey < 1 || jersey > 99 ||
                        !ids.add(id) || !jerseys.add(jersey) || f[2].isBlank()) {
                    throw new IllegalArgumentException();
                }
                if (values.length != 3) throw new IllegalArgumentException();
                int[] ratings = {
                    Integer.parseInt(values[0]),
                    Integer.parseInt(values[1]),
                    Integer.parseInt(values[2])
                };
                Player p;
                if (f[1].equals("ATTACKER")) p = new Attacker(id, f[2], jersey, ratings);
                else if (f[1].equals("DEFENDER")) p = new Defender(id, f[2], jersey, ratings);
                else throw new IllegalArgumentException();
                players.add(p);
            } catch (RuntimeException ex) {
                throw new IOException("Invalid data in players.txt at line " + lineNumber);
            }
        }
        return players;
    }

    public void saveTeam(PracticeGroup group) throws IOException {
        int[] ids = group.getPlayerIds();
        StringJoiner joiner = new StringJoiner(",");
        for (int id : ids) joiner.add(String.valueOf(id));
        atomicWrite(TEAM, Collections.singletonList(joiner.toString()));
    }

    public int[] loadTeam() throws IOException {
        if (!Files.exists(TEAM)) return new int[5];
        List<String> lines = Files.readAllLines(TEAM, StandardCharsets.UTF_8);
        if (lines.size() != 1) throw new IOException("Invalid team.txt: expected one line.");
        String[] values = lines.get(0).split(",", -1);
        if (values.length != 5) throw new IOException("Invalid team.txt: expected five IDs.");
        int[] ids = new int[5];
        Set<Integer> seen = new HashSet<>();
        try {
            for (int i = 0; i < 5; i++) {
                ids[i] = Integer.parseInt(values[i]);
                if (ids[i] < 0 || (ids[i] != 0 && !seen.add(ids[i]))) {
                    throw new NumberFormatException();
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid or duplicate ID in team.txt.");
        }
        return ids;
    }

    public void saveReport(String report) throws IOException {
        atomicWrite(REPORT, Arrays.asList(report.split("\\R", -1)));
    }

    private void atomicWrite(Path target, List<String> lines) throws IOException {
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        Files.write(temp, lines, StandardCharsets.UTF_8);
        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
