package com.slayerhelper.ui.renderers;

import com.slayerhelper.domain.SlayerTask;
import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import javax.swing.border.EmptyBorder;
import net.runelite.client.ui.ColorScheme;

public class SlayerTasksRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                   boolean selected, boolean focused) {
        super.getListCellRendererComponent(list, value, index, selected, focused);
        if (value instanceof SlayerTask) {
            SlayerTask task = (SlayerTask) value;
            setText(task.getMonster() + "  ·  " + task.getSlayerLevel());
        }
        setBorder(new EmptyBorder(7, 5, 7, 5));
        setBackground(selected ? ColorScheme.DARK_GRAY_HOVER_COLOR : ColorScheme.DARKER_GRAY_COLOR);
        setForeground(selected ? Color.ORANGE : Color.WHITE);
        return this;
    }
}
