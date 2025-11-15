package org.superwrench.libs.DataGenerator.Practical;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.adaptation.Adaptationsforstarrysky;
import org.superwrench.libs.ExtensionClass.Block.FullDirectionalBlock;

import java.util.ArrayList;
import java.util.function.Supplier;

public class MyBlcokStateProvider extends BlockStateProvider {

    public MyBlcokStateProvider(PackOutput output, String modid, ExistingFileHelper exFileHelper) {
        super(output, modid, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        //在此处编写生成
        //GenFullDirectionalBlockstateOnly(ExampleMod.customModelchair, "chair");
        GenHorizontalDirectionalBlockJson(Adaptationsforstarrysky.Hurricane_Killer, "block/hurricane_killer", "block/hurricane_killer", "block/hurricane_killer", "block/hurricane_killer","block/hurricane_killer", "block/hurricane_killer");

    }
    //minecraft默认以北面为正面的,texturefront设置为永远朝向你的面，当block没有模型时可用，方块定位为活塞类型时可用
    public void GenDirectionBlockJson(Supplier<? extends Block> blockSupplier, String texturefront, String textureDown, String textureUp,
                                       String textureback,
                                      String textureright, String textureleft){//在添加贴图时，前面需要加上block/ + 贴图名
        Block mainBlock = blockSupplier.get();
        String blockName = BuiltInRegistries.BLOCK.getKey(mainBlock).getPath();
        ModelFile model= models().cube(blockName,
                modLoc(textureDown),    // 下
                modLoc(textureUp),      // 上
                modLoc(texturefront),   // 北
                modLoc(textureback),   // 南
                modLoc(textureright),    // 西
                modLoc(textureleft)     // 东
        ).texture("particle", modLoc(texturefront));
        configureDirectionalBlockRotations(blockSupplier, model);
        itemModels().withExistingParent(blockName, modLoc("block/" + blockName));

    }
    //当block没有模型时可用，方块定位为工作台，熔炉这类只能水平旋转的方块类型时可用
    public void GenHorizontalDirectionalBlockJson(Supplier<? extends Block> blockSupplier, String texturefront, String textureDown, String textureUp,String textureback, String textureright, String textureleft){
        Block mainBlock = blockSupplier.get();
        String blockName = BuiltInRegistries.BLOCK.getKey(mainBlock).getPath();
        ModelFile model= models().cube(blockName,
                modLoc(textureDown),    // 下
                modLoc(textureUp),      // 上
                modLoc(texturefront),   // 北
                modLoc(textureback),   // 南
                modLoc(textureright),    // 西
                modLoc(textureleft)     // 东
        ).texture("particle", modLoc(texturefront));
        getVariantBuilder(mainBlock)
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .modelForState().modelFile(model).rotationY(0).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .modelForState().modelFile(model).rotationY(180).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.WEST)
                .modelForState().modelFile(model).rotationY(270).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .modelForState().modelFile(model).rotationY(90).addModel();

        // 生成物品模型：指向同一个 block 模型
        itemModels().withExistingParent(blockName, modLoc("block/" + blockName));


    }
    //当block拥有模型时才用，方块定位为工作台，熔炉这类只能水平旋转的方块类型时可用
    public void GenerateHorizontalDirectionalBlockStateOnly(Supplier<? extends Block> blockSupplier,
                                                            String modelPath){
        Block block = blockSupplier.get();
        String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        // 引用已存在的模型（不会生成新模型）
        ModelFile existingModel = models().getExistingFile(modLoc("block/" + modelPath));

        // 构建 blockstate：仅 4 个水平方向
        getVariantBuilder(block)
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.NORTH)
                .modelForState().modelFile(existingModel).rotationY(0).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.SOUTH)
                .modelForState().modelFile(existingModel).rotationY(180).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.WEST)
                .modelForState().modelFile(existingModel).rotationY(270).addModel()
                .partialState().with(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .modelForState().modelFile(existingModel).rotationY(90).addModel();

        // 生成物品模型：指向同一个 block 模型
        itemModels().getBuilder(blockName).parent(existingModel);

    }
    //六个面相同的block可用
    public void GenSimpleBlockJson(Supplier<? extends Block> parentBlock){
        Block mainBlock = parentBlock.get();
        ResourceLocation mainBlockPath = BuiltInRegistries.BLOCK.getKey(mainBlock);
        simpleBlockWithItem(mainBlock,
                models().cubeAll(mainBlockPath.getPath(), modLoc("block/" + mainBlockPath.getPath())));
    }

    //自动生成所有变体方块的json
    public void AutoGenerateVariantBlockWithBlockJson(Supplier<? extends Block> parentBlock, ArrayList<Supplier<? extends Block>> blockVariantList) {
        GenSimpleBlockJson(parentBlock);
        Block mainBlock = parentBlock.get();
        ResourceLocation mainTexture = blockTexture(mainBlock);
        int size = blockVariantList.size();
        for (int i = 0; i < size; i++) {
            Block block = blockVariantList.get(i).get();
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
            String blockPath = blockId.getPath();
            // 使用switch，5个分支情况下通常更快
            switch (block) {
                case SlabBlock slab -> {slabBlock(slab, mainTexture, mainTexture);simpleBlockItem(slab, models().slab(blockPath, mainTexture, mainTexture, mainTexture));}
                case StairBlock stair -> {stairsBlock(stair, mainTexture, mainTexture, mainTexture);simpleBlockItem(stair, models().stairs(blockPath, mainTexture, mainTexture, mainTexture));}
                case WallBlock wall -> {wallBlock(wall, mainTexture);simpleBlockItem(wall, models().wallInventory(blockPath, mainTexture));}
                case PressurePlateBlock pp -> {pressurePlateBlock(pp, mainTexture);simpleBlockItem(pp, models().pressurePlate(blockPath, mainTexture));}
                case ButtonBlock btn -> {buttonBlock(btn, mainTexture);simpleBlockItem(btn, models().buttonInventory(blockPath, mainTexture));}
                default -> { /* 忽略未知类型 */ }
            }
        }
    }

    //方块旋转函数，仅仅支持类似于活塞，这类方块，定位为活塞方块时可用
    public final void configureDirectionalBlockRotations(Supplier<? extends Block> blockSupplier, ModelFile model){
        getVariantBuilder(blockSupplier.get())//该表达式必须以方块朝向默认为北才可以生效
                .partialState().with(DirectionalBlock.FACING, Direction.DOWN)
                .modelForState().modelFile(model).rotationX(90).addModel()      // 朝下：绕X转90度
                .partialState().with(DirectionalBlock.FACING, Direction.UP)
                .modelForState().modelFile(model).rotationX(270).addModel()     // 朝上：绕X转270度
                .partialState().with(DirectionalBlock.FACING, Direction.NORTH)
                .modelForState().modelFile(model).rotationX(0).rotationY(0).addModel()   // 朝北：不旋转
                .partialState().with(DirectionalBlock.FACING, Direction.SOUTH)
                .modelForState().modelFile(model).rotationX(0).rotationY(180).addModel() // 朝南：绕Y转180度
                .partialState().with(DirectionalBlock.FACING, Direction.WEST)
                .modelForState().modelFile(model).rotationX(0).rotationY(270).addModel() // 朝西：绕Y转270度
                .partialState().with(DirectionalBlock.FACING, Direction.EAST)
                .modelForState().modelFile(model).rotationX(0).rotationY(90).addModel(); // 朝东：绕Y转90度
    }

    public void GenerateDirectionalBlockStateOnly(Supplier<? extends Block> blockSupplier, String modelPath) {
        Block block = blockSupplier.get();
        String blockName = BuiltInRegistries.BLOCK.getKey(block).getPath();

        // 构建指向你已有模型的 ModelFile（不生成模型，只引用）
        ModelFile existingModel = models().getExistingFile(modLoc("block/" + modelPath));

        // 生成 blockstate 文件，带 6 个方向的旋转
        configureDirectionalBlockRotations(blockSupplier, existingModel);

        // 可选：生成物品模型（引用同一个 block 模型）
        itemModels().getBuilder(blockName).parent(existingModel);
    }

    private int getYRotation(Direction dir) {
        return switch (dir) {
            case NORTH -> 0;
            case EAST  -> 90;
            case SOUTH -> 180;
            case WEST  -> 270;
            default -> 0;
        };
    }
    public void GenFullDirectionalBlockstateOnly(Supplier<? extends Block> blockSup,
                                        String modelPath){
        Block block = blockSup.get();
        var builder = getVariantBuilder(block);
        ResourceLocation modelLocation = modLoc("block/" + modelPath); // 自动加上你的 MODID 前缀

        for (Direction facing : Direction.values()) {
            for (Direction horizontal : Direction.Plane.HORIZONTAL) {
                int xRot = 0;
                int yRot = 0;

                switch (facing) {
                    case DOWN -> {
                        xRot = 90;
                        yRot = getYRotation(horizontal);
                    }
                    case UP -> {
                        xRot = 270;
                        yRot = getYRotation(horizontal);
                    }
                    case NORTH -> {
                        yRot = getYRotation(facing);
                    }
                    case SOUTH -> {
                        yRot = getYRotation(facing);
                    }
                    case WEST -> {
                        yRot = getYRotation(facing);
                    }
                    case EAST -> {
                        yRot = getYRotation(facing);
                    }
                }

                builder.partialState()
                        .with(FullDirectionalBlock.FACING, facing)
                        .with(FullDirectionalBlock.HORIZONTAL_FACING, horizontal)
                        .modelForState()
                        .modelFile(new ModelFile.ExistingModelFile(modelLocation, models().existingFileHelper))
                        .rotationX(xRot)
                        .rotationY(yRot)
                        .addModel();
            }
        }


    }
}
