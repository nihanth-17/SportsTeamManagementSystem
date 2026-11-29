package sportsteam;

import java.util.Arrays;

public class PracticeGroup {
    private final int[] playerIds = new int[5]; // 0 means empty

    public int[] getPlayerIds() {
        return playerIds.clone();
    }

    public boolean assign(int slot, int playerId) {
        if (slot < 1 || slot > 5) {
            throw new IllegalArgumentException("Slot must be from 1 to 5.");
        }
        for (int i = 0; i < playerIds.length; i++) {
            if (playerIds[i] == playerId) {
                return i == slot - 1; // same slot is unchanged; other slot is duplicate
            }
        }
        playerIds[slot - 1] = playerId;
        return true;
    }

    public void clear(int slot) {
        if (slot < 1 || slot > 5) {
            throw new IllegalArgumentException("Slot must be from 1 to 5.");
        }
        playerIds[slot - 1] = 0;
    }

    public void replaceAll(int[] ids) {
        if (ids == null || ids.length != 5) {
            throw new IllegalArgumentException("Group must contain five slots.");
        }
        boolean[] seen = new boolean[100000];
        for (int id : ids) {
            if (id < 0 || id >= seen.length) {
                throw new IllegalArgumentException("Invalid player ID in team file.");
            }
            if (id != 0 && seen[id]) {
                throw new IllegalArgumentException("Duplicate player ID in team file.");
            }
            if (id != 0) seen[id] = true;
        }
        System.arraycopy(ids, 0, playerIds, 0, 5);
    }

    @Override
    public String toString() {
        return Arrays.toString(playerIds);
    }
}
