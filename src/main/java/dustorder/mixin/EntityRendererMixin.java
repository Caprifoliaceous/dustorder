package dustorder.mixin;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dustorder.DustOrder;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin
{
	@Inject(
			method = "renderWorldPass(IFJ)V",
			at = @At(
					value = "INVOKE_STRING",
					target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V",
					args = "ldc=hand"
			)
	)
	private void dustorderOnRenderWorldPassHand(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci)
	{
		DustOrder.getInstance().render(partialTicks);
	}
}
