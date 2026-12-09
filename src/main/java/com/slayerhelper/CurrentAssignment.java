package com.slayerhelper;

import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/** Reads the current assignment from the same cache tables used by RuneLite. Client thread only. */
@Singleton
public class CurrentAssignment {
    // RuneLite's built-in Slayer plugin uses this assignment id for the boss sublist.
    private static final int BOSS_ASSIGNMENT = 98;

    @Inject private Client client;

    public String read() {
        if (client.getGameState() != GameState.LOGGED_IN
            || client.getVarpValue(VarPlayerID.SLAYER_COUNT) <= 0) {
            return null;
        }
        int id = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
        int row;
        if (id == BOSS_ASSIGNMENT) {
            List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTaskSublist.ID,
                DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID, 0,
                client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID));
            if (rows.isEmpty()) {
                return null;
            }
            Object[] fields = client.getDBTableField(rows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0);
            if (fields.length == 0 || !(fields[0] instanceof Integer)) {
                return null;
            }
            row = (Integer) fields[0];
        } else {
            List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTask.ID,
                DBTableID.SlayerTask.COL_ID, 0, id);
            if (rows.isEmpty()) {
                return null;
            }
            row = rows.get(0);
        }
        Object[] names = client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_UPPERCASE, 0);
        return names.length > 0 && names[0] instanceof String ? (String) names[0] : null;
    }
}
