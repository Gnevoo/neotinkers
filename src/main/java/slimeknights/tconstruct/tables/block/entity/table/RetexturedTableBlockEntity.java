package slimeknights.tconstruct.tables.block.entity.table;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.block.entity.BlockTexture;
import slimeknights.mantle.block.entity.IRetexturedBlockEntity;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.shared.block.entity.TableBlockEntity;

import javax.annotation.Nonnull;

public abstract class RetexturedTableBlockEntity extends TableBlockEntity implements IRetexturedBlockEntity/*? if <1.20 {*//*, net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity*//*?}*/ {
  protected final BlockTexture texture = new BlockTexture(this);

  public RetexturedTableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Component name, int size) {
    super(type, pos, state, name, size);
  }


  /* Textures */

  @Nonnull
  //? if <1.20 {
  /*@Override
  public Object getRenderAttachmentData() {
    return getRenderData();
  }
  *///?} else {
  @Override
  //?}
  public TypedMap getRenderData() {
    return RetexturedHelper.getRenderData(getTexture());
  }

  @Nonnull
  @Override
  public Block getTexture() {
    return texture.getBlock();
  }

  @Override
  public String getTextureName() {
    return texture.getName();
  }

  @Override
  public void updateTexture(String name) {
    texture.update(name);
  }

  @Override
  public void saveSynced(CompoundTag tags, HolderLookup.Provider registries) {
    super.saveSynced(tags, registries);
    texture.save(tags);
  }

  @Override
  public void loadAdditional(CompoundTag tags, HolderLookup.Provider registries) {
    super.loadAdditional(tags, registries);
    texture.load(tags);
  }
}
