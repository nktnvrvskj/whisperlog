package net.data.whisperlog;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.Random;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ErrorBlockMod {
    public ErrorBlockMod() {
    }

    @SubscribeEvent
    public static void init(FMLCommonSetupEvent event) {
        new ErrorBlockMod();
    }

    @Mod.EventBusSubscriber
    public static class ForgeBusEvents {
        private static final Random random = new Random();

        /**
         * Регистрирует команду /errorblocks <count>
         */
        @SubscribeEvent
        public static void onCommandRegister(RegisterCommandsEvent event) {
            event.getDispatcher().register(
                Commands.literal("errorblocks")
                    .then(Commands.argument("count", IntegerArgumentType.integer(1, 1000))
                        .executes(context -> executeCommand(
                            context.getSource(),
                            IntegerArgumentType.getInteger(context, "count")
                        ))
                    )
            );
        }

        /**
         * Логика команды /errorblocks <count>
         */
        private static int executeCommand(CommandSourceStack source, int count) {
            try {
                ServerPlayer player = source.getPlayerOrException();
                BlockPos playerPos = player.blockPosition();

                // Получаем блок ErrorBlock из регистра
                Block errorBlock = BuiltInRegistries.BLOCK.get(new ResourceLocation("whisperlog", "error"));

                // Проверяем, что блок найден
                if (errorBlock == Blocks.AIR) {
                    source.sendFailure(Component.literal("§cErrorBlock не найден в регистре!"));
                    return 0;
                }

                int blocksChanged = 0;
                int attempts = 0;
                int maxAttempts = count * 10;

                // Область для случайного размещения
                int radius = 15;
                int heightDown = 10;
                int heightUp = 5;

                while (blocksChanged < count && attempts < maxAttempts) {
                    attempts++;

                    int x = playerPos.getX() + random.nextInt(radius * 2 + 1) - radius;
                    int y = playerPos.getY() + random.nextInt(heightDown + heightUp + 1) - heightDown;
                    int z = playerPos.getZ() + random.nextInt(radius * 2 + 1) - radius;

                    BlockPos targetPos = new BlockPos(x, y, z);

                    // Проверяем границы мира
                    if (targetPos.getY() < player.level().getMinBuildHeight() ||
                        targetPos.getY() > player.level().getMaxBuildHeight()) {
                        continue;
                    }

                    BlockState currentState = player.level().getBlockState(targetPos);

                    // Заменяем только подходящие блоки
                    if (!currentState.isAir() &&
                        currentState.getBlock() != Blocks.BEDROCK &&
                        currentState.getBlock() != errorBlock &&
                        currentState.getDestroySpeed(player.level(), targetPos) >= 0) {

                        player.level().setBlock(targetPos, errorBlock.defaultBlockState(), 3);
                        blocksChanged++;
                    }
                }
                return blocksChanged > 0 ? 1 : 0;

            } catch (CommandSyntaxException e) {
                source.sendFailure(Component.literal("§cКоманда может быть выполнена только игроком."));
                return 0;
            }
        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void clientLoad(FMLClientSetupEvent event) {
            // Клиентская инициализация (если нужно)
        }
    }
}
