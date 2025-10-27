package net.data.whisperlog;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class SignSpawner {

    /**
     * Создаёт таблички вокруг игрока только на пустых местах, поворачивая их к игроку.
     *
     * @param player игрок
     * @param texts  список текстов для табличек
     * @param max    максимум создаваемых табличек
     * @return количество реально созданных табличек
     */
    public static int spawnSignsAroundPlayer(Player player, List<String> texts, int max) {
        Level world = player.getCommandSenderWorld();
        int spawned = 0;
        double radius = 3.0;

        for (int i = 0; i < Math.min(max, texts.size()); i++) {
            String text = texts.get(i);

            boolean placed = false;
            for (int attempt = 0; attempt < 20; attempt++) {
                double angle = Math.random() * 2 * Math.PI;
                double distance = 4 + Math.random() * (radius - 4); // расстояние от игрока
                double signX = player.getX() + Math.cos(angle) * distance;
                double signZ = player.getZ() + Math.sin(angle) * distance;
                double signY = Math.floor(player.getY() + Math.random() * 2); // случайная высота вокруг игрока

                BlockPos pos = new BlockPos(
                        (int) Math.round(signX),
                        (int) Math.round(signY),
                        (int) Math.round(signZ)
                );

                // Ставим только если на этой позиции воздух
                if (world.getBlockState(pos).isAir()) {
                    // Поворачиваем табличку к игроку
                    double dx = player.getX() - signX;
                    double dz = player.getZ() - signZ;
                    double angleRad = Math.atan2(-dx, dz);
                    int rotation = (int) Math.floor((angleRad / (2 * Math.PI) * 16) + 0.5) & 15;

                    BlockState signState = Blocks.OAK_SIGN.defaultBlockState()
                            .setValue(StandingSignBlock.ROTATION, rotation);

                    world.setBlockAndUpdate(pos, signState);

                    BlockEntity blockEntity = world.getBlockEntity(pos);
                    if (blockEntity instanceof SignBlockEntity sign) {
                        sign.load(createSignNBT(text));
                        sign.setChanged();
                        world.sendBlockUpdated(pos, signState, signState, 3);
                    }

                    placed = true;
                    spawned++;
                    break;
                }
            }
        }

        return spawned;
    }

    /**
     * Создаёт одиночную табличку на пустой позиции.
     */
    public static void spawnSign(Level world, BlockPos pos, float yawDegrees, String text) {
        if (!world.getBlockState(pos).isAir()) return; // Только если место пустое

        double yawRad = Math.toRadians(yawDegrees);
        int rotation = (int) Math.floor((yawRad / (2 * Math.PI) * 16) + 0.5) & 15;

        BlockState signState = Blocks.OAK_SIGN.defaultBlockState()
                .setValue(StandingSignBlock.ROTATION, rotation);

        world.setBlockAndUpdate(pos, signState);

        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity sign) {
            sign.load(createSignNBT(text));
            sign.setChanged();
            world.sendBlockUpdated(pos, signState, signState, 3);
        }
    }

    /**
     * Создаёт NBT данные для таблички.
     */
    private static CompoundTag createSignNBT(String text) {
        ListTag frontMessages = new ListTag();
        String[] lines = splitTextIntoLines(text); // Разбиваем текст на строки по 16 символов

        for (int i = 0; i < 4; i++) {
            if (i < lines.length) {
                frontMessages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(lines[i]))));
            } else {
                frontMessages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("")))); // пустые строки
            }
        }

        CompoundTag frontText = new CompoundTag();
        frontText.putString("color", "black");
        frontText.putByte("has_glowing_text", (byte) 0);
        frontText.put("messages", frontMessages);

        ListTag backMessages = new ListTag();
        for (int i = 0; i < 4; i++) {
            backMessages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(""))));
        }

        CompoundTag backText = new CompoundTag();
        backText.putString("color", "black");
        backText.putByte("has_glowing_text", (byte) 0);
        backText.put("messages", backMessages);

        CompoundTag nbt = new CompoundTag();
        nbt.put("front_text", frontText);
        nbt.put("back_text", backText);
        return nbt;
    }

    /**
     * Разбивает текст на строки длиной не более 16 символов.
     */
    private static String[] splitTextIntoLines(String text) {
        int maxLength = 16;
        int lineCount = (int) Math.ceil((double) text.length() / maxLength);
        String[] lines = new String[lineCount];

        for (int i = 0; i < lineCount; i++) {
            int start = i * maxLength;
            int end = Math.min(start + maxLength, text.length());
            lines[i] = text.substring(start, end);
        }

        return lines;
    }
}
