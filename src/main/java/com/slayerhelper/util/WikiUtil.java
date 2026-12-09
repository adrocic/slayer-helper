package com.slayerhelper.util;

import net.runelite.client.util.LinkBrowser;

import javax.swing.JButton;
import java.awt.Cursor;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class WikiUtil {
    private static final String BASE_URL = "https://oldschool.runescape.wiki/w/";

    private WikiUtil() {
    }

    public static JButton createLinkButton(String text, String url) {
        JButton button = new JButton(text);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        if (url == null || "None".equalsIgnoreCase(text)) {
            button.setEnabled(false);
        } else {
            button.addActionListener(e -> LinkBrowser.browse(url));
        }
        return button;
    }

    public static String getWikiUrl(String type, String name) {
        if (name == null || name.isBlank() || "None".equalsIgnoreCase(name)) {
            return null;
        }
        switch (type.toLowerCase(Locale.ROOT)) {
            case "none":
                return null;
            case "map location":
            case "items needed":
            case "monster attack style":
            case "slayer master":
            case "monster":
            case "alternatives":
                return pageUrl(name);
            case "monsters attributes":
                return pageUrl(name + " (attribute)");
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }

    private static String pageUrl(String name) {
        return BASE_URL + URLEncoder.encode(name.trim().replace(' ', '_'), StandardCharsets.UTF_8);
    }
}
