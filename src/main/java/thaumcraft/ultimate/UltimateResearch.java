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
            "OSMOTIC_ENCHANTER",
            CATEGORY,
            new AspectList().add(Aspect.MAGIC, 8).add(Aspect.MIND, 8).add(Aspect.ORDER, 8).add(Aspect.AURA, 6),
            0, -2, 2,
            TcStack.of("thaumcraft:osmotic_enchanter")
        )
            .setPages(
                ResearchPage.text("tc.research_page.OSMOTIC_ENCHANTER.1"),
                ResearchPage.infusion("OsmoticEnchanter")
            )
            .setParents("ULTIMATE_NODES")
            .registerResearchItem();

        new ResearchItem(
            "NODE_BREEDING",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 12).add(Aspect.EXCHANGE, 10).add(Aspect.MAGIC, 10).add(Aspect.ORDER, 8),
            -2, -2, 3,
            TcStack.of("thaumcraft:node_breeder")
        )
            .setPages(
                ResearchPage.text("tc.research_page.NODE_BREEDING.1"),
                ResearchPage.text("tc.research_page.NODE_BREEDING.2"),
                ResearchPage.infusion("NodeBreederAltar")
            )
            .setParents("ULTIMATE_NODES")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "NODE_TRANSMUTER",
            CATEGORY,
            new AspectList().add(Aspect.EXCHANGE, 10).add(Aspect.AURA, 10).add(Aspect.MAGIC, 8).add(Aspect.ORDER, 8),
            -4, -2, 2,
            TcStack.of("thaumcraft:node_transmuter")
        )
            .setPages(
                ResearchPage.text("tc.research_page.NODE_TRANSMUTER.1"),
                ResearchPage.text("tc.research_page.NODE_TRANSMUTER.2"),
                ResearchPage.infusion("NodeTransmuter")
            )
            .setParents("NODE_BREEDING")
            .registerResearchItem();

        new ResearchItem(
            "NODE_FEEDER",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 10).add(Aspect.LIFE, 8).add(Aspect.CRYSTAL, 8),
            2, -2, 2,
            TcStack.of("thaumcraft:node_feeder")
        )
            .setPages(
                ResearchPage.text("tc.research_page.NODE_FEEDER.1"),
                ResearchPage.infusion("NodeFeeder")
            )
            .setParents("ULTIMATE_NODES")
            .registerResearchItem();

        new ResearchItem(
            "TRANSVECTOR_DISLOCATOR",
            CATEGORY,
            new AspectList().add(Aspect.TRAVEL, 10).add(Aspect.EXCHANGE, 8).add(Aspect.MECHANISM, 8),
            4, -2, 2,
            TcStack.of("thaumcraft:transvector_dislocator")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TRANSVECTOR_DISLOCATOR.1"),
                ResearchPage.infusion("TransvectorDislocator"),
                ResearchPage.arcane("TransvectorBinder")
            )
            .setParents("NODE_FEEDER")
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

        // === KAMI / Ichor Branch ===
        new ResearchItem(
            "KAMI_ICHOR",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 12).add(Aspect.MAGIC, 12).add(Aspect.ORDER, 10).add(Aspect.ENTROPY, 10),
            0, 2, 3,
            TcStack.of("thaumcraft:ichor")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_ICHOR.1"),
                ResearchPage.arcane("KamiIchor"),
                ResearchPage.arcane("KamiIchorCloth"),
                ResearchPage.infusion("KamiIchorIngot")
            )
            .setParents("ULTIMATE_NODES")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "CAP_ultimate_ichor",
            CATEGORY,
            new AspectList().add(Aspect.MAGIC, 12).add(Aspect.AURA, 12).add(Aspect.TOOL, 10),
            -2, 2, 3,
            TcStack.of("thaumcraft:ultimate_ichor_wand_cap")
        )
            .setPages(
                ResearchPage.text("tc.research_page.CAP_ultimate_ichor.1"),
                ResearchPage.arcane("WandCapUltimateIchorInert"),
                ResearchPage.infusion("WandCapUltimateIchor")
            )
            .setParents("KAMI_ICHOR", "CAP_ultimate_astral")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "ROD_ultimate_ichor",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 16).add(Aspect.MAGIC, 16).add(Aspect.ENERGY, 12),
            2, 2, 3,
            TcStack.of("thaumcraft:ultimate_ichor_rod")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ROD_ultimate_ichor.1"),
                ResearchPage.infusion("WandRodUltimateIchor"),
                ResearchPage.arcane("WandRodUltimateIchorStaff")
            )
            .setParents("KAMI_ICHOR", "ROD_ultimate_astral")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "KAMI_TOOLS",
            CATEGORY,
            new AspectList().add(Aspect.TOOL, 14).add(Aspect.MINE, 12).add(Aspect.WEAPON, 12).add(Aspect.MAGIC, 12),
            -1, 4, 3,
            TcStack.of("thaumcraft:awakened_ichor_pickaxe")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_TOOLS.1"),
                ResearchPage.infusion("AwakenedIchorPickaxe"),
                ResearchPage.infusion("AwakenedIchorShovel"),
                ResearchPage.infusion("AwakenedIchorAxe"),
                ResearchPage.infusion("AwakenedIchorSword")
            )
            .setParents("KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "KAMI_ARMOR",
            CATEGORY,
            new AspectList().add(Aspect.ARMOR, 14).add(Aspect.FLIGHT, 12).add(Aspect.FIRE, 12).add(Aspect.TRAVEL, 12),
            1, 4, 3,
            TcStack.of("thaumcraft:ichor_chestplate")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_ARMOR.1"),
                ResearchPage.infusion("KamiIchorHelmet"),
                ResearchPage.infusion("KamiIchorChestplate"),
                ResearchPage.infusion("KamiIchorLeggings"),
                ResearchPage.infusion("KamiIchorBoots")
            )
            .setParents("KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();


        new ResearchItem(
            "KAMI_UTILITIES",
            CATEGORY,
            new AspectList().add(Aspect.VOID, 14).add(Aspect.CLOTH, 10).add(Aspect.GREED, 10).add(Aspect.MAGIC, 12),
            -3, 4, 3,
            TcStack.of("thaumcraft:black_hole_talisman")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_UTILITIES.1"),
                ResearchPage.infusion("KamiIchorPouch"),
                ResearchPage.infusion("KamiBlackHoleTalisman")
            )
            .setParents("KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "KAMI_CELESTIAL",
            CATEGORY,
            new AspectList().add(Aspect.TRAVEL, 14).add(Aspect.AIR, 12).add(Aspect.ORDER, 12),
            3, 4, 3,
            TcStack.of("thaumcraft:sky_pearl")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_CELESTIAL.1"),
                ResearchPage.infusion("KamiCelestialGateway"),
                ResearchPage.arcane("KamiSkyPearl"),
                ResearchPage.infusion("KamiFocusCelestialRecall")
            )
            .setParents("KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "KAMI_FOCI",
            CATEGORY,
            new AspectList().add(Aspect.DARKNESS, 14).add(Aspect.WEAPON, 12).add(Aspect.MIND, 12).add(Aspect.AURA, 12),
            0, 5, 3,
            TcStack.of("thaumcraft:focus_shadowbeam")
        )
            .setPages(
                ResearchPage.text("tc.research_page.KAMI_FOCI.1"),
                ResearchPage.infusion("KamiFocusShadowbeam"),
                ResearchPage.infusion("KamiFocusXpDrain")
            )
            .setParents("KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TT_CLASSIC_FOCI",
            CATEGORY,
            new AspectList().add(Aspect.MOTION, 10).add(Aspect.FIRE, 10).add(Aspect.ARMOR, 10).add(Aspect.HEAL, 10),
            -4, 0, 2,
            TcStack.of("thaumcraft:focus_telekinesis")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TT_CLASSIC_FOCI.1"),
                ResearchPage.infusion("TTFocusTelekinesis"),
                ResearchPage.infusion("TTFocusSmelt"),
                ResearchPage.infusion("TTFocusDeflect"),
                ResearchPage.infusion("TTFocusHeal")
            )
            .setParents("ULTIMATE_NODES")
            .setSpecial()
            .registerResearchItem();

        // === Vis Empire (Hybrid Node Mastery) ===
        new ResearchItem(
            "NODE_EMPIRE",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 16).add(Aspect.ORDER, 14).add(Aspect.LIGHT, 14).add(Aspect.EXCHANGE, 14),
            0, -4, 3,
            TcStack.of("thaumcraft:aura_beacon")
        )
            .setPages(
                ResearchPage.text("tc.research_page.NODE_EMPIRE.1"),
                ResearchPage.infusion("PrimalAuraHeart"),
                ResearchPage.infusion("VeAuraBeacon"),
                ResearchPage.infusion("VeNodeEssentiaCondenser"),
                ResearchPage.infusion("VeNodeStabilizerPrism"),
                ResearchPage.arcane("VeNodeResonator")
            )
            .setParents("NODE_BREEDING", "NODE_FEEDER")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "CAP_ultimate_creation",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 18).add(Aspect.ORDER, 16).add(Aspect.MAGIC, 16).add(Aspect.ENERGY, 16),
            -2, -5, 3,
            TcStack.of("thaumcraft:ultimate_creation_wand_cap")
        )
            .setPages(
                ResearchPage.text("tc.research_page.CAP_ultimate_creation.1"),
                ResearchPage.arcane("WandCapUltimateCreationInert"),
                ResearchPage.infusion("WandCapUltimateCreation")
            )
            .setParents("NODE_EMPIRE")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "ROD_ultimate_creation",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 20).add(Aspect.LIGHT, 16).add(Aspect.MAGIC, 16).add(Aspect.ENERGY, 16),
            2, -5, 3,
            TcStack.of("thaumcraft:ultimate_creation_staff_core")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ROD_ultimate_creation.1"),
                ResearchPage.infusion("WandRodUltimateCreation"),
                ResearchPage.arcane("WandRodUltimateCreationStaff")
            )
            .setParents("NODE_EMPIRE")
            .setSpecial()
            .registerResearchItem();

        // === Thaumic Horizons Branch ===
        new ResearchItem(
            "TH_CURATIVE_VAT",
            CATEGORY,
            new AspectList().add(Aspect.HEAL, 12).add(Aspect.LIFE, 12).add(Aspect.VOID, 8).add(Aspect.MAGIC, 10),
            6, 0, 2,
            TcStack.of("thaumcraft:curative_vat")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TH_CURATIVE_VAT.1"),
                ResearchPage.infusion("ThCurativeVat"),
                ResearchPage.arcane("ThBloodSyringe"),
                ResearchPage.infusion("ThAwakenedBlood"),
                ResearchPage.infusion("ThVoidPutty")
            )
            .setParents("ULTIMATE_NODES")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TH_SELF_INFUSION",
            CATEGORY,
            new AspectList().add(Aspect.FLESH, 12).add(Aspect.MOTION, 10).add(Aspect.ARMOR, 10).add(Aspect.TRAVEL, 12),
            6, 2, 3,
            TcStack.of("thaumcraft:ender_heart")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TH_SELF_INFUSION.1"),
                ResearchPage.infusion("ThQuicksilverLimbs"),
                ResearchPage.infusion("ThDiamondSkin"),
                ResearchPage.infusion("ThChameleonSkin"),
                ResearchPage.infusion("ThEnderHeart")
            )
            .setParents("TH_CURATIVE_VAT")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TH_FOCI",
            CATEGORY,
            new AspectList().add(Aspect.TRAP, 10).add(Aspect.ENTROPY, 10).add(Aspect.LIGHT, 10).add(Aspect.MAGIC, 10),
            6, -2, 2,
            TcStack.of("thaumcraft:focus_containment")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TH_FOCI.1"),
                ResearchPage.infusion("ThFocusContainment"),
                ResearchPage.infusion("ThFocusDisintegration"),
                ResearchPage.infusion("ThFocusIllumination")
            )
            .setParents("TH_CURATIVE_VAT")
            .setSpecial()
            .registerResearchItem();

        // === Witching Gadgets Branch ===
        new ResearchItem(
            "WG_CLOAKS",
            CATEGORY,
            new AspectList().add(Aspect.CLOTH, 12).add(Aspect.FLIGHT, 10).add(Aspect.BEAST, 10).add(Aspect.VOID, 10),
            -6, 0, 2,
            TcStack.of("thaumcraft:cloak_raven")
        )
            .setPages(
                ResearchPage.text("tc.research_page.WG_CLOAKS.1"),
                ResearchPage.infusion("WgCloakRaven"),
                ResearchPage.infusion("WgCloakWolf"),
                ResearchPage.infusion("WgCloakStorage")
            )
            .setParents("ULTIMATE_NODES")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "WG_PRIMORDIAL_GEAR",
            CATEGORY,
            new AspectList().add(Aspect.WEAPON, 14).add(Aspect.MINE, 14).add(Aspect.TREE, 12).add(Aspect.AURA, 12),
            -6, -2, 3,
            TcStack.of("thaumcraft:primordial_sword")
        )
            .setPages(
                ResearchPage.text("tc.research_page.WG_PRIMORDIAL_GEAR.1"),
                ResearchPage.infusion("WgPrimordialSword"),
                ResearchPage.infusion("WgPrimordialHammer"),
                ResearchPage.infusion("WgPrimordialAxe")
            )
            .setParents("WG_CLOAKS")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "WG_SAUNA_GADGETS",
            CATEGORY,
            new AspectList().add(Aspect.HEAL, 12).add(Aspect.GREED, 10).add(Aspect.MOTION, 10).add(Aspect.HUNGER, 10),
            -6, 2, 2,
            TcStack.of("thaumcraft:sauna_stove")
        )
            .setPages(
                ResearchPage.text("tc.research_page.WG_SAUNA_GADGETS.1"),
                ResearchPage.infusion("WgSaunaStove"),
                ResearchPage.infusion("WgRingLuck"),
                ResearchPage.infusion("WgVambraceHaste"),
                ResearchPage.infusion("WgHungryBag")
            )
            .setParents("WG_CLOAKS")
            .setSpecial()
            .registerResearchItem();

        // === Tainted Magic Branch ===
        new ResearchItem(
            "TM_SHADOW_METAL",
            CATEGORY,
            new AspectList().add(Aspect.DARKNESS, 14).add(Aspect.METAL, 12).add(Aspect.VOID, 12).add(Aspect.AURA, 12),
            -4, -4, 3,
            TcStack.of("thaumcraft:shadow_metal_ingot")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TM_SHADOW_METAL.1"),
                ResearchPage.infusion("TmShadowMetalIngot"),
                ResearchPage.infusion("TmShardOfCreation")
            )
            .setParents("NODE_TRANSMUTER")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TM_SHADOW_ARMOR",
            CATEGORY,
            new AspectList().add(Aspect.ARMOR, 14).add(Aspect.DARKNESS, 14).add(Aspect.TRAVEL, 12).add(Aspect.VOID, 12),
            -6, -4, 3,
            TcStack.of("thaumcraft:shadow_fortress_helmet")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TM_SHADOW_ARMOR.1"),
                ResearchPage.infusion("TmShadowFortressHelmet"),
                ResearchPage.infusion("TmShadowFortressChestplate"),
                ResearchPage.infusion("TmShadowFortressLeggings"),
                ResearchPage.infusion("TmVoidwalkerBoots")
            )
            .setParents("TM_SHADOW_METAL")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TM_WEAPONS_CHARM",
            CATEGORY,
            new AspectList().add(Aspect.WEAPON, 16).add(Aspect.TOOL, 14).add(Aspect.FLIGHT, 14).add(Aspect.ELDRITCH, 14),
            -4, -6, 3,
            TcStack.of("thaumcraft:primal_blade")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TM_WEAPONS_CHARM.1"),
                ResearchPage.infusion("TmPrimalBlade"),
                ResearchPage.infusion("TmThaumicDisassembler"),
                ResearchPage.infusion("TmFlyteCharm")
            )
            .setParents("TM_SHADOW_METAL")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TM_FOCI",
            CATEGORY,
            new AspectList().add(Aspect.DARKNESS, 14).add(Aspect.TAINT, 14).add(Aspect.ENERGY, 12).add(Aspect.ENTROPY, 12),
            -6, -6, 3,
            TcStack.of("thaumcraft:focus_dark_matter")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TM_FOCI.1"),
                ResearchPage.infusion("TmFocusDarkMatter"),
                ResearchPage.infusion("TmFocusShockwave"),
                ResearchPage.infusion("TmFocusTaintSwarm")
            )
            .setParents("TM_SHADOW_ARMOR")
            .setSpecial()
            .registerResearchItem();

        // === Automagy Branch ===
        new ResearchItem(
            "AM_INVENTARIUM",
            CATEGORY,
            new AspectList().add(Aspect.MIND, 12).add(Aspect.VOID, 12).add(Aspect.ORDER, 12).add(Aspect.TRAVEL, 10),
            4, -4, 3,
            TcStack.of("thaumcraft:inventarium_core")
        )
            .setPages(
                ResearchPage.text("tc.research_page.AM_INVENTARIUM.1"),
                ResearchPage.infusion("AmInventariumCore"),
                ResearchPage.infusion("AmCrystallineEye"),
                ResearchPage.infusion("AmHungryHandMirror")
            )
            .setParents("TRANSVECTOR_DISLOCATOR")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "AM_MACHINES",
            CATEGORY,
            new AspectList().add(Aspect.WATER, 12).add(Aspect.FIRE, 10).add(Aspect.TOOL, 12).add(Aspect.HEAL, 10),
            6, -4, 2,
            TcStack.of("thaumcraft:alchemical_boiler")
        )
            .setPages(
                ResearchPage.text("tc.research_page.AM_MACHINES.1"),
                ResearchPage.infusion("AmAlchemicalBoiler"),
                ResearchPage.infusion("AmThirstyTank"),
                ResearchPage.infusion("AmMendingFont")
            )
            .setParents("AM_INVENTARIUM")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "AM_CURIOS",
            CATEGORY,
            new AspectList().add(Aspect.GREED, 12).add(Aspect.MIND, 10).add(Aspect.FIRE, 10).add(Aspect.TRAP, 12),
            4, -6, 2,
            TcStack.of("thaumcraft:avarice_pearl")
        )
            .setPages(
                ResearchPage.text("tc.research_page.AM_CURIOS.1"),
                ResearchPage.infusion("AmCrystalBrain"),
                ResearchPage.infusion("AmAvaricePearl"),
                ResearchPage.infusion("AmEmberHeart"),
                ResearchPage.infusion("AmEnderDisjunctionRing")
            )
            .setParents("AM_INVENTARIUM")
            .setSpecial()
            .registerResearchItem();

        // === QoL: Nodes & Infusion Altar ===
        new ResearchItem(
            "ULTIMATE_QOL",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 14).add(Aspect.ORDER, 14).add(Aspect.TRAP, 12).add(Aspect.MAGIC, 12),
            0, -6, 3,
            TcStack.of("thaumcraft:matrix_stabilizer")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ULTIMATE_QOL.1"),
                ResearchPage.infusion("QolFocusNodeJar"),
                ResearchPage.infusion("QolMatrixStabilizer"),
                ResearchPage.infusion("QolPrimordialPearl")
            )
            .setParents("NODE_EMPIRE")
            .setSpecial()
            .registerResearchItem();

        // === Thaumic Dyes / Ancient Runic Armor Sets ===
        new ResearchItem(
            "TD_RUNIC_GUARDIAN",
            CATEGORY,
            new AspectList().add(Aspect.ARMOR, 16).add(Aspect.ORDER, 14).add(Aspect.AURA, 12).add(Aspect.MAGIC, 12),
            -2, -7, 3,
            TcStack.of("thaumcraft:runic_guardian_helmet")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TD_RUNIC_GUARDIAN.1"),
                ResearchPage.infusion("TdRunicGuardianHelmet"),
                ResearchPage.infusion("TdRunicGuardianChestplate"),
                ResearchPage.infusion("TdRunicGuardianLeggings"),
                ResearchPage.infusion("TdRunicGuardianBoots")
            )
            .setParents("ULTIMATE_QOL")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TD_CRIMSON_PALADIN",
            CATEGORY,
            new AspectList().add(Aspect.ARMOR, 16).add(Aspect.WEAPON, 14).add(Aspect.FIRE, 14).add(Aspect.LIFE, 12),
            0, -8, 3,
            TcStack.of("thaumcraft:crimson_paladin_chestplate")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TD_CRIMSON_PALADIN.1"),
                ResearchPage.infusion("TdCrimsonPaladinHelmet"),
                ResearchPage.infusion("TdCrimsonPaladinChestplate"),
                ResearchPage.infusion("TdCrimsonPaladinLeggings"),
                ResearchPage.infusion("TdCrimsonPaladinBoots")
            )
            .setParents("ULTIMATE_QOL")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TD_ARCHMAGE_ROBES",
            CATEGORY,
            new AspectList().add(Aspect.MAGIC, 16).add(Aspect.AURA, 16).add(Aspect.CLOTH, 12).add(Aspect.SENSES, 12),
            2, -7, 3,
            TcStack.of("thaumcraft:archmage_hood")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TD_ARCHMAGE_ROBES.1"),
                ResearchPage.infusion("TdArchmageHood"),
                ResearchPage.infusion("TdArchmageRobe"),
                ResearchPage.infusion("TdArchmageLeggings"),
                ResearchPage.infusion("TdArchmageBoots")
            )
            .setParents("ULTIMATE_QOL")
            .setSpecial()
            .registerResearchItem();

        // === Base Comfort & Protection ===
        new ResearchItem(
            "SANCTUARY_BASE",
            CATEGORY,
            new AspectList().add(Aspect.ARMOR, 14).add(Aspect.ORDER, 14).add(Aspect.MECHANISM, 12).add(Aspect.HUNGER, 12),
            6, -6, 3,
            TcStack.of("thaumcraft:sanctuary_obelisk")
        )
            .setPages(
                ResearchPage.text("tc.research_page.SANCTUARY_BASE.1"),
                ResearchPage.infusion("BaseSanctuaryObelisk"),
                ResearchPage.infusion("BaseHungryNodeDispenser")
            )
            .setParents("AM_MACHINES")
            .setSpecial()
            .registerResearchItem();

        // === Endgame Golems ===
        new ResearchItem(
            "ULTIMATE_GOLEMS",
            CATEGORY,
            new AspectList().add(Aspect.SOUL, 16).add(Aspect.MOTION, 14).add(Aspect.MAGIC, 14).add(Aspect.VOID, 12),
            4, -8, 3,
            TcStack.of("thaumcraft:ichor_golem")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ULTIMATE_GOLEMS.1"),
                ResearchPage.infusion("UltimateGolemSilverwood"),
                ResearchPage.infusion("UltimateGolemVoid"),
                ResearchPage.infusion("UltimateGolemShadow"),
                ResearchPage.infusion("UltimateGolemIchor")
            )
            .setParents("SANCTUARY_BASE")
            .setSpecial()
            .registerResearchItem();

        // === Crystalline Essentia Vault & Alchemy Mastery ===
        new ResearchItem(
            "ESSENTIA_VAULT",
            CATEGORY,
            new AspectList().add(Aspect.VOID, 16).add(Aspect.CRYSTAL, 14).add(Aspect.EXCHANGE, 14).add(Aspect.FIRE, 12),
            8, -7, 3,
            TcStack.of("thaumcraft:essentia_crystallarium")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ESSENTIA_VAULT.1"),
                ResearchPage.infusion("UltimateEssentiaCrystallarium"),
                ResearchPage.infusion("UltimateIchorBellows"),
                ResearchPage.infusion("UltimateEssentiaLedger")
            )
            .setParents("SANCTUARY_BASE")
            .setSpecial()
            .registerResearchItem();

        // === Endgame Wand Foci (Stage 2) ===
        new ResearchItem(
            "ULTIMATE_FOCI",
            CATEGORY,
            new AspectList().add(Aspect.MAGIC, 16).add(Aspect.TRAVEL, 14).add(Aspect.SENSES, 14).add(Aspect.EXCHANGE, 14),
            6, -9, 3,
            TcStack.of("thaumcraft:focus_rift_blink")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ULTIMATE_FOCI.1"),
                ResearchPage.infusion("UltimateFocusNodeSeeker"),
                ResearchPage.infusion("UltimateFocusChronoDome"),
                ResearchPage.infusion("UltimateFocusRiftBlink"),
                ResearchPage.infusion("UltimateFocusArchitect")
            )
            .setParents("ESSENTIA_VAULT")
            .setSpecial()
            .registerResearchItem();

        // === Astral Travel & Portals (Stage 3) ===
        new ResearchItem(
            "ASTRAL_TRAVEL",
            CATEGORY,
            new AspectList().add(Aspect.TRAVEL, 16).add(Aspect.FLIGHT, 14).add(Aspect.ELDRITCH, 14).add(Aspect.ORDER, 12),
            8, -9, 3,
            TcStack.of("thaumcraft:astral_waystone")
        )
            .setPages(
                ResearchPage.text("tc.research_page.ASTRAL_TRAVEL.1"),
                ResearchPage.infusion("UltimateAstralWaystone"),
                ResearchPage.infusion("UltimatePortalGrimoire"),
                ResearchPage.infusion("UltimateArcaneLiftPad")
            )
            .setParents("ULTIMATE_FOCI")
            .setSpecial()
            .registerResearchItem();

        // === Pocket Plane Sanctuary (Stage 4) ===
        new ResearchItem(
            "POCKET_PLANE",
            CATEGORY,
            new AspectList().add(Aspect.VOID, 16).add(Aspect.TRAVEL, 16).add(Aspect.ORDER, 14).add(Aspect.MAGIC, 14),
            10, -8, 3,
            TcStack.of("thaumcraft:pocket_plane_key")
        )
            .setPages(
                ResearchPage.text("tc.research_page.POCKET_PLANE.1"),
                ResearchPage.infusion("UltimatePocketPlaneKey"),
                ResearchPage.infusion("UltimatePocketPlaneAnchor")
            )
            .setParents("ASTRAL_TRAVEL")
            .setSpecial()
            .registerResearchItem();

        // === Mage Comfort 2.0 (Stage 5) ===
        new ResearchItem(
            "MAGE_COMFORT_II",
            CATEGORY,
            new AspectList().add(Aspect.MIND, 16).add(Aspect.MAGIC, 14).add(Aspect.PLANT, 14).add(Aspect.CRYSTAL, 14),
            10, -6, 3,
            TcStack.of("thaumcraft:crystal_growth_totem")
        )
            .setPages(
                ResearchPage.text("tc.research_page.MAGE_COMFORT_II.1"),
                ResearchPage.infusion("UltimateInsightQuill"),
                ResearchPage.infusion("UltimateArcaneDisenchanter"),
                ResearchPage.infusion("UltimateCrystalGrowthTotem")
            )
            .setParents("POCKET_PLANE")
            .setSpecial()
            .registerResearchItem();

        // === Echoes of Thaumcraft 6 (v2.19.0) ===
        new ResearchItem(
            "TC6_ARTIFACTS",
            CATEGORY,
            new AspectList().add(Aspect.FLIGHT, 14).add(Aspect.HEAL, 14).add(Aspect.TRAVEL, 14).add(Aspect.AIR, 12),
            12, -5, 2,
            TcStack.of("thaumcraft:cloudstepper_ring")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_ARTIFACTS.1"),
                ResearchPage.infusion("Tc6CloudstepperRing"),
                ResearchPage.infusion("Tc6VerdantCharm"),
                ResearchPage.infusion("Tc6GrappleGun")
            )
            .setParents("MAGE_COMFORT_II")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TC6_ESSENTIA_DEVICES",
            CATEGORY,
            new AspectList().add(Aspect.EXCHANGE, 16).add(Aspect.AURA, 14).add(Aspect.CRAFT, 14).add(Aspect.MECHANISM, 12),
            12, -7, 2,
            TcStack.of("thaumcraft:essentia_transfuser_empty")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_ESSENTIA_DEVICES.1"),
                ResearchPage.infusion("Tc6TransfuserEmpty"),
                ResearchPage.infusion("Tc6TransfuserFill"),
                ResearchPage.infusion("Tc6WorkbenchCharger"),
                ResearchPage.infusion("Tc6PatternCrafter")
            )
            .setParents("MAGE_COMFORT_II")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TC6_FLUX_RIFTS",
            CATEGORY,
            new AspectList().add(Aspect.VOID, 18).add(Aspect.ELDRITCH, 18).add(Aspect.ENTROPY, 16).add(Aspect.TAINT, 14),
            12, -9, 3,
            TcStack.of("thaumcraft:flux_rift")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_FLUX_RIFTS.1"),
                ResearchPage.infusion("Tc6FluxRift"),
                ResearchPage.infusion("Tc6VoidSiphon"),
                ResearchPage.infusion("Tc6CausalityCollapser")
            )
            .setParents("TC6_ESSENTIA_DEVICES")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TC6_TURRETS_GAUNTLET",
            CATEGORY,
            new AspectList().add(Aspect.MAGIC, 20).add(Aspect.WEAPON, 18).add(Aspect.AURA, 18).add(Aspect.MECHANISM, 14),
            14, -7, 3,
            TcStack.of("thaumcraft:casters_gauntlet")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_TURRETS_GAUNTLET.1"),
                ResearchPage.infusion("Tc6CastersGauntlet"),
                ResearchPage.infusion("Tc6CrossbowTurret"),
                ResearchPage.infusion("Tc6AdvancedCrossbowTurret")
            )
            .setParents("TC6_ARTIFACTS", "TC6_ESSENTIA_DEVICES")
            .setSpecial()
            .registerResearchItem();

        // === Twilight Forest x Thaumcraft Cross-Mod Arcana (v2.20.0) ===
        new ResearchItem(
            "TWILIGHT_ARCANA",
            CATEGORY,
            new AspectList().add(Aspect.FIRE, 16).add(Aspect.COLD, 16).add(Aspect.AURA, 16).add(Aspect.PLANT, 14),
            14, -5, 3,
            TcStack.of("thaumcraft:twilight_scepter")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TWILIGHT_ARCANA.1"),
                ResearchPage.infusion("TfFocusHydraFlame"),
                ResearchPage.infusion("TfFocusSnowQueen"),
                ResearchPage.infusion("TfTwilightScepter")
            )
            .setParents("TC6_ARTIFACTS")
            .setSpecial()
            .registerResearchItem();

        // === TC6 & Thaumic Augmentation Legacy (v2.23.0) ===
        new ResearchItem(
            "TC6_AUGMENTATION",
            CATEGORY,
            new AspectList().add(Aspect.VOID, 18).add(Aspect.ORDER, 18).add(Aspect.WEAPON, 16).add(Aspect.MECHANISM, 16),
            15, -3, 3,
            TcStack.of("thaumcraft:impulse_cannon")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_AUGMENTATION.1"),
                ResearchPage.infusion("Tc6FluxCondenser"),
                ResearchPage.infusion("Tc6RiftStabilizer"),
                ResearchPage.infusion("Tc6RiftMover"),
                ResearchPage.infusion("Tc6ImpulseCannon")
            )
            .setParents("TC6_FLUX_RIFTS", "TC6_CASTERS_GAUNTLET")
            .setSpecial()
            .registerResearchItem();

        new ResearchItem(
            "TC6_CELESTIAL",
            CATEGORY,
            new AspectList().add(Aspect.LIGHT, 16).add(Aspect.SENSES, 16).add(Aspect.MINE, 16).add(Aspect.ARMOR, 14),
            15, -1, 2,
            TcStack.of("thaumcraft:celestial_sextant")
        )
            .setPages(
                ResearchPage.text("tc.research_page.TC6_CELESTIAL.1"),
                ResearchPage.infusion("Tc6ArcaneBore"),
                ResearchPage.infusion("Tc6LampOfInterdiction"),
                ResearchPage.infusion("Tc6CelestialSextant")
            )
            .setParents("TC6_ESSENTIA_DEVICES")
            .registerResearchItem();

        // === Mega-Node Apotheosis (v2.25.0) ===
        new ResearchItem(
            "MEGA_NODE_APOTHEOSIS",
            CATEGORY,
            new AspectList().add(Aspect.AURA, 24).add(Aspect.MAGIC, 24).add(Aspect.VOID, 20).add(Aspect.ORDER, 20),
            16, -2, 3,
            TcStack.of("thaumcraft:singularity_forge")
        )
            .setPages(
                ResearchPage.text("tc.research_page.MEGA_NODE_APOTHEOSIS.1"),
                ResearchPage.text("tc.research_page.MEGA_NODE_APOTHEOSIS.2"),
                ResearchPage.infusion("MegaSingularityForge"),
                ResearchPage.infusion("MegaAscensionResonator")
            )
            .setParents("TC6_AUGMENTATION", "KAMI_ICHOR")
            .setSpecial()
            .registerResearchItem();
    }
}
