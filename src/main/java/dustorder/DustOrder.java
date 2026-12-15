package dustorder;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DustOrder
{
	private static final DustOrder INSTANCE = new DustOrder();

	private static class DisplayKey
	{
		private final World world;
		private final BlockPos pos;

		private DisplayKey(World world, BlockPos pos)
		{
			this.world = world;
			this.pos = pos;
		}

		@Override
		public boolean equals(Object obj)
		{
			if (this == obj)
			{
				return true;
			}
			if (!(obj instanceof DisplayKey))
			{
				return false;
			}
			DisplayKey other = (DisplayKey)obj;
			return this.world == other.world && this.pos.equals(other.pos);
		}

		@Override
		public int hashCode()
		{
			return this.world.hashCode() * 31 + this.pos.hashCode();
		}
	}

	private final Map<DisplayKey, DustOrderDisplay> displayMap = new HashMap<DisplayKey, DustOrderDisplay>();

	public static DustOrder getInstance()
	{
		return INSTANCE;
	}

	public boolean onPlayerRightClickBlock(World world, EntityPlayer player, EnumHand hand, BlockPos pos)
	{
		// click with empty main hand, not sneaking
		if (hand != EnumHand.MAIN_HAND)
		{
			return false;
		}
		if (player.getHeldItemMainhand().isEmpty() && !player.isSneaking())
		{
			IBlockState blockState = world.getBlockState(pos);
			Block block = blockState.getBlock();
			if (block == Blocks.REDSTONE_WIRE)
			{
				this.click(world, pos);
				return true;
			}
		}
		return false;
	}

	private synchronized void click(World world, BlockPos pos)
	{
		DisplayKey key = new DisplayKey(world, pos);
		DustOrderDisplay display = this.displayMap.get(key);
		if (display == null)
		{
			this.displayMap.put(key, new DustOrderDisplay(world, pos));
		}
		else
		{
			display.onClick();
			if (display.isDisabled())
			{
				this.displayMap.remove(key);
			}
		}
	}

	public void onTick()
	{
		if (LiteModDustOrder.CLEAR_DISPLAY_KEY.isPressed())
		{
			Minecraft.getMinecraft().ingameGUI.setOverlayMessage("DustOrder information display cleared", false);
			this.displayMap.clear();
		}
	}

	public void render(float partialTicks)
	{
		if (this.displayMap.isEmpty())
		{
			return;
		}
		List<DisplayKey> removeList = new ArrayList<DisplayKey>();
		for (Map.Entry<DisplayKey, DustOrderDisplay> entry : this.displayMap.entrySet())
		{
			DustOrderDisplay display = entry.getValue();
			display.render(partialTicks);
			if (display.isDisabled())
			{
				removeList.add(entry.getKey());
			}
		}
		for (DisplayKey key : removeList)
		{
			this.displayMap.remove(key);
		}
	}
}
