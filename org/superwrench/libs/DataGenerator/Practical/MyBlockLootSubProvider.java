package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import org.adaptation.Adaptationsforstarrysky;
import org.superwrench.libs.Registry;

import java.util.Set;

public class MyBlockLootSubProvider extends BlockLootSubProvider {


    public MyBlockLootSubProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.DEFAULT_FLAGS,registries);
    }
    @Override//有此方法的生成器，必须把所有的方块都写上掉落物，需要排除方块则使用.fliter()
    protected Iterable<Block> getKnownBlocks() {
        // The contents of our DeferredRegister.
        return Registry.BLOCKS.getEntries()
                .stream()
                // Cast to Block here, otherwise it will be a ? extends Block and Java will complain.
                .map(e -> (Block) e.value())
                .toList();
    }

    @Override
    protected void generate() {
        //dropSelf(ExampleMod.newstone.get());
        //dropSelf(ExampleMod.newentityblock.get());
        //dropSelf(ExampleMod.customModelchair.get());
        dropSelf(Adaptationsforstarrysky.Hurricane_Killer.get());
    }
}