
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.data.whisperlog.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.level.block.Block;

import net.data.whisperlog.block.ErrorBlock;
import net.data.whisperlog.WhisperlogMod;

public class WhisperlogModBlocks {
	public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCKS, WhisperlogMod.MODID);
	public static final RegistryObject<Block> ERROR = REGISTRY.register("error", () -> new ErrorBlock());
}
