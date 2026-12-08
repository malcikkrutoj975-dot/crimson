package com.example.crimsonstorm.client;

import com.example.crimsonstorm.CrimsonStormClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class CrimsonSleeveScreen extends Screen {
    private static final String[] ABILITY_KEYS = {"storm", "blitz", "redline", "wave", "cataclysm", "timestop"};
    private static final String[] ABILITY_LABELS = {
            "§c[R] Кровавый Шторм",
            "§c[G] Багровый Блиц-Шаг",
            "§c[Z] Кибер-Разгон: Красная Линия",
            "§c[B] Багровый Импульс-Разрез",
            "§4[V] Ульта: Багровый Катаклизм",
            "§4§l[X] Остановка Времени (10с)"
    };
    private static final String[] ABILITY_DESCS = {
            "Двуспиральный вихрь + волны рассечения вокруг тебя",
            "Мгновенный рывок за спину цели + багровый разрез",
            "Кибер-разгон: ускорение, сила, прыжок и кольца энергии",
            "Серия дальнобойных багрово-неоновых импульсных разрезов",
            "Ульта: столб багровой энергии, спираль и ударные кольца",
            "Заморозка времени на 10 секунд в стиле Сандевистана"
    };

    public CrimsonSleeveScreen() {
        super(Text.literal("CRIMSON STORM // OS v14"));
    }

    @Override
    protected void init() {
        int panelW = Math.min(420, this.width - 24);
        int panelH = Math.min(230, this.height - 24);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        int btnW = (panelW - 36) / 2;
        int btnH = 22;
        int startY = top + 34;

        for (int i = 0; i < ABILITY_KEYS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int bx = left + 12 + col * (btnW + 12);
            int by = startY + row * 44;

            final String actionId = ABILITY_KEYS[i];
            this.addDrawableChild(ButtonWidget.builder(Text.literal(ABILITY_LABELS[i]), button -> {
                CrimsonStormClient.triggerAbilityFromUi(actionId);
                this.close();
            }).dimensions(bx, by, btnW, btnH).build());
        }

        int bottomY = top + panelH - 30;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("§cСнять / Переключить Рукавник"), button -> {
            CrimsonStormClient.toggleEquipFromUi();
            this.close();
        }).dimensions(left + 12, bottomY, (panelW - 36) / 2, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("§7Закрыть [ESC]"), button -> this.close())
                .dimensions(left + 24 + (panelW - 36) / 2, bottomY, (panelW - 36) / 2, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelW = Math.min(420, this.width - 24);
        int panelH = Math.min(230, this.height - 24);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        context.fill(0, 0, this.width, this.height, 0x88050508);
        context.fill(left - 2, top - 2, left + panelW + 2, top + panelH + 2, 0xFFFF142E);
        context.fill(left, top, left + panelW, top + panelH, 0xF00B0B10);
        context.fill(left, top, left + panelW, top + 24, 0xFF1A070C);
        context.fill(left, top + 23, left + panelW, top + 24, 0xFFFF142E);

        context.drawTextWithShadow(this.textRenderer, Text.literal("§4§lCRIMSON STORM // §cРУКАВНИК АВТОМЕЙЛА"), left + 12, top + 8, 0xFFFFFF);

        int btnW = (panelW - 36) / 2;
        int startY = top + 34;
        for (int i = 0; i < ABILITY_DESCS.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int bx = left + 12 + col * (btnW + 12);
            int descY = startY + row * 44 + 25;
            context.drawTextWithShadow(this.textRenderer, Text.literal("§7" + ABILITY_DESCS[i]), bx + 2, descY, 0xB8B8C2);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
