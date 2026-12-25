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
    private static final int PANEL = 0xE9121520;
    private static final int CARD = 0xB8222735;
    private static final int MUTED = 0xFF9AA1B5;
    private static final String[] CATEGORIES = {"Interface", "Helper", "Visuals"};

    private final List<Feature> features = new ArrayList<>();
    private String selectedCategory = "Interface";
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int scroll;
    private String settingsModule = null;

    public GazyavaScreen() {
        super(Component.literal("Gazyava Visuals"));
        add("Interface", "HUDArmor", "Прочность брони", false);
        add("Interface", "HUDCooldowns", "Кулдауны предметов", false);
        add("Interface", "HUDCoordinates", "Ваши координаты", false);
        add("Interface", "HUDEffects", "Активные эффекты", false);
        add("Interface", "HUDInventory", "Инвентарь на экране", false);
        add("Interface", "HUDIsland", "Панель Gazyava и FPS", false);
        add("Interface", "HUDKeyBinds", "Активные бинды", false);
        add("Interface", "HUDKeyStrokes", "WASD, пробел и мышь", false);
        add("Interface", "HUDTarget", "Закреплённая карточка цели", false);
        add("Interface", "HUDTotems", "Количество тотемов", false);
        add("Helper", "FPSCounter", "Счётчик кадров", false);
        add("Helper", "CPSCounter", "Счётчик кликов", false);
        add("Helper", "Keystrokes", "Отображение нажатых клавиш", false);
        add("Visuals", "FullBright", "Яркость: ПКМ уровень · СКМ бинд", false);
        add("Visuals", "Weather", "Отображение погоды", false);
        add("Visuals", "Trails", "Частицы-след за движением игрока", false);
        add("Visuals", "HUDCompass", "Компас и стороны света", false);
        add("Visuals", "HUDSpeed", "Скорость движения игрока", false);
        add("Visuals", "HUDDirection", "Направление взгляда", false);
        add("Visuals", "TargetESP", "Обводка выбранной цели", false);
    }

    private void add(String category, String name, String description, boolean enabled) {
        ModuleManager.setDefault(name, enabled);
        features.add(new Feature(category, name, description, enabled));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0xE9060812);
        for (int i = 0; i < 7; i++) {
            int bandY = (int)((System.currentTimeMillis() / 35 + i * 73) % Math.max(1, height));
            g.fill(0, bandY, width, bandY + 1, 0x183F1B70);
        }
        g.fill(0, 0, width, 2, 0xAA7D35D8);
        g.fill(0, height - 2, width, height, 0xAA7D35D8);
        long now = System.currentTimeMillis();
        float pulse = (float)(0.5 + 0.5 * Math.sin(now / 420.0));
        int glow = 0xFF000000 | ((int)(125 + 35 * pulse) << 16) | ((int)(55 + 35 * pulse) << 8) | 255;
        panelWidth = Math.min(560, Math.max(300, width - 24));
        panelHeight = Math.min(430, Math.max(260, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        g.fill(panelLeft - 4, panelTop - 4, panelLeft + panelWidth + 4, panelTop + panelHeight + 4, 0x263F1B70);
        g.fill(panelLeft - 2, panelTop - 2, panelLeft + panelWidth + 2, panelTop + panelHeight + 2, glow);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, PANEL);
        g.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 2, 0xFF9B4DFF);
        g.fill(panelLeft, panelTop, panelLeft + 3, panelTop + panelHeight, glow);

        g.drawString(font, "G A Z Y A V A   V I S U A L S", panelLeft + 16, panelTop + 9, 0xFFFFFFFF, false);
        g.drawString(font, "CLIENT MENU  /  MINECRAFT 1.21.11", panelLeft + 16, panelTop + 23, 0xFFB7A1D8, false);
        g.drawString(font, "RIGHT SHIFT  ·  CLOSE", panelLeft + panelWidth - 142, panelTop + 16, MUTED, false);
        g.fill(panelLeft + 10, panelTop + 35, panelLeft + panelWidth - 10, panelTop + 36, 0x669B4DFF);

        int sideWidth = Math.min(126, Math.max(88, panelWidth / 4));
        g.fill(panelLeft + 7, panelTop + 39, panelLeft + sideWidth, panelTop + panelHeight - 8, 0x88303950);
        g.fill(panelLeft + 12, panelTop + 45, panelLeft + sideWidth - 8, panelTop + 64, 0xAA111827);
        g.fill(panelLeft + sideWidth, panelTop + 42, panelLeft + sideWidth + 1, panelTop + panelHeight - 12, 0x559B4DFF);
        g.drawString(font, "⌕  МОДУЛИ", panelLeft + 18, panelTop + 51, MUTED, false);
        g.drawString(font, "РАЗДЕЛЫ", panelLeft + 16, panelTop + 72, 0xFF737C91, false);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelTop + 86 + i * 27;
            boolean selected = selectedCategory.equals(CATEGORIES[i]);
            if (selected) g.fill(panelLeft + 10, y - 4, panelLeft + sideWidth - 5, y + 15, PURPLE);
            g.drawString(font, CATEGORIES[i], panelLeft + 17, y, 0xFFFFFFFF, false);
        }
        g.drawString(font, "Configs", panelLeft + 17, panelTop + panelHeight - 42, MUTED, false);
        g.drawString(font, "Инструменты", panelLeft + 17, panelTop + panelHeight - 28, MUTED, false);

        int contentX = panelLeft + sideWidth + 16;
        int contentY = panelTop + 48;
        int contentWidth = Math.max(120, panelWidth - sideWidth - 26);
        g.drawString(font, "◉ " + selectedCategory, contentX, panelTop + 13, 0xFFFFFFFF, false);

        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        int cardGap = 5;
        int cardWidth = (contentWidth - cardGap) / 2;
        int cardHeight = 38;
        int rowGap = 7;
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 30 - contentY) / (cardHeight + rowGap));
        int maxScroll = Math.max(0, (int)Math.ceil(visible.size() / 2.0) - rowsVisible);
        scroll = Math.min(scroll, maxScroll);

        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2;
            int row = i / 2 - scroll;
            if (row < 0 || row >= rowsVisible) continue;
            Feature f = visible.get(i);
            f.enabled = ModuleManager.isEnabled(f.name);
            int x = contentX + col * (cardWidth + cardGap);
            int y = contentY + row * (cardHeight + rowGap);
            g.fill(x - 1, y - 1, x + cardWidth + 1, y + cardHeight + 1, f.enabled ? 0x669B4DFF : 0x333C4558);
            g.fill(x, y, x + cardWidth, y + cardHeight, f.enabled ? 0xD51B1728 : CARD);
            g.fill(x, y, x + 2, y + cardHeight, f.enabled ? 0xFFB66CFF : 0xFF4A5264);
            g.drawString(font, f.name, x + 7, y + 7, 0xFFF3F4FA, false);
            g.drawString(font, f.name.equals("FullBright") ? "Яркость " + FullBrightSettings.getIntensity() + "% · ПКМ" : f.description, x + 7, y + 22, MUTED, false);
            String bindLabel = BindManager.isWaiting() && BindManager.waitingFor().equals(f.name) ? "Нажми клавишу..." : "BIND: " + BindManager.keyName(BindManager.get(f.name));
            g.drawString(font, bindLabel, x + 7, y + 31, 0xFF858DA0, false);
            int sx = x + cardWidth - 21;
            g.fill(sx, y + 14, sx + 18, y + 25, f.enabled ? PURPLE : 0xFF626879);
            int knob = f.enabled ? sx + 10 : sx + 2;
            g.fill(knob, y + 15, knob + 7, y + 24, 0xFFFFFFFF);
        }
        if (settingsModule != null) {
            if (settingsModule.equals("Trails")) {
                int bx = panelLeft + panelWidth - 230, by = panelTop + panelHeight - 120;
                g.fill(bx, by, bx + 216, by + 110, 0xF20B1020);
                g.fill(bx, by, bx + 216, by + 2, PURPLE);
                g.drawString(font, "GAZYAVA TRAIL", bx + 10, by + 9, 0xFFFFFFFF, false);
                g.drawString(font, "GAZYAVA", bx + 10, by + 30, 0xFFB88BFF, false);
                g.drawString(font, "Цвет букв: " + TrailsSettings.colorName() + "  (ЛКМ)", bx + 10, by + 52, 0xFFFFB8C0, false);
                g.drawString(font, "16 цветов · ПКМ закрыть", bx + 10, by + 76, MUTED, false);
                g.drawString(font, "Надпись появляется при ходьбе", bx + 10, by + 92, MUTED, false);
            } else {
            int bx = panelLeft + panelWidth - 230, by = panelTop + panelHeight - 105;
            g.fill(bx, by, bx + 216, by + 94, 0xF20B1020);
            g.drawString(font, "HUD: " + settingsModule, bx + 10, by + 9, 0xFFFFFFFF, false);
            g.drawString(font, "Размер: " + HudStyleSettings.scale(settingsModule) + "%   [-] [+]", bx + 10, by + 29, 0xFFE5E8F2, false);
            g.drawString(font, "Прозрачность: " + HudStyleSettings.opacity(settingsModule) + "%   [-] [+]", bx + 10, by + 48, 0xFFE5E8F2, false);
            g.drawString(font, "ЛКМ слева/справа — уменьшить/увеличить", bx + 10, by + 70, MUTED, false);
            }
        }
        int enabledCount = (int)features.stream().filter(f -> ModuleManager.isEnabled(f.name)).count();
        g.fill(contentX, panelTop + panelHeight - 27, panelLeft + panelWidth - 12, panelTop + panelHeight - 26, 0x669B4DFF);
        g.drawString(font, "ACTIVE: " + enabledCount + " / " + features.size(), contentX, panelTop + panelHeight - 17, 0xFFB66CFF, false);
        g.drawString(font, "ЛКМ ВКЛ/ВЫКЛ   ·   ПКМ НАСТРОЙКИ   ·   СКМ БИНД", contentX + 104, panelTop + panelHeight - 17, MUTED, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() == 2) {
            Feature selected = featureAt(mx, my);
            if (selected != null) { BindManager.begin(selected.name); return true; }
            return super.mouseClicked(click, doubled);
        }
        if (click.button() == 1) {
            if (settingsModule != null) { settingsModule = null; return true; }
            Feature selected = featureAt(mx, my);
            if (selected != null && (selected.category.equals("Interface") || selected.category.equals("Helper") || selected.name.equals("Trails"))) { settingsModule = selected.name; return true; }
            if (selected != null && selected.name.equals("FullBright")) { FullBrightSettings.cycle(); return true; }
            return super.mouseClicked(click, doubled);
        }
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        if (mx < panelLeft || mx > panelLeft + panelWidth || my < panelTop || my > panelTop + panelHeight) return true;
        if (settingsModule != null) {
            if (settingsModule.equals("Trails")) {
                int bx = panelLeft + panelWidth - 230, by = panelTop + panelHeight - 120;
                if (mx >= bx && mx <= bx + 216 && my >= by + 20 && my <= by + 70) { TrailsSettings.cycleColor(); return true; }
                if (mx >= bx && mx <= bx + 216 && my >= by && my <= by + 110) return true;
            }
            int bx = panelLeft + panelWidth - 230, by = panelTop + panelHeight - 105;
            if (mx >= bx && mx <= bx + 216 && my >= by + 23 && my <= by + 42) { HudStyleSettings.changeScale(settingsModule, mx < bx + 108 ? -5 : 5); return true; }
            if (mx >= bx && mx <= bx + 216 && my >= by + 43 && my <= by + 62) { HudStyleSettings.changeOpacity(settingsModule, mx < bx + 108 ? -5 : 5); return true; }
            if (mx >= bx && mx <= bx + 216 && my >= by && my <= by + 94) return true;
        }
        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = panelTop + 82 + i * 27;
            if (mx >= panelLeft + 10 && mx <= panelLeft + 100 && my >= y - 4 && my <= y + 15) {
                selectedCategory = CATEGORIES[i];
                scroll = 0;
                return true;
            }
        }
        int sideWidth = Math.min(126, Math.max(88, panelWidth / 4));
        int contentX = panelLeft + sideWidth + 16;
        int contentY = panelTop + 48;
        int contentWidth = Math.max(120, panelWidth - sideWidth - 26);
        int cardGap = 5, cardWidth = (contentWidth - cardGap) / 2, cardHeight = 38, rowGap = 7;
        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 30 - contentY) / (cardHeight + rowGap));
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

    private Feature featureAt(double mx, double my) {
        int sideWidth = Math.min(126, Math.max(88, panelWidth / 4)), contentX = panelLeft + sideWidth + 16, contentY = panelTop + 48;
        int contentWidth = Math.max(120, panelWidth - sideWidth - 26), cardGap = 5;
        int cardWidth = (contentWidth - cardGap) / 2, cardHeight = 38, rowGap = 7;
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 30 - contentY) / (cardHeight + rowGap));
        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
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
        int count = (int)Math.ceil(features.stream().filter(f -> f.category.equals(selectedCategory)).count() / 2.0);
        int rowsVisible = Math.max(1, (panelTop + panelHeight - 22 - (panelTop + 48)) / 45);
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
