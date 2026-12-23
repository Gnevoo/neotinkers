package slimeknights.tconstruct.world.item;

import slimeknights.tconstruct.library.tools.item.EnderMaskItem;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;

/** Head item for enderman head, which counts as a pumpkin on the head */
public class EndermanHeadItem extends StandingAndWallBlockItem implements EnderMaskItem {
  public EndermanHeadItem(Block pBlock, Block pWallBlock, Properties pProperties, Direction pAttachmentDirection) {
    super(pBlock, pWallBlock, pProperties, pAttachmentDirection);
  }

  @Override
  public boolean isEnderMask(ItemStack stack) {
    return true;
  }
}
