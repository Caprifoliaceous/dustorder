package dustorder;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import dustorder.utils.StringDrawer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class DustOrderDisplay
{
	private static final int COLOR_GOLD = 0xFFAA00;

	public final World world;
	public final BlockPos pos;
	public final List<BlockPos> updateOrder;
	public final int color;
	private boolean disabled;

	public DustOrderDisplay(World world, BlockPos pos)
	{
		this.world = world;
		this.pos = pos;
		this.updateOrder = computeUpdateOrder(pos);
		Random random = new Random(pos.hashCode());
		this.color = (random.nextInt(0x50) + 0xAF) + ((random.nextInt(0x50) + 0xAF) << 8) + ((random.nextInt(0x50) + 0xAF) << 16);
	}

	// mirrors BlockRedstoneWire.calculateCurrentChanges + updateSurroundingRedstone:
	// when the dust's power changes, pos and its 6 neighbors are added (in that order)
	// to a default HashSet, then copied to a List and iterated in HashSet order
	private static List<BlockPos> computeUpdateOrder(BlockPos pos)
	{
		Set<BlockPos> blocksNeedingUpdate = new HashSet<BlockPos>();
		blocksNeedingUpdate.add(pos);
		for (EnumFacing facing : EnumFacing.values())
		{
			blocksNeedingUpdate.add(pos.offset(facing));
		}
		return new ArrayList<BlockPos>(blocksNeedingUpdate);
	}

	public boolean isDisabled()
	{
		return this.disabled;
	}

	void onClick()
	{
		this.disabled = true;
	}

	private boolean checkState(World world)
	{
		if (world != this.world)
		{
			return false;
		}
		if (world.isBlockLoaded(this.pos))
		{
			Chunk chunk = world.getChunk(this.pos);
			if (chunk != null && !chunk.isEmpty())
			{
				IBlockState state = chunk.getBlockState(this.pos);
				return state.getBlock() == Blocks.REDSTONE_WIRE;
			}
		}
		return true;
	}

	void render(float partialTicks)
	{
		if (this.disabled)
		{
			return;
		}
		Minecraft client = Minecraft.getMinecraft();
		if (client.world == null || !this.checkState(client.world))
		{
			this.disabled = true;
			return;
		}

		for (int i = 0; i < this.updateOrder.size(); i++)
		{
			BlockPos target = this.updateOrder.get(i);
			int color = target.equals(this.pos) ? COLOR_GOLD : this.color;
			StringDrawer.drawString(partialTicks, target, 0.0F, new String[]{String.valueOf(i + 1)}, new int[]{color});
		}
	}
}
