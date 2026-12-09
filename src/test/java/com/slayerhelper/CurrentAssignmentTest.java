package com.slayerhelper;

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.VarPlayerID;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

public class CurrentAssignmentTest {
    @Mock private Client client;
    @InjectMocks private CurrentAssignment assignment;

    @Test
    public void loggedOutDoesNotExposeStaleAssignment() throws Exception {
        try (AutoCloseable mocks = MockitoAnnotations.openMocks(this)) {
            when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
            assertNull(assignment.read());
        }
    }

    @Test
    public void resolvesCacheTaskName() throws Exception {
        try (AutoCloseable mocks = MockitoAnnotations.openMocks(this)) {
            when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
            when(client.getVarpValue(VarPlayerID.SLAYER_COUNT)).thenReturn(20);
            when(client.getVarpValue(VarPlayerID.SLAYER_TARGET)).thenReturn(42);
            when(client.getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0, 42))
                .thenReturn(List.of(6255));
            when(client.getDBTableField(6255, DBTableID.SlayerTask.COL_NAME_UPPERCASE, 0))
                .thenReturn(new Object[]{"Abyssal demons"});
            assertEquals("Abyssal demons", assignment.read());
        }
    }
}
