package com.slayerhelper;

import com.slayerhelper.data.SlayerTaskRepository;
import com.slayerhelper.guidance.GuidanceService;
import com.slayerhelper.ui.panels.SlayerPluginPanel;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.util.ImageUtil;

@PluginDescriptor(name = "Slayer Helper")
public class SlayerHelperPlugin extends Plugin {
    @Inject private Client client;
    @Inject private ClientToolbar clientToolbar;
    @Inject private SlayerTaskRepository slayerTaskRepository;
    @Inject private ClientThread clientThread;
    @Inject private GuidanceService guidanceService;
    @Inject private CurrentAssignment currentAssignment;

    private SlayerPluginPanel slayerPanel;
    private NavigationButton navButton;
    private volatile boolean running;
    private volatile long session;
    private boolean assignmentDirty;

    @Override
    protected void startUp() {
        running = true;
        long token = ++session;
        guidanceService.start();
        SlayerPluginPanel panel = injector.getInstance(SlayerPluginPanel.class);
        slayerPanel = panel;
        BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/images/icon.png");
        navButton = NavigationButton.builder().tooltip("Slayer Helper").icon(icon)
            .priority(10).panel(panel).build();
        clientToolbar.addNavigation(navButton);
        clientThread.invoke(() -> {
            if (!running || session != token) {
                return;
            }
            slayerTaskRepository.load();
            String assignment = currentAssignment.read();
            SwingUtilities.invokeLater(() -> {
                if (running && session == token) {
                    panel.refresh();
                    panel.updateAssignment(assignment);
                }
            });
        });
    }

    @Override
    protected void shutDown() {
        running = false;
        ++session;
        guidanceService.stop();
        if (navButton != null) {
            clientToolbar.removeNavigation(navButton);
            navButton = null;
        }
        slayerPanel = null;
        long token = session;
        clientThread.invoke(() -> {
            if (!running && session == token) {
                slayerTaskRepository.clear();
            }
        });
    }

    @Subscribe
    public void onPluginMessage(PluginMessage event) {
        guidanceService.onPluginMessage(event);
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event) {
        if (!running) {
            return;
        }
        if (event.getGameState() != GameState.LOGGED_IN) {
            guidanceService.clear();
            publishAssignment(null);
        }
        assignmentDirty = true;
    }

    @Subscribe
    public void onVarbitChanged(VarbitChanged event) {
        int varp = event.getVarpId();
        if (varp == VarPlayerID.SLAYER_TARGET || varp == VarPlayerID.SLAYER_COUNT
            || event.getVarbitId() == VarbitID.SLAYER_TARGET_BOSSID) {
            assignmentDirty = true;
        }
    }

    @Subscribe
    public void onGameTick(GameTick event) {
        if (running) {
            guidanceService.checkPendingQuery();
        }
        if (running && assignmentDirty && client.getGameState() == GameState.LOGGED_IN) {
            assignmentDirty = false;
            publishAssignment(currentAssignment.read());
        }
    }

    private void publishAssignment(String name) {
        long token = session;
        SlayerPluginPanel panel = slayerPanel;
        SwingUtilities.invokeLater(() -> {
            if (running && session == token && panel != null) {
                panel.updateAssignment(name);
            }
        });
    }
}
