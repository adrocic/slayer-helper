package com.slayerhelper.ui.panels;

import com.slayerhelper.data.SlayerMaster;
import com.slayerhelper.data.SlayerTaskRepository;
import com.slayerhelper.domain.SlayerTask;
import com.slayerhelper.guidance.GuidancePanel;
import com.slayerhelper.guidance.GuidanceService;
import com.slayerhelper.ui.components.SearchBar;
import com.slayerhelper.ui.components.Tab;
import com.slayerhelper.ui.renderers.SlayerTasksRenderer;
import com.slayerhelper.util.SlayerTasksFetcher;
import com.slayerhelper.util.WikiUtil;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.util.Collection;
import java.util.Comparator;
import java.util.Objects;
import javax.inject.Inject;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;
import net.runelite.client.util.ImageUtil;

/** Search-first design with a dedicated preparation view. */
public class SlayerPluginPanel extends PluginPanel {
    private final SlayerTasksFetcher fetcher;
    private final ItemManager itemManager;
    private final GuidanceService guidanceService;
    private final SearchBar searchBar;
    private final DefaultListModel<SlayerTask> listModel = new DefaultListModel<>();
    private final JList<SlayerTask> list = new JList<>(listModel);
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final JPanel details = new JPanel(new BorderLayout());
    private final JLabel resultCount = new JLabel();
    private final JButton assignmentButton = new JButton("No active assignment");
    private String assignmentName;
    private SlayerTask selected;

    @Inject
    public SlayerPluginPanel(SlayerTaskRepository repository, ItemManager itemManager, GuidanceService guidanceService) {
        this.fetcher = new SlayerTasksFetcher(repository);
        this.itemManager = itemManager;
        this.guidanceService = guidanceService;
        searchBar = new SearchBar(this::filterList, this::clearFilter);
        setLayout(new BorderLayout(0, 7));
        setBackground(ColorScheme.DARK_GRAY_COLOR);
        add(header(), BorderLayout.NORTH);
        body.setOpaque(false);
        body.add(browser(), "browse");
        body.add(details, "details");
        add(body, BorderLayout.CENTER);
        cards.show(body, "browse");
    }

    private JPanel header() {
        JPanel header = column();
        JLabel logo = new JLabel("Slayer Helper", icon("slayer_icon.png"), SwingConstants.CENTER);
        logo.setForeground(Color.ORANGE);
        logo.setFont(logo.getFont().deriveFont(Font.BOLD, 16f));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.add(logo);
        header.add(Box.createVerticalStrut(6));
        assignmentButton.setEnabled(false);
        assignmentButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        assignmentButton.setToolTipText("Open your active Slayer assignment");
        assignmentButton.addActionListener(e -> openAssignment());
        header.add(assignmentButton);
        header.add(Box.createVerticalStrut(6));
        header.add(searchBar.getSearchBar());
        return header;
    }

    private JPanel browser() {
        JPanel panel = new JPanel(new BorderLayout(0, 4));
        panel.setOpaque(false);
        resultCount.setForeground(Color.LIGHT_GRAY);
        panel.add(resultCount, BorderLayout.NORTH);
        list.setCellRenderer(new SlayerTasksRenderer());
        list.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        list.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        list.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && list.getSelectedValue() != null) {
                openTask(list.getSelectedValue());
            }
        });
        JScrollPane scroll = scroll(list);
        scroll.setPreferredSize(new Dimension(190, 310));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    public void updateAssignment(String name) {
        boolean changed = !Objects.equals(assignmentName, name);
        assignmentName = name;
        assignmentButton.setText(name == null ? "No active assignment" : "Task: " + name);
        assignmentButton.setEnabled(name != null);
        // New assignments open automatically when browsing, but never interrupt
        // a different monster the player is explicitly viewing.
        if (changed && name != null && selected == null && searchBar.getSearchBar().getText().isBlank()) {
            openAssignment();
        }
    }

    private void openAssignment() {
        if (assignmentName != null) {
            fetcher.getAllSlayerTasks().stream()
                .filter(task -> task.getMonster().equalsIgnoreCase(assignmentName))
                .findFirst().ifPresent(this::openTask);
        }
    }

    private void openTask(SlayerTask task) {
        selected = task;
        details.removeAll();
        JPanel top = column();
        JLabel name = new JLabel(task.getMonster());
        name.setForeground(Color.ORANGE);
        name.setFont(name.getFont().deriveFont(Font.BOLD, 15f));
        name.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(name);
        JLabel requirement = new JLabel("Slayer level " + task.getSlayerLevel());
        requirement.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(requirement);
        String path = task.getMonsterFileName();
        if (getClass().getResource(path) != null) {
            BufferedImage image = ImageUtil.loadImageResource(getClass(), path);
            if (image != null) {
                double scale = Math.min(1.0, 84.0 / Math.max(image.getWidth(), image.getHeight()));
                JLabel art = new JLabel(new ImageIcon(ImageUtil.resizeImage(image,
                    Math.max(1, (int) (image.getWidth() * scale)), Math.max(1, (int) (image.getHeight() * scale)))));
                art.setAlignmentX(Component.CENTER_ALIGNMENT);
                top.add(art);
            }
        }
        JButton back = new JButton("Back to search");
        back.addActionListener(e -> clearFilter());
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        top.add(back);
        details.add(top, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        JPanel travel = column();
        travel.add(new GuidancePanel(guidanceService, task));
        travel.add(new Tab(icon("world_map.png"), task.getLocations(), "Map Location").getContent());
        JPanel gear = column();
        gear.add(new Tab(icon("inventory.png"), task.getItemsRequired(), "Items Needed", itemManager).getContent());
        JLabel hint = new JLabel("<html>Check location-specific gear in Travel.<br>Bring suitable food, combat supplies and an exit teleport as needed.</html>");
        hint.setForeground(Color.LIGHT_GRAY);
        gear.add(hint);
        JPanel info = column();
        info.add(new Tab(icon("combat.png"), task.getAttackStyles(), "Monster Attack Style").getContent());
        info.add(new Tab(icon("protect_from_all.png"), task.getAttributes(), "Monsters Attributes").getContent());
        info.add(new Tab(icon("slayer_icon.png"), task.getSlayerMasters().stream()
            .map(SlayerMaster::getDisplayName).toArray(String[]::new), "Slayer Master").getContent());
        info.add(new Tab(icon("combat.png"), task.getAlternatives(), "Alternatives").getContent());
        JButton wiki = WikiUtil.createLinkButton("Open monster Wiki", WikiUtil.getWikiUrl("monster", task.getMonster()));
        info.add(wiki);
        tabs.addTab("Travel", travel);
        tabs.addTab("Gear", gear);
        tabs.addTab("Info", info);
        details.add(tabs, BorderLayout.CENTER);
        cards.show(body, "details");
        revalidate();
        repaint();
    }

    private static ImageIcon icon(String name) {
        BufferedImage image = ImageUtil.loadImageResource(SlayerPluginPanel.class, "/images/" + name);
        return new ImageIcon(ImageUtil.resizeImage(image, 18, 18));
    }

    private static JPanel column() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        return panel;
    }

    private static JScrollPane scroll(Component component) {
        JScrollPane pane = new JScrollPane(component);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        return pane;
    }

    public void filterList(String text) {
        selected = null;
        details.removeAll();
        cards.show(body, "browse");
        updateListModel(text.isBlank() ? fetcher.getAllSlayerTasks() : fetcher.getSlayerTasksByFilter(text));
    }

    public void clearFilter() {
        searchBar.getSearchBar().setText("");
        filterList("");
    }

    public void updateListModel(Collection<SlayerTask> tasks) {
        list.clearSelection();
        listModel.clear();
        tasks.stream().sorted(Comparator.comparing(SlayerTask::getMonster, String.CASE_INSENSITIVE_ORDER))
            .forEach(listModel::addElement);
        resultCount.setText(listModel.size() + " assignments");
    }

    public void refresh() {
        filterList(searchBar.getSearchBar().getText());
    }
}
