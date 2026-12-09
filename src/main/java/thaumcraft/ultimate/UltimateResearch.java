package thaumcraft.ultimate;

import net.minecraft.resources.ResourceLocation;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.crafting.TcStack;
import thaumcraft.research.ResearchCategories;
import thaumcraft.research.ResearchItem;
import thaumcraft.research.ResearchPage;

public final class UltimateResearch {
    public static final String CATEGORY = "ULTIMATE";
    private static boolean initialized;

    private UltimateResearch() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        ResearchCategories.registerCategory(
            CATEGORY,
            ResourceLocation.parse("thaumcraft:textures/misc/r_ultimate.png"),
            ResourceLocation.parse("thaumcraft:textures/gui/gui_researchback.png")
        );

        new ResearchItem("ULTIMATE_NODES", CATEGORY, new AspectList(), 0, 0, 0, ResourceLocation.parse("thaumcraft:textures/misc/r_nodes.png"))
            .setPages(
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.1"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.2"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.3"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.4"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.5"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.6"),
                ResearchPage.text("tc.research_page.ULTIMATE_NODES.7")
            )
            .setStub()
            .setRound()
            .setAutoUnlock()
            .registerResearchItem();

        new ResearchItem(
            "CAP_ultimate_astral",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 8).add(Aspect.ORDER, 8).add(Aspect.CRYSTAL, 6).add(Aspect.TOOL, 8),
            -2, 0, 3,
            TcStack.of("thaumcraft:ultimate_astral_wand_cap")
        )
            .setPages(
                ResearchPage.text("tc.research_page.CAP_ultimate_astral.1"),
                ResearchPage.arcane("WandCapUltimateAstralInert"),
                ResearchPage.infusion("WandCapUltimateAstral")
            )
            .setParents("ULTIMATE_NODES")
            .setParentsHidden("CAP_void")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "ROD_ultimate_astral",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 10).add(Aspect.ORDER, 10).add(Aspect.MAGIC, 8).add(Aspect.LIGHT, 8),
            2, 0, 3,
            TcStack.of("thaumcraft:ultimate_astral_rod")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ROD_ultimate_astral.1"),
                ResearchPage.infusion("WandRodUltimateAstral")
            )
            .setParents("ULTIMATE_NODES")
            .setParentsHidden("ROD_silverwood")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "ROD_ultimate_astral_staff",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 12).add(Aspect.ORDER, 12).add(Aspect.LIGHT, 10),
            4, 0, 3,
            TcStack.of("thaumcraft:ultimate_astral_staff_core")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ROD_ultimate_astral_staff.1"),
                ResearchPage.arcane("WandRodUltimateAstralStaff")
            )
            .setParents("ROD_ultimate_astral")
            .setParentsHidden("ROD_silverwood_staff")
            .setSpecial()
            .registerResearchItem();
    }
}
