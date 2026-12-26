package thaumcraft.research;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import thaumcraft.Thaumcraft;

public record ResearchCategoryTheme(
    ResourceLocation browserFrame,
    ResourceLocation bookPage,
    ResourceLocation pageOverlay,
    int headerColor,
    int titleColor,
    int textColor,
    boolean cursedBookModel,
    @Nullable String bookNameKey
) {
    public static final ResearchCategoryTheme DEFAULT = new ResearchCategoryTheme(
        Thaumcraft.id("textures/gui/gui_research.png"),
        Thaumcraft.id("textures/gui/gui_researchbook.png"),
        Thaumcraft.id("textures/gui/gui_researchbook_overlay.png"),
        0xFF303030,
        0xFF505050,
        0xFF000000,
        false,
        null
    );
}
