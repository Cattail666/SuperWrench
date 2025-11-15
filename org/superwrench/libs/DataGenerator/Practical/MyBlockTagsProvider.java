package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class MyBlockTagsProvider extends BlockTagsProvider {
    public MyBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId, @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, modId, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
//        tag(ExampleMod.tags).add(ExampleMod.newstone.get());
//        tag(ExampleMod.tagsin).addTags(BlockTags.INCORRECT_FOR_NETHERITE_TOOL).remove(ExampleMod.tags);
//        tag(BlockTags.INCORRECT_FOR_NETHERITE_TOOL).addTag(ExampleMod.tags);
//        generateMineableForOre(ExampleMod.newstone.get());
//        tag(BlockTags.NEEDS_DIAMOND_TOOL).addTag(ExampleMod.tags);
//        tag(BlockTags.INCORRECT_FOR_DIAMOND_TOOL).addTag(ExampleMod.tags);

    }
    //
    public void generateMineableForOre(Block... blocks) {
        for (Block block1 : blocks){
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(block1);
        }
    }

}
