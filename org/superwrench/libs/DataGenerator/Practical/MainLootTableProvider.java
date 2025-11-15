package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;


public class MainLootTableProvider extends LootTableProvider {
    public MainLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, Set.of(), List.of(new SubProviderEntry(MyBlockLootSubProvider::new, LootContextParamSets.BLOCK)), registries);
    }

}
