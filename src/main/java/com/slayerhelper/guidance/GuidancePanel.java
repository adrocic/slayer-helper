package com.slayerhelper.guidance;

import com.slayerhelper.domain.SlayerTask;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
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

    public GuidancePanel(GuidanceService service, SlayerTask task) {
        this.service = service;
        this.task = task;
        setLayout(new BorderLayout());
        JButton refresh = new JButton("Check travel & gear");
        refresh.addActionListener(e -> refresh());
        JButton clear = new JButton("Clear Slayer waypoint");
        clear.addActionListener(e -> {
            service.clear();
            status.setText("Slayer Helper waypoint cleared. Clear external paths in Shortest Path.");
        });
        JPanel buttons = new JPanel();
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));
        buttons.add(refresh);
        buttons.add(clear);
        add(buttons, BorderLayout.NORTH);
        locations.setLayout(new BoxLayout(locations, BoxLayout.Y_AXIS));
        JScrollPane scroll = new JScrollPane(locations);
        scroll.setPreferredSize(new java.awt.Dimension(200, 165));
        add(scroll, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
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
        locations.removeAll();
        if (options.isEmpty()) {
            locations.add(text("No validated travel waypoints for this task yet. Use the Wiki and existing locations tab."));
        }
        for (GuidanceService.Option option : options) {
            GuidanceLocation location = option.getLocation();
            locations.add(new JLabel(location.getName()));
            locations.add(text(location.getTravelNote()));
            for (String blocker : option.getBlockers()) {
                locations.add(text("Locked: " + blocker));
            }
            for (String gear : option.getGearStatus()) {
                locations.add(text(gear));
            }
            JButton map = new JButton("Mark on map");
            JButton route = new JButton("Find route");
            boolean eligible = option.getBlockers().isEmpty();
            map.setEnabled(eligible);
            route.setEnabled(eligible);
            map.addActionListener(e -> service.guide(task, location, false, status::setText));
            route.addActionListener(e -> service.guide(task, location, true, status::setText));
            locations.add(map);
            locations.add(route);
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
        return area;
    }
}
