package dev.gazyava.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GazyavaScreen extends Screen {
    private static final int PURPLE = 0xFF9B4DFF;
    private static final int PANEL = 0xE9121520;
    private static final int CARD = 0xB8222735;
    private static final int MUTED = 0xFF9AA1B5;
    private static final String[] CATEGORIES = {"Interface", "Helper", "Visuals", "Other"};

    private final List<Feature> features = new ArrayList<>();
    private String selectedCategory = "Interface";
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int scroll;

    public GazyavaScreen() {
        super(Component.literal("Gazyava Visuals"));
        add("Interface", "ChatTime", "Время сообщений в чате", false);
        add("Interface", "GPSArrow", "Стрелка к координатам", false);
        add("Interface", "HUDArmor", "Прочность брони", false);
        add("Interface", "HUDCooldowns", "Кулдауны предметов", false);
        add("Interface", "HUDCoordinates", "Ваши координаты", true);
        add("Interface", "HUDEffects", "Активные эффекты", true);
        add("Interface", "HUDFriends", "Друзья и их онлайн", false);
        add("Interface", "HUDInventory", "Инвентарь на экране", false);
        add("Interface", "HUDIsland", "Остров, PvP, музыка, FPS", true);
        add("Interface", "HUDKeyBinds", "Активные бинды", true);
        add("Interface", "HUDKeyStrokes", "WASD, пробел и мышь", false);
        add("Interface", "HUDTarget", "Здоровье и броня цели", false);
        add("Interface", "HUDTotems", "Количество тотемов", false);
        add("Helper", "FPSCounter", "Счётчик кадров", true);
        add("Helper", "CPSCounter", "Счётчик кликов", false);
        add("Helper", "Keystrokes", "Отображение нажатых клавиш", false);
        add("Visuals", "FullBright", "Яркость в темноте", false);
        add("Visuals", "Weather", "Отображение погоды", false);
        add("Other", "SmoothButtons", "Плавные кнопки меню", true);
        add("Other", "SmoothChat", "Плавный чат", true);
        add("Other", "SmoothContainers", "Плавное открытие окон", true);
    }

    private void add(String category, String name, String description, boolean enabled) {
        ModuleManager.setEnabled(name, enabled);\n        features.add(new Feature(category, name, description, enabled));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x78060912);
        panelWidth = Math.min(440, width - 16);
        panelHeight = Math.min(390, height - 16);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, PANEL);
        g.fill(panelLeft, panelTop, panelLeft + 3, panelTop + panelHeight, PURPLE);

        g.drawString(font, "GazyavaVisual", panelLeft + 13, panelTop + 10, 0xFFFFFFFF, false);
        g.drawString(font, "v0.2.0", panelLeft + 13, panelTop + 22, MUTED, false);

        int sideWidth = 105;
        g.fill(panelLeft + 7, panelTop + 39, panelLeft + sideWidth, panelTop + panelHeight - 8, 0x66252A3A);
        g.drawString(font, "⌕  Поиск", panelLeft + 13, panelTop + 48, MUTED, false);
        g.drawString(font, "Функции", panelLeft + 13, panelTop + 65, 0xFF737C91, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelTop + 78 + i * 24;
            boolean selected = selectedCategory.equals(CATEGORIES[i]);
            if (selected) g.fill(panelLeft + 10, y - 4, panelLeft + sideWidth - 5, y + 15, PURPLE);
            g.drawString(font, CATEGORIES[i], panelLeft + 17, y, 0xFFFFFFFF, false);
        }
        g.drawString(font, "Configs", panelLeft + 17, panelTop + panelHeight - 42, MUTED, false);
        g.drawString(font, "Инструменты", panelLeft + 17, panelTop + panelHeight - 28, MUTED, false);

        int contentX = panelLeft + sideWidth + 12;
        int contentY = panelTop + 43;
        int contentWidth = panelWidth - sideWidth - 20;
        g.drawString(font, "◉ " + selectedCategory, contentX, panelTop + 13, 0xFFFFFFFF, false);

        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        int cardGap = 5;
        int cardWidth = (contentWidth - cardGap) / 2;
        int cardHeight = 32;
        int rowGap = 5;
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 22 - contentY) / (cardHeight + rowGap));
        int maxScroll = Math.max(0, (int)Math.ceil(visible.size() / 2.0) - rowsVisible);
        scroll = Math.min(scroll, maxScroll);

        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2;
            int row = i / 2 - scroll;
            if (row < 0 || row >= rowsVisible) continue;
            Feature f = visible.get(i);\n            f.enabled = ModuleManager.isEnabled(f.name);
            int x = contentX + col * (cardWidth + cardGap);
            int y = contentY + row * (cardHeight + rowGap);
            g.fill(x, y, x + cardWidth, y + cardHeight, CARD);
            g.drawString(font, f.name, x + 7, y + 5, 0xFFF3F4FA, false);
            g.drawString(font, f.description, x + 7, y + 18, MUTED, false);
            int sx = x + cardWidth - 21;
            g.fill(sx, y + 11, sx + 14, y + 20, f.enabled ? PURPLE : 0xFF626879);
            int knob = f.enabled ? sx + 7 : sx + 1;
            g.fill(knob, y + 12, knob + 6, y + 19, 0xFFFFFFFF);
        }
        if (maxScroll > 0) {
            g.drawString(font, "Колесо мыши — прокрутка", contentX, panelTop + panelHeight - 14, MUTED, false);
        } else {
            g.drawString(font, "Right Shift  •  Закрыть", panelLeft + 12, panelTop + panelHeight - 19, MUTED, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelTop + 74 + i * 24;
            if (mx >= panelLeft + 10 && mx <= panelLeft + 100 && my >= y - 4 && my <= y + 15) {
                selectedCategory = CATEGORIES[i];
                scroll = 0;
                return true;
            }
        }
        int sideWidth = 105;
        int contentX = panelLeft + sideWidth + 12;
        int contentY = panelTop + 43;
        int contentWidth = panelWidth - sideWidth - 20;
        int cardGap = 5, cardWidth = (contentWidth - cardGap) / 2, cardHeight = 32, rowGap = 5;
        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 22 - contentY) / (cardHeight + rowGap));
        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2, row = i / 2 - scroll;
            if (row < 0 || row >= rowsVisible) continue;
            int x = contentX + col * (cardWidth + cardGap), y = contentY + row * (cardHeight + rowGap);
            if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + cardHeight) {
                visible.get(i).enabled = ModuleManager.toggle(visible.get(i).name);
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int count = (int)Math.ceil(features.stream().filter(f -> f.category.equals(selectedCategory)).count() / 2.0);
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 22 - (panelTop + 43)) / 37);
        int max = Math.max(0, count - rowsVisible);
        scroll = Math.max(0, Math.min(max, scroll - (int)Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static final class Feature {
        private final String category, name, description;
        private boolean enabled;
        private Feature(String category, String name, String description, boolean enabled) {
            this.category = category; this.name = name; this.description = description; this.enabled = enabled;
        }
    }
}
