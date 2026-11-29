package sportsteam;

import java.io.IOException;
import java.util.*;

public class TeamService {
    private final ArrayList<Player> players = new ArrayList<>();
    private final HashSet<Integer> jerseys = new HashSet<>();
    private final PracticeGroup group = new PracticeGroup();
    private final FileManager fileManager;
    private int nextId = 1;

    public TeamService(FileManager fileManager) throws IOException {
        this.fileManager = fileManager;
        players.addAll(fileManager.loadPlayers());
        for (Player p : players) {
            jerseys.add(p.getJerseyNumber());
            nextId = Math.max(nextId, p.getId() + 1);
        }

        int[] savedIds = fileManager.loadTeam();
        for (int id : savedIds) {
            if (id != 0 && findPlayer(id) == null) {
                throw new IOException("team.txt refers to missing player ID " + id);
            }
        }
        group.replaceAll(savedIds);
    }

    public Player registerPlayer(String name, int jersey, String type, int[] ratings)
            throws IOException {
        if (name == null || name.isBlank() || name.contains("|") ||
                name.contains("\n") || name.contains("\r")) {
            throw new IllegalArgumentException("Enter a valid player name.");
        }
        if (jersey < 1 || jersey > 99 || jerseys.contains(jersey)) {
            throw new IllegalArgumentException("Jersey must be 1-99 and unique.");
        }

        Player player;
        if ("1".equals(type)) player = new Attacker(nextId, name.trim(), jersey, ratings);
        else if ("2".equals(type)) player = new Defender(nextId, name.trim(), jersey, ratings);
        else throw new IllegalArgumentException("Choose 1 for Attacker or 2 for Defender.");

        players.add(player);
        jerseys.add(jersey);
        try {
            fileManager.savePlayers(players);
        } catch (IOException ex) {
            players.remove(player);
            jerseys.remove(jersey);
            throw ex;
        }
        nextId++;
        return player;
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    public Player findPlayer(int id) {
        for (Player p : players) if (p.getId() == id) return p;
        return null;
    }

    public void updateRatings(int id, int[] ratings) throws IOException {
        Player p = findPlayer(id);
        if (p == null) throw new IllegalArgumentException("Player ID not found.");
        int[] old = p.getRatings();
        p.setRatings(ratings);
        try {
            fileManager.savePlayers(players);
        } catch (IOException ex) {
            p.setRatings(old);
            throw ex;
        }
    }

    public void assignSlot(int slot, int id) throws IOException {
        if (findPlayer(id) == null) throw new IllegalArgumentException("Player ID not found.");
        int[] old = group.getPlayerIds();
        for (int i = 0; i < old.length; i++) {
            if (old[i] == id) {
                if (i == slot - 1 && slot >= 1 && slot <= 5) return;
                throw new IllegalArgumentException("Player is already selected in another slot.");
            }
        }
        int[] updated = old.clone();
        if (slot < 1 || slot > 5) throw new IllegalArgumentException("Slot must be 1-5.");
        updated[slot - 1] = id;
        group.replaceAll(updated);
        try {
            fileManager.saveTeam(group);
        } catch (IOException ex) {
            group.replaceAll(old);
            throw ex;
        }
    }

    public void clearSlot(int slot) throws IOException {
        int[] old = group.getPlayerIds();
        if (slot < 1 || slot > 5) throw new IllegalArgumentException("Slot must be 1-5.");
        int[] updated = old.clone();
        updated[slot - 1] = 0;
        group.replaceAll(updated);
        try {
            fileManager.saveTeam(group);
        } catch (IOException ex) {
            group.replaceAll(old);
            throw ex;
        }
    }

    public String buildReport() {
        StringBuilder out = new StringBuilder();
        out.append("========== PRACTICE GROUP REPORT ==========\n");
        int count = 0, total = 0;
        int[] ids = group.getPlayerIds();

        for (int i = 0; i < ids.length; i++) {
            out.append("Slot ").append(i + 1).append(" : ");
            if (ids[i] == 0) {
                out.append("Empty\n");
            } else {
                Player p = findPlayer(ids[i]);
                out.append(p.getName()).append(" (").append(p.getRoleLabel()).append(")\n");
                count++;
                total += p.totalRating();
            }
        }

        out.append("-------------------------------------------\n");
        if (count == 0) {
            out.append("No players selected.\n");
        } else {
            out.append("Selected Players      : ").append(count).append('\n');
            out.append("Total Group Rating    : ").append(total).append('\n');
            out.append(String.format(Locale.US, "Average Player Rating : %.2f%n",
                    (double) total / count));
        }
        return out.toString();
    }

    public void saveReport() throws IOException {
        fileManager.saveReport(buildReport());
    }
}
