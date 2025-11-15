package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class EnglishProvider extends LanguageProvider {
    public EnglishProvider(PackOutput output, String modid) {
        super(output, modid, "en_us");
    }

    @Override
    protected void addTranslations() {
        this.add("block.adaptationsforstarrysky.hurricane_killer", "Hurricane Killer");
        this.add("itemGroup.adaptationsforstarrysky.compat", "adaptationsforstarrysky");

    }
}
