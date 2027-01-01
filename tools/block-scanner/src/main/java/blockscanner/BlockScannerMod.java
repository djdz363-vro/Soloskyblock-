package blockscanner;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "blockscanner", name = "Block Scanner", version = "1.0.0",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]",
        acceptableRemoteVersions = "*")
public final class BlockScannerMod {
    private final Scanner scanner = new Scanner();
    private final KeyBinding openMenu =
            new KeyBinding("Open Block Scanner", Keyboard.KEY_K, "Block Scanner");

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ClientRegistry.registerKeyBinding(openMenu);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (openMenu.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ScanScreen(scanner));
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && Minecraft.getMinecraft().theWorld != null) {
            scanner.tick();
        }
    }
}
