package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SoundDefinition;
import net.neoforged.neoforge.common.data.SoundDefinitionsProvider;

import java.util.function.Supplier;


public class SoundProvider extends SoundDefinitionsProvider {

    public SoundProvider(PackOutput output, String modId, ExistingFileHelper helper) {
        super(output, modId, helper);
    }

    @Override
    public void registerSounds() {

        //GenSoundsJson(ExampleMod.music1, ExampleMod.MODID);
    }
    public void GenSoundsJson(Supplier<SoundEvent> event, String namespace){
        add(event.get(), SoundDefinition.definition().with(sound(ResourceLocation.fromNamespaceAndPath(namespace, event.get().getLocation().getPath()))
                        .stream(true)
                )
                .subtitle("subtitles." + namespace + "name"));
    }

}
