plugins {
    id("dev.kikugie.stonecutter")
}

stonecutter active "26.2.x-fabric"

// See https://stonecutter.kikugie.dev/wiki/config/params
stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    // Makes version- and loader-specific properties apply from `stonecutter.properties.toml`
    properties {
        tags(version, loader)
    }

    // Adds constants to Stonecutter comments (i.e. for `//? if fabric {...`)
    constants {
        match(loader, "fabric")
        match(loader, "neoforge")
    }

    swaps["mod_version"] = "\"${properties.get<String>("mod.version")}\";"
    swaps["mod_id"] = "\"${properties.get<String>("mod.id")}\";"
    swaps["minecraft"] = "\"${node.metadata.version}\";"
    constants["release"] = properties.get<String>("mod.id") != "template"
    dependencies["fapi"] = properties.getOrNull<String>("deps.fabric_api") ?: "0"

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.parsed <= "1.21.11") {
            replace("GuiGraphicsExtractor", "GuiGraphics")
            replace("net.minecraft.client.gui.Hud;", "net.minecraft.client.gui.Gui;")
            replace("@Mixin(Hud.class)", "@Mixin(Gui.class)")
            replace("\"extractRenderState\"", "\"render\"")
            replace("public void extractRenderState(", "public void render(")
            replace("public void extractRenderStateBackground", "public void renderBackground")
            replace("this.extractRenderStatePanorama(", "this.renderPanorama(")
            replace("this.extractRenderStateBlurredBackground(", "this.renderBlurredBackground(")
            replace("this.extractRenderStateMenuBackground(", "this.renderMenuBackground(")
            replace("widget.extractRenderState(graphics, delta)", "widget.render(graphics, delta)")

            replace("Minecraft.getInstance().setScreenAndShow(screen);", "Minecraft.getInstance().setScreen(screen);")
            replace("Minecraft.getInstance().gui.screen();", "Minecraft.getInstance().screen;")
        }

        string(current.parsed >= "26.1") {
            replace("classTweaker v2 named", "classTweaker v2 official")

            replace("original.drawCenteredString", "original.centeredText")
            replace("original.drawString", "original.text")
        }
    }
}
