package dustorder;

import com.mumfrey.liteloader.LiteMod;
import com.mumfrey.liteloader.Tickable;
import com.mumfrey.liteloader.core.LiteLoader;
import com.mumfrey.liteloader.util.Input;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

public class LiteModDustOrder implements LiteMod, Tickable
{
	public static final KeyBinding CLEAR_DISPLAY_KEY = new KeyBinding("Clear DustOrder display", 25, "key.categories.misc");

	@Override
	public String getName()
	{
		return "dustorder";
	}

	@Override
	public String getVersion()
	{
		return "1.0.0";
	}

	@Override
	public void init(File configPath)
	{
		Input input = LiteLoader.getInput();
		if (input != null)
		{
			input.registerKeyBinding(CLEAR_DISPLAY_KEY);
		}
	}

	@Override
	public void upgradeSettings(String version, File configPath, File oldConfigPath)
	{
	}

	@Override
	public void onTick(Minecraft mc, float partialTicks, boolean inGame, boolean clock)
	{
		if (inGame)
		{
			DustOrder.getInstance().onTick();
		}
	}
}
