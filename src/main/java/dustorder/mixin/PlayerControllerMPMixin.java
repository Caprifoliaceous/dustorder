package dustorder.mixin;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dustorder.DustOrder;

@Mixin(PlayerControllerMP.class)
public abstract class PlayerControllerMPMixin
{
	@Inject(method = "processRightClickBlock", at = @At("HEAD"), cancellable = true)
	private void dustorderOnProcessRightClickBlock(EntityPlayerSP player, WorldClient worldIn, BlockPos pos, EnumFacing direction, Vec3d vec, EnumHand hand, CallbackInfoReturnable<EnumActionResult> cir)
	{
		if (DustOrder.getInstance().onPlayerRightClickBlock(worldIn, player, hand, pos))
		{
			cir.setReturnValue(EnumActionResult.SUCCESS);
		}
	}
}
