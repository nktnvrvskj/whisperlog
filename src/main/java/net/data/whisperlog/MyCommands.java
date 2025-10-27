package net.data.whisperlog;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;

@Mod.EventBusSubscriber
public class MyCommands {

    @SubscribeEvent
    public static void onCommandRegister(RegisterCommandsEvent event) {
        // Команда для установки Python
        event.getDispatcher().register(
                Commands.literal("initpy")
                        .executes(ctx -> {
                            try {
                                FileInstaller.installPythonExe();
                                ctx.getSource().sendSuccess(() -> Component.literal("установлен!"), false);
                            } catch (Exception e) {
                                ctx.getSource().sendFailure(Component.literal("Ошибка: " + e.getMessage()));
                            }
                            return 1;
                        })
        );

        // Команда для запуска Python с двумя аргументами
        event.getDispatcher().register(
                Commands.literal("runpy")
                        .then(Commands.argument("arg1", StringArgumentType.string())
                                .then(Commands.argument("arg2", StringArgumentType.string())
                                        .executes(ctx -> {
                                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                                            try {
                                                String arg1 = StringArgumentType.getString(ctx, "arg1");
                                                String arg2 = StringArgumentType.getString(ctx, "arg2");
                                                String output = PythonExecutor.runPythonExe(arg1, arg2);
                                                player.sendSystemMessage(Component.literal("Вывод:\n" + output));
                                            } catch (Exception e) {
                                                player.sendSystemMessage(Component.literal("Ошибка: " + e.getMessage()));
                                                e.printStackTrace();
                                            }
                                            return 1;
                                        })
                                )
                        )
        );
    }
}
