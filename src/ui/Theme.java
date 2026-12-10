package ui;

import java.awt.Color;
import java.awt.Font;
import java.io.File;
import java.awt.GraphicsEnvironment;
import java.util.Collections;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

public class Theme {
    public static final Color PRIMARY = Color.decode("#00758F");
    public static final Color ACCENT = Color.decode("#0E9AA7");
    public static final Color PALE_MINT = Color.decode("#E6F4F6");
    public static final Color ACCENT_TINT = PALE_MINT;

    public static final Color PAGE_BACKGROUND = Color.decode("#F5F7FA");
    public static final Color PANEL_BACKGROUND = Color.WHITE;
    public static final Color BORDER = Color.decode("#E8EDF2");
    public static final Color TEXT = Color.decode("#0F172A");
    public static final Color MUTED_TEXT = Color.decode("#64748B");
    public static final Color WARNING_TEXT = Color.decode("#B42318");

    public static final Color HAIRLINE = Color.decode("#E6EBF0");
    public static final Color HEADER_BACKGROUND = Color.WHITE;
    public static final Color HEADER_TEXT = TEXT;
    public static final Color SIDEBAR_BACKGROUND = Color.WHITE;
    public static final Color SIDEBAR_TEXT = MUTED_TEXT;
    public static final Color SIDEBAR_SELECTED_BACKGROUND = PALE_MINT;
    public static final Color SIDEBAR_SELECTED_TEXT = PRIMARY;

    public static final Color BUTTON_BACKGROUND = PRIMARY;
    public static final Color BUTTON_TEXT = Color.WHITE;
    public static final Color BUTTON_SECONDARY_BACKGROUND = Color.WHITE;
    public static final Color BUTTON_SECONDARY_TEXT = PRIMARY;
    public static final Color BUTTON_SECONDARY_BORDER = PRIMARY;

    public static final Color TABLE_HEADER_BACKGROUND = Color.WHITE;
    public static final Color TABLE_HEADER_TEXT = MUTED_TEXT;
    public static final Color ROW_ALTERNATE = Color.decode("#FAFBFC");
    public static final Color ROW_SELECTED = PALE_MINT;

    public static final Color CARD_TOTAL = PRIMARY;
    public static final Color CARD_LOW = Color.decode("#E2A03D");
    public static final Color CARD_SOON = Color.decode("#D9822B");
    public static final Color CARD_SALES = Color.decode("#2E9E6B");

    public static final Color STATUS_OK = Color.decode("#2E9E6B");
    public static final Color STATUS_LOW = Color.decode("#E2A03D");
    public static final Color STATUS_SOON = Color.decode("#D9822B");
    public static final Color STATUS_OUT = Color.decode("#D9534F");
    public static final Color STATUS_EXPIRED = Color.decode("#8E3B46");

    public static final Color CHART_BAR = PRIMARY;
    public static final Color CHART_BAR_ACCENT = ACCENT;
    public static final Color CHART_TRACK = Color.decode("#E3EEF0");

    public static final int CARD_PADDING = 18;
    public static final int CARD_GAP = 14;
    public static final int CONTROL_GAP = 10;
    public static final int BUTTON_HEIGHT = 38;
    public static final int ROW_HEIGHT = 38;
    public static final int HEADER_HEIGHT = 64;
    public static final int CARD_RADIUS = 14;

    // Fonts: Inter is loaded from the "fonts" folder. If the files are missing we fall back.
    private static final Font INTER_REGULAR = loadFont("Inter-Regular.ttf");
    private static final Font INTER_SEMIBOLD = loadFont("Inter-SemiBold.ttf");
    private static final Font INTER_BOLD = loadFont("Inter-Bold.ttf");
    public static final String FONT_FAMILY = pickFontFamily();

    public static final Font TITLE_FONT = heading(20);
    public static final Font CARD_TITLE_FONT = heading(15);
    public static final Font CARD_VALUE_FONT = font(Font.BOLD, 26);
    public static final Font CARD_LABEL_FONT = font(Font.PLAIN, 13);
    public static final Font BASE_FONT = font(Font.PLAIN, 14);
    public static final Font BOLD_FONT = font(Font.BOLD, 14);
    public static final Font SMALL_FONT = font(Font.PLAIN, 12);
    public static final Font BUTTON_FONT = font(Font.BOLD, 14);
    public static final Font TABLE_FONT = font(Font.PLAIN, 14);
    public static final Font TABLE_HEADER_FONT = heading(12);
    public static final Font SIDEBAR_FONT = font(Font.PLAIN, 14);

    private static boolean hasFamily(String name) {
        for (String family : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
            if (family.equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static Font loadFont(String fileName) {
        String[] folders = {"fonts", "../fonts", "src/fonts", "../src/fonts"};
        for (String folder : folders) {
            File file = new File(folder, fileName);
            if (file.exists()) {
                try {
                    Font font = Font.createFont(Font.TRUETYPE_FONT, file);
                    GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                    return font;
                } catch (Exception e) {
                    System.out.println("Could not load font " + fileName);
                }
            }
        }
        return null;
    }

    // The one place that creates fonts. style is Font.PLAIN or Font.BOLD.
    public static Font font(int style, int size) {
        if (INTER_REGULAR != null && INTER_BOLD != null) {
            Font base = style == Font.BOLD ? INTER_BOLD : INTER_REGULAR;
            return base.deriveFont((float) size);
        }
        return new Font(FONT_FAMILY, style, size);
    }

    // Semibold headings: Inter SemiBold, else Segoe UI Semibold, else bold.
    public static Font heading(int size) {
        if (INTER_SEMIBOLD != null) {
            return INTER_SEMIBOLD.deriveFont((float) size);
        }
        if (hasFamily("Segoe UI Semibold")) {
            return new Font("Segoe UI Semibold", Font.PLAIN, size);
        }
        return new Font(FONT_FAMILY, Font.BOLD, size);
    }

    private static String pickFontFamily() {
        if (INTER_REGULAR != null) {
            return INTER_REGULAR.getFamily();
        }
        return hasFamily("Segoe UI") ? "Segoe UI" : Font.DIALOG;
    }

    public static void installDefaults() {
        for (Object key : Collections.list(UIManager.getDefaults().keys())) {
            if (key.toString().endsWith(".font")) {
                UIManager.put(key, new FontUIResource(BASE_FONT));
            }
        }
    }
}
