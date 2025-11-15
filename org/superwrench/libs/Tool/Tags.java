package org.superwrench.libs.Tool;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class Tags {
    public static class BlockTags{
        public static TagKey<Block> NewBlockTag(String NameSpace, String Path){
            TagKey<Block> Tag = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(NameSpace, Path));
            return Tag;
        }

    }

    public static class ItemTags{

        public static TagKey<Item> NewItemTag(String NameSpace, String Path){

            TagKey<Item> Tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(NameSpace, Path));
            return Tag;
        }
    }


}
