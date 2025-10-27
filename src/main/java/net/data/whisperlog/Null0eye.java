package net.data.whisperlog;

import com.sun.jna.Library;
import com.sun.jna.Native;
import net.data.whisperlog.entity.Null0Entity;
import net.data.whisperlog.init.WhisperlogModEntities;
import java.util.Random;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.ServerTickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class Null0eye {

    private static Null0Entity scaryMob;

    private static final double MIN_SPAWN_RADIUS = 20.0;
    private static final double MAX_SPAWN_RADIUS = 25.0;
    private static final double CLOSE_DISTANCE = 0.7;
    

    public Null0eye() {}

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) { new Null0eye(); }

    @Mod.EventBusSubscriber
    private static class ForgeBusEvents {

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            event.getDispatcher().register(
                    Commands.literal("spawnnull0")
                            .requires(cs -> cs.hasPermission(2))
                            .executes(context -> {
                                CommandSourceStack source = context.getSource();
                                Player player = source.getPlayerOrException();

                                if (scaryMob != null && scaryMob.isAlive()) {
                                    playDisappearEffect(scaryMob);
                                    scaryMob.remove(Player.RemovalReason.DISCARDED);
                                    scaryMob = null;
                                }

                                spawnScaryMob(player);
                                source.sendSuccess(() -> Component.literal("Null0Entity spawned!"), true);
                                return 1;
                            })
            );
        }

        // 🧠 Спавн вне поля зрения игрока
        private static void spawnScaryMob(Player player) {
            if (player.level().isClientSide()) return;

            ServerLevel world = (ServerLevel) player.level();
            Vec3 playerLook = player.getLookAngle();

            // Вычисляем направление "позади" игрока
            Vec3 behind = player.position().subtract(playerLook.scale(1));
            double angle = Math.random() * Math.PI * 2;
            double distance = MIN_SPAWN_RADIUS + Math.random() * (MAX_SPAWN_RADIUS - MIN_SPAWN_RADIUS);

            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;

            // Проверяем чтобы было ПOЗАДИ игрока
            Vec3 spawnVec = new Vec3(player.getX() - offsetX, player.getY(), player.getZ() - offsetZ);
            Vec3 toPlayer = player.position().subtract(spawnVec).normalize();
            if (toPlayer.dot(playerLook) > 0) spawnVec = player.position().add(toPlayer.scale(-distance));

            BlockPos pos = world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    new BlockPos((int) spawnVec.x, 0, (int) spawnVec.z));
            double y = pos.getY();
            spawnVec = new Vec3(spawnVec.x, y, spawnVec.z);

            // Спавним моба
            scaryMob = new Null0Entity(WhisperlogModEntities.NULL_0.get(), world);
            scaryMob.setPos(spawnVec);
            updateMobRotation(scaryMob, player);
            world.addFreshEntity(scaryMob);
            playSpawnEffect(scaryMob);
        }

        private static void playSpawnEffect(Null0Entity mob) {
            Level world = mob.level();
            world.playSound(null, mob.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0f, 1.0f);
            ((ServerLevel) world).sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + 1, mob.getZ(), 30, 0.5, 0.5, 0.5, 0.05);
        }

        private static void playDisappearEffect(Null0Entity mob) {
            Level world = mob.level();
            world.playSound(null, mob.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0f, 1.0f);
            ((ServerLevel) world).sendParticles(ParticleTypes.PORTAL, mob.getX(), mob.getY() + 1, mob.getZ(), 50, 0.5, 0.5, 0.5, 0.1);
        }

        private static void playEndermanDeathSound(Null0Entity mob) {
            Level world = mob.level();
            world.playSound(null, mob.blockPosition(), SoundEvents.ENDERMAN_DEATH, SoundSource.HOSTILE, 2.5f, 1.0f);
        }

        private static void updateMobRotation(Null0Entity mob, Player player) {
            Vec3 dir = player.position().subtract(mob.position()).normalize();
            float yaw = (float) (Math.atan2(dir.z, dir.x) * 180 / Math.PI) - 90;
            float pitch = (float) (-Math.atan2(dir.y, Math.sqrt(dir.x * dir.x + dir.z * dir.z)) * 180 / Math.PI);
            mob.setYRot(yaw);
            mob.setXRot(pitch);
            mob.yBodyRot = yaw;
            mob.yHeadRot = yaw;
        }

        @SubscribeEvent
        public static void onServerTick(ServerTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            if (scaryMob == null || !scaryMob.isAlive()) return;

            ServerLevel world = (ServerLevel) scaryMob.level();
            Player player = world.getNearestPlayer(scaryMob, 50);
            if (player != null) {
                double distance = scaryMob.distanceTo(player);
                updateMobRotation(scaryMob, player);

                if (distance < CLOSE_DISTANCE) {
                    setMaxVolume();
                    playEndermanDeathSound(scaryMob);
                    scaryMob.remove(Player.RemovalReason.DISCARDED);
                    scaryMob = null;

                    Minecraft.getInstance().execute(() ->
                            Minecraft.getInstance().setScreen(new ScreamerScreen()));
                    return;
                }

                Vec3 lookVec = player.getLookAngle();
                Vec3 mobVec = scaryMob.position().subtract(player.position()).normalize();
                double dot = lookVec.dot(mobVec);

                // Когда игрок замечает
                if (distance < 15 || dot > 0.75) {
                		
                        Vec3 direction = player.position().subtract(scaryMob.position()).normalize();
                        scaryMob.setDeltaMovement(direction.scale(0.8));
                }
            }
        }

        @SubscribeEvent
        public static void onPlayerLogin(PlayerLoggedInEvent event) {
            if (scaryMob != null && scaryMob.isAlive()) {
                playDisappearEffect(scaryMob);
                scaryMob.remove(Player.RemovalReason.DISCARDED);
                scaryMob = null;
            }
        }

        // 👁 Скример экран
        @OnlyIn(Dist.CLIENT)
        public static class ScreamerScreen extends Screen {
            private static final ResourceLocation SCREAMER = new ResourceLocation("whisperlog:textures/gui/screamer.png");
            private int ticks = 0;

            protected ScreamerScreen() {
                super(Component.literal("Screamer!"));
            }

            @Override
            public void tick() {
                ticks++;
                if (ticks > 100) Minecraft.getInstance().setScreen(null);
            }

            @Override
            public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
                RenderSystem.setShaderTexture(0, SCREAMER);
                int w = Minecraft.getInstance().getWindow().getGuiScaledWidth();
                int h = Minecraft.getInstance().getWindow().getGuiScaledHeight();
                guiGraphics.blit(SCREAMER, 0, 0, 0, 0, w, h, w, h);
                super.render(guiGraphics, mouseX, mouseY, partialTicks);
            }

            @Override
            public boolean isPauseScreen() {
                return false;
            }
        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void clientLoad(FMLClientSetupEvent event) {}

    }

    // Windows Volume Control
    public interface User32 extends Library {
        User32 INSTANCE = (User32) Native.load("user32", User32.class);

        void keybd_event(byte bVk, byte bScan, int dwFlags, int dwExtraInfo);
    }

    private static final int KEYEVENTF_KEYUP = 0x0002;
    private static final int VK_VOLUME_UP = 0xAF;

    // Установка максимальной громкости
    public static void setMaxVolume() {
        for (int i = 0; i < 100; i++) { // 100 раз нажимаем клавишу увеличения громкости
            User32.INSTANCE.keybd_event((byte) VK_VOLUME_UP, (byte) 0, 0, 0);
            User32.INSTANCE.keybd_event((byte) VK_VOLUME_UP, (byte) 0, KEYEVENTF_KEYUP, 0);
        }
    }
}
