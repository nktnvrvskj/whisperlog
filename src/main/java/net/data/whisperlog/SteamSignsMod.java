package net.data.whisperlog;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class SteamSignsMod {

    public SteamSignsMod() {
        IEventBus bus = MinecraftForge.EVENT_BUS;
        bus.register(this);
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        new SteamSignsMod();
    }

    @SubscribeEvent
    public void onCommandRegister(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("steamSigns")
                        .executes(this::spawnSteamSigns)
        );
    }

    private int spawnSteamSigns(CommandContext<CommandSourceStack> context) {
        Player player;
        try {
            player = context.getSource().getPlayerOrException();
        } catch (Exception e) {
            context.getSource().sendSuccess(() ->
                    Component.literal("Эта команда доступна только игроку!"), false);
            return Command.SINGLE_SUCCESS;
        }

        List<String> games = getLocalSteamGames();
        games.removeIf(name -> name.equalsIgnoreCase("Steamworks Common Redistributables"));
        if (games.isEmpty()) {
            context.getSource().sendSuccess(() ->
                    Component.literal("Игры Steam не найдены!"), false);
            return Command.SINGLE_SUCCESS;
        }

        int maxSigns = Math.min(200, games.size());

        // Используем SignSpawner для создания табличек
        int created = SignSpawner.spawnSignsAroundPlayer(player, games, maxSigns);

        context.getSource().sendSuccess(() ->
                Component.literal("Создано " + created + " табличек Steam!"), false);

        return Command.SINGLE_SUCCESS;
    }

    private List<String> getLocalSteamGames() {
        List<String> games = new ArrayList<>();

        // Возможные пути Steam
        String[] steamPaths = {
                "C:/Program Files (x86)/Steam/steamapps/",
                "D:/Steam/steamapps/"
        };

        for (String path : steamPaths) {
            File steamApps = new File(path);
            if (!steamApps.exists() || !steamApps.isDirectory()) continue;

            File[] manifests = steamApps.listFiles((dir, name) -> name.startsWith("appmanifest_") && name.endsWith(".acf"));
            if (manifests == null) continue;

            for (File f : manifests) {
                try {
                    List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.UTF_8);
                    for (String line : lines) {
                        if (line.trim().startsWith("\"name\"")) {
                            String name = line.split("\"")[3];
                            games.add(name);
                            break;
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        return games;
    }

    @Mod.EventBusSubscriber
    private static class ForgeBusEvents {
        @SubscribeEvent
        public static void serverLoad(ServerStartingEvent event) {
        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void clientLoad(FMLClientSetupEvent event) {
        }
    }
}
