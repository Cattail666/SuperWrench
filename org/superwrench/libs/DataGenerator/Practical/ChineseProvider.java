package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ChineseProvider extends LanguageProvider {
    public ChineseProvider(PackOutput output, String modid) {
        super(output, modid, "zh_cn");
    }

    @Override
    protected void addTranslations() {
        this.add("block.adaptationsforstarrysky.hurricane_killer", "飓风杀手");
        this.add("itemGroup.adaptationsforstarrysky.compat", "adaptationsforstarrysky");

    }
}
