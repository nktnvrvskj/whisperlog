package net.data.whisperlog;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * Простое GUI меню для WhisperLog.
 * Открывается по пользовательской клавише (можно переназначить в настройках Minecraft).
 */
@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(modid = "whisperlog", value = Dist.CLIENT)
public class GuiMenu extends Screen {

    // 🔹 Minecraft
    private final Minecraft minecraft = Minecraft.getInstance();
    private EditBox countInput;

    // 🔹 Назначение клавиши (отображается в настройках управления)
    public static final KeyMapping OPEN_MENU_KEY = new KeyMapping(
            "key.whisperlog.open_menu",        // Внутреннее имя
            GLFW.GLFW_KEY_G,                   // Клавиша по умолчанию (можно поменять в игре)
            "key.categories.whisperlog"        // Категория в настройках
    );

    public GuiMenu() {
        super(Component.literal("WhisperLog GUI"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Поле для ввода количества блоков
        this.countInput = new EditBox(this.font, centerX - 75, centerY - 80, 150, 20, Component.literal("Количество"));
        this.countInput.setValue("50"); // Значение по умолчанию
        this.countInput.setFilter(s -> s.matches("\\d*")); // Только цифры
        this.addRenderableWidget(countInput);

        // 👁 Запуск Null0
        this.addRenderableWidget(Button.builder(Component.literal("👁 Запустить Null0"), button -> {
            runCommand("spawnnull0");
        }).bounds(centerX - 75, centerY - 30, 150, 20).build());

        // 🪧 Запуск Steam Signs
        this.addRenderableWidget(Button.builder(Component.literal("🪧 Показать Steam Signs"), button -> {
            runCommand("steamSigns");
        }).bounds(centerX - 75, centerY, 150, 20).build());

        // 🔴 Создать ErrorBlock'и
        this.addRenderableWidget(Button.builder(Component.literal("🔴 Error'и"), button -> {
            createErrorBlocks();
        }).bounds(centerX - 75, centerY + 30, 150, 20).build());

        // ❌ Закрыть меню
        this.addRenderableWidget(Button.builder(Component.literal("❌ Закрыть меню"), button -> {
            minecraft.setScreen(null);
        }).bounds(centerX - 75, centerY + 60, 150, 20).build());
    }

    private void runCommand(String command) {
        LocalPlayer player = minecraft.player;
        if (player != null) {
            player.connection.sendCommand(command);
            player.displayClientMessage(Component.literal("Выполнена команда: /" + command), true);
        }
    }

    private void createErrorBlocks() {
        LocalPlayer player = minecraft.player;
        if (player != null) {
            try {
                String countText = countInput.getValue().trim();
                if (countText.isEmpty()) {
                    player.displayClientMessage(Component.literal("❌ Введите количество"), true);
                    return;
                }
                
                int count = Integer.parseInt(countText);
                if (count < 1) {
                    player.displayClientMessage(Component.literal("❌ Количество должно быть больше 0"), true);
                    return;
                }
                if (count > 1000) {
                    player.displayClientMessage(Component.literal("❌ Максимальное количество: 1000"), true);
                    return;
                }
                
                // Выполняем команду errorblocks
                player.connection.sendCommand("errorblocks " + count);
                player.displayClientMessage(Component.literal("🔴 Создано " + count + " ErrorBlock'ов"), true);
                minecraft.setScreen(null); // Закрываем меню после выполнения
                
            } catch (NumberFormatException e) {
                player.displayClientMessage(Component.literal("❌ Введите корректное число"), true);
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        // Прозрачная подложка
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
        
        // Заголовок
        guiGraphics.drawCenteredString(this.font, "WhisperLog Menu",
                this.width / 2, this.height / 2 - 100, 0xFFFFFF);
        
        // Подпись для поля ввода
        guiGraphics.drawCenteredString(this.font, "Количество:",
                this.width / 2, this.height / 2 - 95, 0xCCCCCC);
        
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // 🔹 Регистрируем клавишу в настройках Minecraft
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_MENU_KEY);
    }

    // 🔹 Открываем GUI при нажатии клавиши
    @SubscribeEvent
    public static void onKeyPress(InputEvent.Key event) {
        if (OPEN_MENU_KEY.consumeClick()) {
            Minecraft.getInstance().setScreen(new GuiMenu());
        }
    }
}