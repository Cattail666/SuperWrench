package org.superwrench.libs.DataGenerator.Practical;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.sounds.SoundEvent;

import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class JukeSongProvider implements DataProvider {
    protected PackOutput out;
    protected String namespace;
    public JukeSongProvider(PackOutput output, String namespace){
        this.out = output;
        this.namespace = namespace;
    }


    @Override
    public CompletableFuture<?> run(CachedOutput cachedOutput) {
        //return GenJukeBoxJson(cachedOutput, "cd1", ExampleMod.music1,200, ExampleMod.MODID, "item.translate.com");//示范
        return null;
    }





    public CompletableFuture<?> GenJukeBoxJson(CachedOutput cachedOutput, String cdname , Supplier<SoundEvent> soundEventSupplier ,int lengthtick, String modid, String des){//此处cdname要和注册的cd名一致
        return saveJukeboxSong(cachedOutput, cdname, soundEventSupplier.get(), lengthtick, modid , des);
    }

    @Override
    public String getName() {
        return "";
    }
    private CompletableFuture<?> saveJukeboxSong(CachedOutput cache, String CDName, SoundEvent soundEvent, int lengthInTicks, String namespace, String des) {
        JsonObject json = new JsonObject();
        json.addProperty("sound_event",namespace + ":" +soundEvent.getLocation().getPath());
        json.addProperty("description", des);
        json.addProperty("comparator_output", 1); // 通常为 1
        json.addProperty("length_in_seconds", lengthInTicks );

        Path path = out.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(namespace)
                .resolve("jukebox_song")
                .resolve(CDName + ".json");

        return DataProvider.saveStable(cache, json, path);
    }
}
