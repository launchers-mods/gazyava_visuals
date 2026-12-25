package dev.gazyava.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class GazyavaScreen extends Screen {
    private static final int PURPLE = 0xFF9B4DFF;
    private static final int MUTED = 0xFF9AA1B5;
    private static final int PANEL = 0xF018172B;
    private static final int CARD = 0xD923293B;
    private static final String[] CATEGORIES = {"Interface", "Helper", "Visuals"};

    private final List<Feature> features = new ArrayList<>();
    private String selectedCategory = "Interface";
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int sideWidth, contentX, contentY, contentWidth, cardWidth, cardHeight, cardGap, rowGap, rowsVisible;
    private int scroll;
    private String settingsModule = null;

    public GazyavaScreen() {
        super(Component.literal("Gazyava Visuals"));
        add("Interface", "HUDArmor", "Прочность брони");
        add("Interface", "HUDCooldowns", "Кулдауны предметов");
        add("Interface", "HUDCoordinates", "Ваши координаты");
        add("Interface", "HUDEffects", "Активные эффекты");
        add("Interface", "HUDInventory", "Инвентарь на экране");
        add("Interface", "HUDIsland", "Панель Gazyava и FPS");
        add("Interface", "HUDKeyBinds", "Активные бинды");
        add("Interface", "HUDKeyStrokes", "WASD, пробел и мышь");
        add("Interface", "HUDTarget", "Закреплённая карточка цели");
        add("Interface", "HUDTotems", "Количество тотемов");
        add("Helper", "FPSCounter", "Счётчик кадров");
        add("Helper", "CPSCounter", "Счётчик кликов");
        add("Helper", "Keystrokes", "Отображение нажатых клавиш");
        add("Visuals", "FullBright", "Яркость: ПКМ уровень · СКМ бинд");
        add("Visuals", "Weather", "Отображение погоды");
        add("Visuals", "Trails", "Частицы-след за движением игрока");
        add("Visuals", "HUDCompass", "Компас и стороны света");
        add("Visuals", "HUDSpeed", "Скорость движения игрока");
        add("Visuals", "HUDDirection", "Направление взгляда");
        add("Visuals", "TargetESP", "Обводка выбранной цели");
    }

    private void add(String category, String name, String description) {
        ModuleManager.setDefault(name, false);
        features.add(new Feature(category, name, description));
    }

    private void layout() {
        panelWidth = Math.min(width - 36, Math.max(560, (int)(width * .91)));
        panelHeight = Math.min(height - 36, Math.max(390, (int)(height * .91)));
        panelWidth = Math.max(300, panelWidth);
        panelHeight = Math.max(260, panelHeight);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        sideWidth = Math.min(210, Math.max(142, panelWidth / 4));
        contentX = panelLeft + sideWidth + 28;
        contentY = panelTop + 88;
        contentWidth = Math.max(160, panelWidth - sideWidth - 54);
        cardGap = 9;
        cardWidth = (contentWidth - cardGap) / 2;
        cardHeight = Math.max(54, Math.min(66, panelHeight / 9));
        rowGap = 9;
        rowsVisible = Math.max(1, (panelTop + panelHeight - 66 - contentY) / (cardHeight + rowGap));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        layout();
        g.fill(0, 0, width, height, 0xB9060812);
        for (int i = 0; i < 9; i++) {
            int bandY = (int)((System.currentTimeMillis() / 42 + i * 91) % Math.max(1, height));
            g.fill(0, bandY, width, bandY + 1, 0x123F1B70);
        }

        float pulse = (float)(.5 + .5 * Math.sin(System.currentTimeMillis() / 430.0));
        int glow = 0xFF000000 | ((int)(126 + 35 * pulse) << 16) | ((int)(55 + 35 * pulse) << 8) | 255;
        g.fill(panelLeft - 5, panelTop - 5, panelLeft + panelWidth + 5, panelTop + panelHeight + 5, 0x263F1B70);
        g.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, glow);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, PANEL);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 5, PURPLE);
        g.fill(panelLeft, panelTop, panelLeft + 5, panelTop + panelHeight, PURPLE);
        g.fill(panelLeft + panelWidth - 3, panelTop, panelLeft + panelWidth, panelTop + panelHeight, 0xFF7135D1);
        g.fill(panelLeft, panelTop + panelHeight - 3, panelLeft + panelWidth, panelTop + panelHeight, 0xFF7135D1);

        // Logo and header
        int logoX = panelLeft + 30, logoY = panelTop + 20;
        g.fill(logoX, logoY + 1, logoX + 30, logoY + 31, 0xFF302047);
        g.fill(logoX + 2, logoY + 3, logoX + 28, logoY + 29, PURPLE);
        g.drawCenteredString(font, "G", logoX + 15, logoY + 10, 0xFFFFFFFF);
        g.drawString(font, "G A Z Y A V A   V I S U A L S", panelLeft + 68, panelTop + 19, 0xFFFFFFFF, false);
        g.drawString(font, "CLIENT MENU  /  MINECRAFT 1.21.11", panelLeft + 68, panelTop + 42, 0xFFC9B6E8, false);
        g.drawString(font, "RIGHT SHIFT  ·  CLOSE", panelLeft + panelWidth - 190, panelTop + 29, MUTED, false);
        g.fill(panelLeft + 22, panelTop + 70, panelLeft + panelWidth - 22, panelTop + 72, 0x779B4DFF);

        // Sidebar
        int sx = panelLeft + 16, sy = panelTop + 82, sb = panelLeft + sideWidth + 8;
        g.fill(sx, sy, sb, panelTop + panelHeight - 20, 0x88303950);
        g.fill(sx + 10, sy + 12, sb - 10, sy + 47, 0xAA111827);
        g.drawString(font, "⌕  МОДУЛИ", sx + 20, sy + 24, 0xFFD4D8E5, false);
        g.drawString(font, "РАЗДЕЛЫ", sx + 17, sy + 65, 0xFF858DA0, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = sy + 86 + i * 43;
            boolean selected = selectedCategory.equals(CATEGORIES[i]);
            if (selected) {
                g.fill(sx + 7, y - 7, sb - 10, y + 29, 0xFF9847F3);
                g.fill(sx + 7, y - 7, sx + 10, y + 29, 0xFFD7B4FF);
            }
            g.drawString(font, CATEGORIES[i], sx + 20, y + 4, selected ? 0xFFFFFFFF : 0xFFD2D5E0, false);
        }
        g.drawString(font, "Configs", sx + 18, panelTop + panelHeight - 62, MUTED, false);
        g.drawString(font, "Инструменты", sx + 18, panelTop + panelHeight - 39, MUTED, false);
        g.fill(sb, sy + 4, sb + 1, panelTop + panelHeight - 26, 0x559B4DFF);

        // Section heading and module cards
        g.drawString(font, "◉  " + selectedCategory, contentX, panelTop + 91, 0xFFF4F0FF, false);
        List<Feature> visible = visibleFeatures();
        int maxScroll = Math.max(0, (int)Math.ceil(visible.size() / 2.0) - rowsVisible);
        scroll = Math.min(scroll, maxScroll);
        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2, row = i / 2 - scroll;
            if (row < 0 || row >= rowsVisible) continue;
            Feature f = visible.get(i);
            f.enabled = ModuleManager.isEnabled(f.name);
            int x = contentX + col * (cardWidth + cardGap);
            int y = contentY + row * (cardHeight + rowGap);
            boolean hover = mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + cardHeight;
            g.fill(x - 1, y - 1, x + cardWidth + 1, y + cardHeight + 1, f.enabled ? 0xAA9B4DFF : 0x443C4558);
            g.fill(x, y, x + cardWidth, y + cardHeight, f.enabled ? 0xE51E1A30 : (hover ? 0xE02C3348 : CARD));
            g.fill(x, y, x + 3, y + cardHeight, f.enabled ? 0xFFB66CFF : 0xFF454E62);
            g.drawString(font, f.name, x + 13, y + 9, 0xFFF5F3FA, false);
            String desc = f.name.equals("FullBright") ? "Яркость " + FullBrightSettings.getIntensity() + "% · ПКМ" : f.description;
            g.drawString(font, desc, x + 13, y + 30, 0xFFB2B7C7, false);
            String bind = BindManager.isWaiting() && BindManager.waitingFor().equals(f.name) ? "Нажми клавишу..." : "BIND: " + BindManager.keyName(BindManager.get(f.name));
            g.drawString(font, bind, x + 13, y + cardHeight - 13, 0xFF858DA0, false);
            int tx = x + cardWidth - 35, ty = y + (cardHeight - 20) / 2;
            g.fill(tx, ty, tx + 29, ty + 20, f.enabled ? PURPLE : 0xFF626879);
            int knob = f.enabled ? tx + 16 : tx + 3;
            g.fill(knob, ty + 3, knob + 10, ty + 17, 0xFFFFFFFF);
        }

        if (settingsModule != null) drawSettings(g);
        int enabled = (int)features.stream().filter(f -> ModuleManager.isEnabled(f.name)).count();
        int footerY = panelTop + panelHeight - 49;
        g.fill(contentX, footerY - 9, panelLeft + panelWidth - 22, footerY - 8, 0x669B4DFF);
        g.drawString(font, "ACTIVE: " + enabled + " / " + features.size(), contentX, footerY + 5, 0xFFB66CFF, false);
        g.drawString(font, "ЛКМ ВКЛ   ·   ПКМ НАСТРОЙКИ   ·   СКМ БИНД", contentX + 165, footerY + 5, MUTED, false);
    }

    private List<Feature> visibleFeatures() {
        return features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
    }

    private void drawSettings(GuiGraphics g) {
        int bx = panelLeft + panelWidth - 270, by = panelTop + panelHeight - 166;
        g.fill(bx - 2, by - 2, bx + 250, by + 142, 0xF20B1020);
        g.fill(bx - 2, by - 2, bx + 250, by + 1, PURPLE);
        if (settingsModule.equals("Trails")) {
            g.drawString(font, "GAZYAVA TRAIL", bx + 12, by + 12, 0xFFFFFFFF, false);
            g.drawString(font, "GAZYAVA", bx + 12, by + 39, 0xFFB88BFF, false);
            g.drawString(font, "Цвет букв: " + TrailsSettings.colorName() + "  (ЛКМ)", bx + 12, by + 67, 0xFFFFB8C0, false);
            g.drawString(font, "16 цветов · ПКМ закрыть", bx + 12, by + 93, MUTED, false);
            g.drawString(font, "Надпись появляется при ходьбе", bx + 12, by + 116, MUTED, false);
        } else {
            g.drawString(font, "HUD: " + settingsModule, bx + 12, by + 13, 0xFFFFFFFF, false);
            g.drawString(font, "Размер: " + HudStyleSettings.scale(settingsModule) + "%   [-] [+]", bx + 12, by + 43, 0xFFE5E8F2, false);
            g.drawString(font, "Прозрачность: " + HudStyleSettings.opacity(settingsModule) + "%   [-] [+]", bx + 12, by + 70, 0xFFE5E8F2, false);
            g.drawString(font, "ЛКМ слева/справа — изменить", bx + 12, by + 104, MUTED, false);
            if (settingsModule.equals("HUDTarget")) g.drawString(font, "Позиция: двигай в чате мышью", bx + 12, by + 124, 0xFFB88BFF, false);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        layout();
        double mx = click.x(), my = click.y();
        if (click.button() == 2) {
            Feature f = featureAt(mx, my);
            if (f != null) { BindManager.begin(f.name); return true; }
            return super.mouseClicked(click, doubled);
        }
        if (click.button() == 1) {
            if (settingsModule != null) { settingsModule = null; return true; }
            Feature f = featureAt(mx, my);
            if (f != null && (f.category.equals("Interface") || f.category.equals("Helper") || f.name.equals("Trails"))) { settingsModule = f.name; return true; }
            if (f != null && f.name.equals("FullBright")) { FullBrightSettings.cycle(); return true; }
            return super.mouseClicked(click, doubled);
        }
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        if (mx < panelLeft || mx > panelLeft + panelWidth || my < panelTop || my > panelTop + panelHeight) return true;
        if (settingsModule != null) {
            int bx = panelLeft + panelWidth - 270, by = panelTop + panelHeight - 166;
            if (settingsModule.equals("Trails") && mx >= bx && mx <= bx + 250 && my >= by + 30 && my <= by + 85) { TrailsSettings.cycleColor(); return true; }
            if (mx >= bx && mx <= bx + 250 && my >= by + 35 && my <= by + 61) { HudStyleSettings.changeScale(settingsModule, mx < bx + 125 ? -5 : 5); return true; }
            if (mx >= bx && mx <= bx + 250 && my >= by + 62 && my <= by + 90) { HudStyleSettings.changeOpacity(settingsModule, mx < bx + 125 ? -5 : 5); return true; }
            if (mx >= bx - 2 && mx <= bx + 250 && my >= by - 2 && my <= by + 142) return true;
        }
        int sx = panelLeft + 16, sb = panelLeft + sideWidth + 8, sy = panelTop + 82;
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = sy + 86 + i * 43;
            if (mx >= sx + 7 && mx <= sb - 10 && my >= y - 7 && my <= y + 29) {
                selectedCategory = CATEGORIES[i]; scroll = 0; settingsModule = null; return true;
            }
        }
        Feature f = featureAt(mx, my);
        if (f != null) { f.enabled = ModuleManager.toggle(f.name); return true; }
        return true;
    }

    private Feature featureAt(double mx, double my) {
        List<Feature> visible = visibleFeatures();
        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2, row = i / 2 - scroll;
            if (row < 0 || row >= rowsVisible) continue;
            int x = contentX + col * (cardWidth + cardGap), y = contentY + row * (cardHeight + rowGap);
            if (mx >= x && mx <= x + cardWidth && my >= y && my <= y + cardHeight) return visible.get(i);
        }
        return null;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (BindManager.isWaiting()) {
            int key = event.key();
            if (key == 256) BindManager.cancel();
            else BindManager.set(BindManager.waitingFor(), key);
            return true;
        }
        if (event.key() == 256 && settingsModule != null) { settingsModule = null; return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        layout();
        int count = (int)Math.ceil(visibleFeatures().size() / 2.0);
        int max = Math.max(0, count - rowsVisible);
        scroll = Math.max(0, Math.min(max, scroll - (int)Math.signum(verticalAmount)));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static final class Feature {
        private final String category, name, description;
        private boolean enabled;
        private Feature(String category, String name, String description) {
            this.category = category; this.name = name; this.description = description;
        }
    }
}
