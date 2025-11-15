package org.superwrench.libs.DataGenerator;

import org.superwrench.libs.DataGenerator.Practical.MyBlcokStateProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class DataGen {
    public final DataGenerator generator;
    public final ExistingFileHelper existingFileHelper;
    public final PackOutput output;
    public final CompletableFuture<HolderLookup.Provider> lookupProvider;
    //public final CompletableFuture<TagsProvider.TagLookup<Block>> blockTags;


    public DataGen(GatherDataEvent event){
        this.generator= event.getGenerator();
        this.output = this.generator.getPackOutput();
        this.existingFileHelper = event.getExistingFileHelper();
        this. lookupProvider = event.getLookupProvider();


    }
    public <T extends DataProvider> T AddProvide(GatherDataEvent event, Function<DataGen, T> providerFactory){

        T provider = providerFactory.apply(this);
        this.generator.addProvider(event.includeClient(), provider);
        return provider;

    }


}
