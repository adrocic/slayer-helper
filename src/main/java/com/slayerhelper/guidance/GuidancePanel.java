package com.slayerhelper.guidance;

import com.slayerhelper.domain.SlayerTask;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Comparator;
import java.awt.Color;
import javax.swing.BorderFactory;
import net.runelite.client.ui.ColorScheme;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** All actions are initiated from the plugin sidebar; no game input is injected. */
public class GuidancePanel extends JPanel {
    private final GuidanceService service;
    private final SlayerTask task;
    private final JPanel locations = new JPanel();
    private final JTextArea status = text("Check travel requirements to begin.");
    private int revision;
    private List<GuidanceService.Option> lastOptions = List.of();
    private final JCheckBox eligibleOnly = new JCheckBox("Hide restricted locations");
    private final JCheckBox cannonOnly = new JCheckBox("Known cannon locations only");

    public GuidancePanel(GuidanceService service, SlayerTask task) {
        this.service = service;
        this.task = task;
        setLayout(new BorderLayout(0, 6));
        setOpaque(false);
        JButton refresh = new JButton("Check travel & gear");
        refresh.addActionListener(e -> refresh());
        JButton fastest = new JButton("Find fastest eligible route");
        fastest.addActionListener(e -> service.guideFastest(task, cannonOnly.isSelected(), status::setText));
        eligibleOnly.setOpaque(false);
        eligibleOnly.addActionListener(e -> render(lastOptions));
        cannonOnly.setOpaque(false);
        cannonOnly.addActionListener(e -> render(lastOptions));
        JButton clear = new JButton("Clear Slayer waypoint");
        clear.addActionListener(e -> {
            service.clear();
            status.setText("Slayer Helper waypoint cleared. Clear external paths in Shortest Path.");
        });
        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.setOpaque(false);
        refresh.setAlignmentX(LEFT_ALIGNMENT);
        clear.setAlignmentX(LEFT_ALIGNMENT);
        buttons.add(refresh);
        fastest.setAlignmentX(LEFT_ALIGNMENT);
        eligibleOnly.setAlignmentX(LEFT_ALIGNMENT);
        buttons.add(fastest);
        buttons.add(eligibleOnly);
        cannonOnly.setAlignmentX(LEFT_ALIGNMENT);
        buttons.add(cannonOnly);
        buttons.add(clear);
        add(buttons, BorderLayout.NORTH);
        locations.setLayout(new BoxLayout(locations, BoxLayout.Y_AXIS));
        locations.setOpaque(false);
        JScrollPane scroll = new JScrollPane(locations);
        scroll.setPreferredSize(new java.awt.Dimension(180, 220));
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        refresh();
    }

    private void refresh() {
        int request = ++revision;
        status.setText("Checking current account...");
        service.inspect(task, options -> {
            if (request == revision) {
                render(options);
            }
        });
    }

    private void render(List<GuidanceService.Option> options) {
        lastOptions = options;
        locations.removeAll();
        if (options.isEmpty()) {
            locations.add(text("No validated travel waypoints for this task yet. Use the Wiki and existing locations tab."));
        }
        if (eligibleOnly.isSelected() && !options.isEmpty() && options.stream().noneMatch(o -> o.getBlockers().isEmpty())) {
            locations.add(text("No locations meet the documented requirements. Uncheck the filter to see why."));
        }
        String favorite = service.favorite(task);
        for (GuidanceService.Option option : options.stream()
            .filter(o -> !eligibleOnly.isSelected() || o.getBlockers().isEmpty())
            .filter(o -> !cannonOnly.isSelected() || GuidanceCatalog.cannonStatus(o.getLocation()) == GuidanceCatalog.CannonStatus.ALLOWED)
            .sorted(Comparator.comparing((GuidanceService.Option o) -> !o.getBlockers().isEmpty())
                .thenComparing(o -> !o.getLocation().getName().equals(favorite)))
            .collect(java.util.stream.Collectors.toList())) {
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(ColorScheme.DARKER_GRAY_COLOR);
            card.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
            GuidanceLocation location = option.getLocation();
            JTextArea heading = text(location.getName());
            heading.setForeground(Color.ORANGE);
            card.add(heading);
            card.add(text(option.getBlockers().isEmpty() ? "Known access checks passed" : "Access restricted"));
            card.add(text(location.getTravelNote()));
            card.add(text("Cannon: " + GuidanceCatalog.cannonStatus(location).getLabel()));
            JCheckBox preferred = new JCheckBox("Favorite location", location.getName().equals(favorite));
            preferred.setOpaque(false);
            preferred.addActionListener(e -> {
                if (service.setFavorite(task, location, preferred.isSelected())) {
                    render(lastOptions);
                } else {
                    preferred.setSelected(false);
                    status.setText("Log in to save favorites to your RuneScape profile.");
                }
            });
            card.add(preferred);
            for (String blocker : option.getBlockers()) {
                card.add(text("Locked: " + blocker));
            }
            for (String gear : option.getGearStatus()) {
                card.add(text(gear));
            }
            JButton map = new JButton("Mark on map");
            JButton route = new JButton("Find route");
            boolean eligible = option.getBlockers().isEmpty();
            map.setEnabled(eligible);
            route.setEnabled(eligible);
            map.addActionListener(e -> service.guide(task, location, false, status::setText));
            route.addActionListener(e -> service.guide(task, location, true, status::setText));
            card.add(map);
            card.add(route);
            locations.add(card);
            locations.add(javax.swing.Box.createVerticalStrut(5));
        }
        if (locations.getComponentCount() == 0) {
            locations.add(text("No locations match the selected filters."));
        }
        status.setText("Requirements are a conservative starter checklist, not a guarantee of access. "
            + "Recheck after gear or quest changes; additional task gear may be needed.");
        locations.revalidate();
        locations.repaint();
    }

    private static JTextArea text(String value) {
        JTextArea area = new JTextArea(value);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setOpaque(false);
        area.setFocusable(false);
        area.setForeground(Color.WHITE);
        area.setColumns(16);
        area.setAlignmentX(LEFT_ALIGNMENT);
        return area;
    }
}
