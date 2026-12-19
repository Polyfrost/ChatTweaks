plugins {
    id("org.polyfrost.mod.root")
}

stonecutter active "26.4-fabric" /* [SC] DO NOT EDIT */

polyfrost {
    replacements {
        classTweakerNamed()
    }
    format { ratchetFrom = "origin/master" }
}

stonecutter parameters {
    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.version == "1.8.9") {
            replace("import com.mojang.blaze3d.platform.NativeImage", "import org.polyfrost.chattweaks.compat.NativeImage")
            replace("import com.mojang.blaze3d.platform.Window", "import org.polyfrost.oneconfig.internal.legacy.Window")
            replace("import net.minecraft.client.gui.GuiGraphics", "import org.polyfrost.chattweaks.compat.GuiGraphics")
            replace("import net.minecraft.client.OptionInstance", "import org.polyfrost.chattweaks.compat.OptionInstance")
        }
    }
}
