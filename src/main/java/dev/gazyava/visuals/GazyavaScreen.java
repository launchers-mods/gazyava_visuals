package dev.gazyava.visuals;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.ArrayList;
import java.util.List;

public final class GazyavaScreen extends Screen {
    private static final int PURPLE = 0xFF9B4DFF;
    private static final int PANEL = 0xE8171A27;
    private static final int CARD = 0xCC222637;
    private static final int MUTED = 0xFF9AA1B5;

    private final List<Feature> features = new ArrayList<>();
    private String selectedCategory = "Interface";
    private int panelLeft;
    private int panelTop;
    private final int panelWidth = 720;
    private final int panelHeight = 430;

    public GazyavaScreen() {
        super(Component.literal("Gazyava Visuals"));
        add("Interface", "ChatTime", "Показывает время сообщений в чате", false);
        add("Interface", "HUDArmor", "Показывает прочность брони", false);
        add("Interface", "HUDCoordinates", "Показывает ваши координаты", true);
        add("Interface", "HUDEffects", "Показывает активные эффекты", true);
        add("Interface", "HUDCooldowns", "Показывает кулдауны предметов", false);
        add("Interface", "HUDInventory", "Показывает инвентарь на экране", false);
        add("Interface", "HUDTarget", "Показывает здоровье и броню цели", false);
        add("Visuals", "FullBright", "Улучшенная видимость в темноте", false);
        add("Visuals", "Weather", "Настройки отображения погоды", false);
        add("Helper", "FPSCounter", "Показывает частоту кадров", true);
        add("Helper", "Keystrokes", "Отображает нажатия клавиш", false);
        add("Helper", "CPSCounter", "Считает клики мыши", false);
        add("Other", "SmoothAnimations", "Плавные анимации интерфейса", true);
    }

    private void add(String category, String name, String description, boolean enabled) {
        features.add(new Feature(category, name, description, enabled));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x99070A12);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, PANEL);
        graphics.fill(panelLeft, panelTop, panelLeft + 5, panelTop + panelHeight, PURPLE);
        graphics.drawString(font, "Gazyava Visuals", panelLeft + 22, panelTop + 18, 0xFFFFFFFF, false);
        graphics.drawString(font, "v0.1.0  •  FABRIC 1.21.11", panelLeft + 22, panelTop + 34, MUTED, false);

        int sideWidth = 175;
        graphics.fill(panelLeft + 12, panelTop + 58, panelLeft + sideWidth, panelTop + panelHeight - 14, 0x55252A3A);
        String[] categories = {"Interface", "Visuals", "Helper", "Other"};
        for (int i = 0; i < categories.length; i++) {
            int y = panelTop + 75 + i * 38;
            boolean selected = selectedCategory.equals(categories[i]);
            if (selected) {
                graphics.fill(panelLeft + 20, y - 6, panelLeft + sideWidth - 8, y + 22, PURPLE);
            }
            graphics.drawString(font, categories[i], panelLeft + 32, y + 2, 0xFFFFFFFF, false);
        }

        graphics.drawString(font, selectedCategory, panelLeft + sideWidth + 18, panelTop + 67, 0xFFFFFFFF, false);
        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        int contentX = panelLeft + sideWidth + 18;
        int contentY = panelTop + 94;
        int cardWidth = (panelWidth - sideWidth - 56) / 2;
        for (int i = 0; i < visible.size(); i++) {
            Feature feature = visible.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardWidth + 10);
            int y = contentY + row * 66;
            graphics.fill(x, y, x + cardWidth, y + 56, CARD);
            graphics.drawString(font, feature.name, x + 10, y + 9, 0xFFFFFFFF, false);
            graphics.drawString(font, feature.description, x + 10, y + 27, MUTED, false);
            int toggleColor = feature.enabled ? PURPLE : 0xFF626879;
            graphics.fill(x + cardWidth - 34, y + 19, x + cardWidth - 10, y + 33, toggleColor);
            int knobX = feature.enabled ? x + cardWidth - 19 : x + cardWidth - 31;
            graphics.fill(knobX, y + 21, knobX + 10, y + 31, 0xFFFFFFFF);
        }

        graphics.drawString(font, "Right Shift  •  Закрыть меню", panelLeft + 22,
                panelTop + panelHeight - 27, MUTED, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubled);

        String[] categories = {"Interface", "Visuals", "Helper", "Other"};
        for (int i = 0; i < categories.length; i++) {
            int y = panelTop + 69 + i * 38;
            if (mouseX >= panelLeft + 20 && mouseX <= panelLeft + 165
                    && mouseY >= y && mouseY <= y + 28) {
                selectedCategory = categories[i];
                return true;
            }
        }

        int sideWidth = 175;
        int contentX = panelLeft + sideWidth + 18;
        int contentY = panelTop + 94;
        int cardWidth = (panelWidth - sideWidth - 56) / 2;
        List<Feature> visible = features.stream().filter(f -> f.category.equals(selectedCategory)).toList();
        for (int i = 0; i < visible.size(); i++) {
            int col = i % 2;
            int row = i / 2;
            int x = contentX + col * (cardWidth + 10);
            int y = contentY + row * 66;
            if (mouseX >= x && mouseX <= x + cardWidth && mouseY >= y && mouseY <= y + 56) {
                visible.get(i).enabled = !visible.get(i).enabled;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class Feature {
        private final String category;
        private final String name;
        private final String description;
        private boolean enabled;

        private Feature(String category, String name, String description, boolean enabled) {
            this.category = category;
            this.name = name;
            this.description = description;
            this.enabled = enabled;
        }
    }
}
