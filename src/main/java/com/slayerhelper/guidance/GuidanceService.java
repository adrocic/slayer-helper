package com.slayerhelper.guidance;

import com.slayerhelper.domain.SlayerTask;
import com.slayerhelper.CurrentAssignment;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.SwingUtilities;
import lombok.Value;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.WorldType;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.ui.overlay.worldmap.WorldMapPoint;
import net.runelite.client.ui.overlay.worldmap.WorldMapPointManager;

@Singleton
public class GuidanceService {
    @Inject private Client client;
    @Inject private CurrentAssignment currentAssignment;
    @Inject private ClientThread clientThread;
    @Inject private EventBus eventBus;
    @Inject private WorldMapPointManager points;
    @Inject private ConfigManager config;
    private static final String CONFIG_GROUP = "slayer-helper-guidance";
    private SlayerTask pendingTask;
    private String pendingAssignment;
    private int pendingArea;
    private long queryDeadline;

    private volatile boolean active;
    private volatile long generation;
    private WorldMapPoint marker;
    private String queryId;
    private Map<net.runelite.api.coords.WorldPoint, Option> candidates = Map.of();
    private Consumer<String> routeStatus;

    @Value
    public static class Option {
        GuidanceLocation location;
        List<String> blockers;
        List<String> gearStatus;
        List<GearRequirement> gear;
    }

    public void start() {
        active = true;
        generation++;
    }

    public void stop() {
        active = false;
        clear();
    }

    public void clear() {
        generation++;
        clientThread.invoke(() -> {
            resetQuery();
            candidates = Map.of();
            routeStatus = null;
            if (marker != null) {
                points.remove(marker);
                marker = null;
            }
        });
    }

    public void inspect(SlayerTask task, Consumer<List<Option>> result) {
        long token = generation;
        clientThread.invoke(() -> {
            if (!active || token != generation) {
                return;
            }
            List<Option> options = evaluate(task);
            SwingUtilities.invokeLater(() -> {
                if (active && token == generation) {
                    result.accept(options);
                }
            });
        });
    }

    private List<Option> evaluate(SlayerTask task) {
        List<Option> options = new ArrayList<>();
        for (GuidanceLocation location : GuidanceCatalog.forTask(task.getMonster())) {
            options.add(evaluateLocation(task, location));
        }
        return options;
    }

    private Option evaluateLocation(SlayerTask task, GuidanceLocation location) {
        if (client.getGameState() != GameState.LOGGED_IN) {
            return new Option(location, List.of("Log in to check account requirements"), List.of(), List.of());
        }
        boolean matching = matchingAssignment(task);
        int area = client.getVarpValue(VarPlayerID.SLAYER_AREA);
        boolean restricted = matching && area > 0;
        String assignedArea = restricted ? areaName(area) : "";
        boolean questComplete = location.getQuest() == null
            || location.getQuest().getState(client) == QuestState.FINISHED;
        List<String> blockers = GuidanceRules.blockers(location, client.getWorldType().contains(WorldType.MEMBERS),
            client.getRealSkillLevel(Skill.SLAYER), task.getSlayerLevel(), client.getRealSkillLevel(Skill.SAILING),
            questComplete, matching, restricted, assignedArea);
        Set<Integer> worn = itemIds(client.getItemContainer(InventoryID.WORN));
        Set<Integer> carried = new HashSet<>(worn);
        carried.addAll(itemIds(client.getItemContainer(InventoryID.INV)));
        boolean exempt = client.getVarbitValue(VarbitID.KOUREND_ELITE_REWARD) > 0;
        List<GearRequirement> gear = GuidanceRules.gear(task.getMonster(), location.isHeatProtection(), exempt);
        List<String> status = new ArrayList<>();
        for (GearRequirement req : gear) {
            String availability = req.satisfiedBy(worn) ? "Equipped"
                : req.satisfiedBy(carried) ? "Carried" : "Not carried";
            status.add(availability + ": " + req.getLabel());
        }
        if (!matching) {
            status.add("Browsing: not confirmed as your current assignment.");
        }
        return new Option(location, List.copyOf(blockers), List.copyOf(status), List.copyOf(gear));
    }

    private boolean matchingAssignment(SlayerTask task) {
        return GuidanceLocation.normalize(task.getMonster())
            .equals(GuidanceLocation.normalize(currentAssignment.read()));
    }

    private String areaName(int area) {
        List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerArea.ID, DBTableID.SlayerArea.COL_AREA_ID, 0, area);
        if (!rows.isEmpty()) {
            Object[] values = client.getDBTableField(rows.get(0), DBTableID.SlayerArea.COL_AREA_NAME_IN_HELPER, 0);
            if (values.length > 0 && values[0] instanceof String) {
                return (String) values[0];
            }
        }
        return "Unknown area";
    }

    private static Set<Integer> itemIds(ItemContainer container) {
        Set<Integer> ids = new HashSet<>();
        if (container != null) {
            for (Item item : container.getItems()) {
                if (item.getId() > 0 && item.getQuantity() > 0) {
                    ids.add(item.getId());
                }
            }
        }
        return ids;
    }

    public void guide(SlayerTask task, GuidanceLocation location, boolean route, Consumer<String> status) {
        long token = generation;
        clientThread.invoke(() -> {
            if (!active || generation != token) {
                return;
            }
            Option current = evaluateLocation(task, location);
            if (!current.getBlockers().isEmpty()) {
                reply(status, "Unavailable: " + String.join("; ", current.getBlockers()), token);
                return;
            }
            resetQuery();
            placeMarker(task.getMonster(), location);
            if (!route) {
                reply(status, "Waypoint placed. Open the world map to view it.", token);
                return;
            }
            Object target = targetFor(current);
            candidates = Map.of(location.getWaypoint(), current);
            beginQuery(task, status);
            reply(status, "Waypoint placed; querying Shortest Path (requires a compatible enabled plugin).", token);
            eventBus.post(new PluginMessage("shortestpath", "query", Map.of("id", queryId, "target", target)));
        });
    }

    private void placeMarker(String name, GuidanceLocation location) {
        if (marker != null) {
            points.remove(marker);
        }
        marker = new WorldMapPoint(location.getWaypoint(), pin());
        marker.setTooltip(name + " - " + location.getName());
        marker.setName("Slayer Helper: " + location.getName());
        marker.setJumpOnClick(true);
        points.add(marker);
        if (client.getWorldMap() != null) {
            client.getWorldMap().setWorldMapPositionTarget(location.getWaypoint());
        }
    }

    private static Object targetFor(Option option) {
        if (option.getGear().isEmpty()) {
            return option.getLocation().getWaypoint();
        }
        List<Set<Integer>> groups = new ArrayList<>();
        for (GearRequirement req : option.getGear()) {
            groups.add(req.getAlternatives());
        }
        return Map.of("point", option.getLocation().getWaypoint(), "requirements", groups);
    }

    /** Explicit user action: ask the pathfinder to choose among currently eligible destinations. */
    public void guideFastest(SlayerTask task, boolean cannonOnly, Consumer<String> status) {
        long token = generation;
        clientThread.invoke(() -> {
            if (!active || generation != token) {
                return;
            }
            Map<net.runelite.api.coords.WorldPoint, Option> eligible = new java.util.LinkedHashMap<>();
            List<Object> targets = new ArrayList<>();
            for (Option option : evaluate(task)) {
                if (option.getBlockers().isEmpty() && (!cannonOnly
                    || GuidanceCatalog.cannonStatus(option.getLocation()) == GuidanceCatalog.CannonStatus.ALLOWED)) {
                    eligible.put(option.getLocation().getWaypoint(), option);
                    targets.add(targetFor(option));
                }
            }
            if (targets.isEmpty()) {
                reply(status, "No eligible documented destination.", token);
                return;
            }
            candidates = Map.copyOf(eligible);
            beginQuery(task, status);
            reply(status, "Comparing routes with Shortest Path. If no response, select a map waypoint manually.", token);
            eventBus.post(new PluginMessage("shortestpath", "query", Map.of("id", queryId, "target", targets)));
        });
    }

    public void onPluginMessage(PluginMessage event) {
        if (!"shortestpath".equals(event.getNamespace()) || !"result".equals(event.getName())) {
            return;
        }
        clientThread.invoke(() -> {
            if (!active || queryId == null || !queryId.equals(event.getData().get("id"))) {
                return;
            }
            Consumer<String> status = routeStatus;
            Map<net.runelite.api.coords.WorldPoint, Option> options = candidates;
            SlayerTask task = pendingTask;
            boolean contextChanged = contextChanged();
            resetQuery();
            if (contextChanged) {
                reply(status, "Assignment changed during route calculation. Check requirements again.", generation);
                return;
            }
            if (!Boolean.TRUE.equals(event.getData().get("reached"))) {
                reply(status, "No verified route found. Waypoint retained; check travel unlocks.", generation);
                return;
            }
            String gear = String.valueOf(event.getData().get("targetStatus"));
            if ("UNKNOWN".equals(gear)) {
                reply(status, "Route found, but required items were not found in inventory or known bank. Prepare first.", generation);
                return;
            }
            Object point = event.getData().get("target");
            Option winner = options.get(point);
            if (winner == null) {
                reply(status, "Route response did not identify a known destination. Choose a location manually.", generation);
                return;
            }
            Option checked = evaluateLocation(task, winner.getLocation());
            if (!checked.getBlockers().isEmpty() || !checked.getGear().equals(winner.getGear())) {
                reply(status, "Access or gear requirements changed. Recalculate the route.", generation);
                return;
            }
            placeMarker(task.getMonster(), checked.getLocation());
            eventBus.post(new PluginMessage("shortestpath", "path", Map.of("target", targetFor(checked))));
            reply(status, Boolean.TRUE.equals(event.getData().get("bankVisited"))
                ? winner.getLocation().getName() + ": route via bank requested. Verify gear before entering."
                : winner.getLocation().getName() + ": route requested. Verify gear before entering.", generation);
        });
    }

    private void beginQuery(SlayerTask task, Consumer<String> status) {
        queryId = UUID.randomUUID().toString();
        pendingTask = task;
        pendingAssignment = currentAssignment.read();
        pendingArea = client.getVarpValue(VarPlayerID.SLAYER_AREA);
        queryDeadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(30);
        routeStatus = status;
    }

    private boolean contextChanged() {
        return client.getGameState() != GameState.LOGGED_IN
            || !java.util.Objects.equals(pendingAssignment, currentAssignment.read())
            || pendingArea != client.getVarpValue(VarPlayerID.SLAYER_AREA);
    }

    private void resetQuery() {
        queryId = null;
        candidates = Map.of();
        routeStatus = null;
        pendingTask = null;
        pendingAssignment = null;
    }

    /** Called from GameTick; no polling or network calls when no query is pending. */
    public void checkPendingQuery() {
        if (queryId != null && System.nanoTime() - queryDeadline >= 0) {
            Consumer<String> status = routeStatus;
            resetQuery();
            reply(status, "No route response. Enable a compatible Shortest Path release or use the map marker.", generation);
        }
    }

    private static String favoriteKey(SlayerTask task) {
        return "favorite_" + GuidanceLocation.normalize(task.getMonster()).replace(' ', '_');
    }

    public String favorite(SlayerTask task) {
        return config.getRSProfileKey() == null ? null
            : config.getRSProfileConfiguration(CONFIG_GROUP, favoriteKey(task));
    }

    public boolean setFavorite(SlayerTask task, GuidanceLocation location, boolean selected) {
        if (config.getRSProfileKey() == null) {
            return false;
        }
        if (selected) {
            config.setRSProfileConfiguration(CONFIG_GROUP, favoriteKey(task), location.getName());
        } else if (location.getName().equals(favorite(task))) {
            config.unsetRSProfileConfiguration(CONFIG_GROUP, favoriteKey(task));
        }
        return true;
    }

    private void reply(Consumer<String> callback, String text, long token) {
        SwingUtilities.invokeLater(() -> {
            if (active && generation == token) {
                callback.accept(text);
            }
        });
    }

    private static BufferedImage pin() {
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(Color.BLACK);
            g.fillOval(0, 0, 16, 16);
            g.setColor(Color.ORANGE);
            g.fillOval(2, 2, 12, 12);
        } finally {
            g.dispose();
        }
        return image;
    }
}
