package com.example.data.catalog

import com.example.data.model.ComponentGroup
import com.example.data.model.CostTier
import com.example.data.model.MaterialSpec

object MaterialsCatalog {
    val all: List<MaterialSpec> = listOf(
        // BLOCK
        MaterialSpec(
            id = "blk_cast_iron",
            name = "Grey Cast Iron",
            componentGroup = ComponentGroup.BLOCK,
            weightDeltaKg = 34f,
            maxBoostPsi = 30,
            maxSafeRpm = 8500,
            maxTempC = 620,
            maxTorqueLbFt = 950,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Very Low",
            dailyReliabilityNote = "Heavy but nearly indestructible under extreme boost and heat.",
            tradeOffSummary = "Huge strength ceiling and cylinder wall rigidity, but adds front-end weight and sheds heat slower than aluminum."
        ),
        MaterialSpec(
            id = "blk_al_356",
            name = "356 Cast Aluminum",
            componentGroup = ComponentGroup.BLOCK,
            weightDeltaKg = 0f,
            maxBoostPsi = 16,
            maxSafeRpm = 7800,
            maxTempC = 320,
            maxTorqueLbFt = 540,
            costTier = CostTier.STREET,
            thermalExpansionLabel = "Moderate",
            dailyReliabilityNote = "Balanced OEM standard with great cooling and low mass.",
            tradeOffSummary = "Saves ~34 kg over iron and warms up quickly with superior heat dissipation, though open-deck walls flex at high boost."
        ),
        MaterialSpec(
            id = "blk_billet_al",
            name = "6061-T6 Billet Aluminum",
            componentGroup = ComponentGroup.BLOCK,
            weightDeltaKg = -6f,
            maxBoostPsi = 38,
            maxSafeRpm = 9500,
            maxTempC = 390,
            maxTorqueLbFt = 1200,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "Moderate-High",
            dailyReliabilityNote = "Race-grade precision machining; overkill for street commuting.",
            tradeOffSummary = "Lightest high-strength option with massive rigidity, but costs significantly more and requires frequent sealing checks.",
            hpBonusFactor = 1.02f
        ),

        // CRANKSHAFT
        MaterialSpec(
            id = "crk_cast_nodular",
            name = "Nodular Cast Iron",
            componentGroup = ComponentGroup.CRANKSHAFT,
            weightDeltaKg = 2f,
            maxBoostPsi = 12,
            maxSafeRpm = 6800,
            maxTempC = 480,
            maxTorqueLbFt = 420,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Smooth, affordable, and long-lasting inside factory RPM limits.",
            tradeOffSummary = "Great value for daily drivers, but grain structure fatigues rapidly past 6,800 RPM or heavy boost spikes."
        ),
        MaterialSpec(
            id = "crk_forged_4340",
            name = "Forged 4340 Chromoly",
            componentGroup = ComponentGroup.CRANKSHAFT,
            weightDeltaKg = 0f,
            maxBoostPsi = 28,
            maxSafeRpm = 8800,
            maxTempC = 520,
            maxTorqueLbFt = 860,
            costTier = CostTier.PERFORMANCE,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Tough street-strip benchmark with high fatigue resistance.",
            tradeOffSummary = "Aligned forged grain structure handles twice the bending stress of cast iron without cracking under boost.",
            hpBonusFactor = 1.01f
        ),
        MaterialSpec(
            id = "crk_billet_steel",
            name = "Billet EN40B Steel",
            componentGroup = ComponentGroup.CRANKSHAFT,
            weightDeltaKg = -1.8f,
            maxBoostPsi = 40,
            maxSafeRpm = 10200,
            maxTempC = 550,
            maxTorqueLbFt = 1300,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Pro motorsport strength; zero compromise for high-RPM endurance.",
            tradeOffSummary = "Knife-edged counterweights cut rotating inertia for faster revving, at steep machining cost.",
            hpBonusFactor = 1.03f
        ),

        // PISTONS
        MaterialSpec(
            id = "pst_cast_hypereutectic",
            name = "Hypereutectic Cast Al",
            componentGroup = ComponentGroup.PISTONS,
            weightDeltaKg = 0f,
            maxBoostPsi = 9,
            maxSafeRpm = 7200,
            maxTempC = 310,
            maxTorqueLbFt = 430,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Very Low",
            dailyReliabilityNote = "Quiet cold starts, tight ring seal, ideal for stock emissions & NA engines.",
            tradeOffSummary = "High silicon content controls expansion so skirts run quietly, but it becomes brittle under knock or high boost."
        ),
        MaterialSpec(
            id = "pst_forged_4032",
            name = "4032 Forged Aluminum",
            componentGroup = ComponentGroup.PISTONS,
            weightDeltaKg = -0.3f,
            maxBoostPsi = 19,
            maxSafeRpm = 8400,
            maxTempC = 380,
            maxTorqueLbFt = 720,
            costTier = CostTier.STREET,
            thermalExpansionLabel = "Low-Moderate",
            dailyReliabilityNote = "Best all-around forged piston for spirited street turbo setups.",
            tradeOffSummary = "Stronger than cast while keeping tighter cold clearances for quiet daily driving and clean oil control.",
            hpBonusFactor = 1.01f
        ),
        MaterialSpec(
            id = "pst_forged_2618",
            name = "2618 Forged Aluminum",
            componentGroup = ComponentGroup.PISTONS,
            weightDeltaKg = -0.5f,
            maxBoostPsi = 35,
            maxSafeRpm = 9600,
            maxTempC = 440,
            maxTorqueLbFt = 1150,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "High (Cold Slap)",
            dailyReliabilityNote = "Needs careful warm-up; looser clearances may tick slightly when cold.",
            tradeOffSummary = "Ductile aerospace alloy bends rather than shatters during high-boost spikes or heavy detonation.",
            hpBonusFactor = 1.02f
        ),

        // RODS
        MaterialSpec(
            id = "rod_powdered_metal",
            name = "Powdered-Metal OEM",
            componentGroup = ComponentGroup.RODS,
            weightDeltaKg = 0f,
            maxBoostPsi = 10,
            maxSafeRpm = 7100,
            maxTempC = 430,
            maxTorqueLbFt = 420,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Precise fractured-cap fit for quiet factory longevity.",
            tradeOffSummary = "Cheap to mass-produce with tight tolerances, yet snap suddenly if over-boosted or hydolocked."
        ),
        MaterialSpec(
            id = "rod_forged_hbeam",
            name = "Forged 4340 H-Beam",
            componentGroup = ComponentGroup.RODS,
            weightDeltaKg = 0.6f,
            maxBoostPsi = 30,
            maxSafeRpm = 9000,
            maxTempC = 510,
            maxTorqueLbFt = 950,
            costTier = CostTier.PERFORMANCE,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Heavy-duty boost insurance for modified street and track builds.",
            tradeOffSummary = "H-Beam cross-section resists buckling under huge cylinder pressure with a modest reciprocating weight increase.",
            hpBonusFactor = 1.01f
        ),
        MaterialSpec(
            id = "rod_titanium",
            name = "Forged Titanium",
            componentGroup = ComponentGroup.RODS,
            weightDeltaKg = -1.7f,
            maxBoostPsi = 26,
            maxSafeRpm = 10800,
            maxTempC = 560,
            maxTorqueLbFt = 880,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "Very Low",
            dailyReliabilityNote = "Reduces bearing stress at extreme RPM; strict inspection interval required.",
            tradeOffSummary = "Slashes reciprocating mass dramatically for lightning-fast throttle response and safe high-RPM spin.",
            hpBonusFactor = 1.04f
        ),

        // HEAD
        MaterialSpec(
            id = "hd_cast_iron",
            name = "Cast Iron Head",
            componentGroup = ComponentGroup.HEAD,
            weightDeltaKg = 18f,
            maxBoostPsi = 26,
            maxSafeRpm = 7000,
            maxTempC = 640,
            maxTorqueLbFt = 900,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Resists warping during overheating, but holds heat in combustion chambers.",
            tradeOffSummary = "Retains heat that increases knock tendency on pump gas, though very durable and cheap to repair."
        ),
        MaterialSpec(
            id = "hd_cast_al",
            name = "A356 Cast Aluminum",
            componentGroup = ComponentGroup.HEAD,
            weightDeltaKg = 0f,
            maxBoostPsi = 24,
            maxSafeRpm = 9200,
            maxTempC = 340,
            maxTorqueLbFt = 880,
            costTier = CostTier.STREET,
            thermalExpansionLabel = "Moderate",
            dailyReliabilityNote = "Modern OEM standard enabling higher compression safely.",
            tradeOffSummary = "Pulls heat away from the chamber roughly 3× faster than iron so you can run more timing or compression without knock.",
            hpBonusFactor = 1.02f
        ),
        MaterialSpec(
            id = "hd_cnc_billet",
            name = "CNC-Ported Billet Al",
            componentGroup = ComponentGroup.HEAD,
            weightDeltaKg = -2.5f,
            maxBoostPsi = 38,
            maxSafeRpm = 10500,
            maxTempC = 390,
            maxTorqueLbFt = 1200,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "Moderate",
            dailyReliabilityNote = "Optimized port velocity for peak airflow at high RPM.",
            tradeOffSummary = "Delivers major volumetric efficiency gains at high revs, trading away low-cost simplicity.",
            hpBonusFactor = 1.06f
        ),

        // VALVES
        MaterialSpec(
            id = "vlv_stainless",
            name = "Stainless Steel",
            componentGroup = ComponentGroup.VALVES,
            weightDeltaKg = 0f,
            maxBoostPsi = 18,
            maxSafeRpm = 7800,
            maxTempC = 760,
            maxTorqueLbFt = 780,
            costTier = CostTier.BUDGET,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Dependable street choice with great valve-seat longevity.",
            tradeOffSummary = "Affordable and tough, though heavier valve heads invite valve float at high RPM."
        ),
        MaterialSpec(
            id = "vlv_sodium_inconel",
            name = "Sodium-Filled Inconel",
            componentGroup = ComponentGroup.VALVES,
            weightDeltaKg = -0.1f,
            maxBoostPsi = 36,
            maxSafeRpm = 9000,
            maxTempC = 980,
            maxTorqueLbFt = 1150,
            costTier = CostTier.PERFORMANCE,
            thermalExpansionLabel = "Low",
            dailyReliabilityNote = "Purpose-built to survive relentless turbo exhaust gas heat.",
            tradeOffSummary = "Liquid sodium inside the stem transfers heat rapidly to the guide, sharply cutting pre-ignition risk under boost.",
            hpBonusFactor = 1.02f
        ),
        MaterialSpec(
            id = "vlv_titanium",
            name = "Titanium Valves",
            componentGroup = ComponentGroup.VALVES,
            weightDeltaKg = -0.4f,
            maxBoostPsi = 26,
            maxSafeRpm = 11000,
            maxTempC = 820,
            maxTorqueLbFt = 920,
            costTier = CostTier.RACE,
            thermalExpansionLabel = "Very Low",
            dailyReliabilityNote = "Crisp high-RPM control; requires coated seats and routine checks.",
            tradeOffSummary = "40% lighter than steel, letting valves snap shut cleanly well past 9,000 RPM without float.",
            hpBonusFactor = 1.03f
        )
    )

    fun forGroup(group: ComponentGroup): List<MaterialSpec> = all.filter { it.componentGroup == group }

    fun byId(id: String?, fallbackGroup: ComponentGroup): MaterialSpec {
        return all.firstOrNull { it.id == id } ?: forGroup(fallbackGroup).first()
    }

    val defaultStreetMap: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_al_356",
        ComponentGroup.CRANKSHAFT to "crk_cast_nodular",
        ComponentGroup.PISTONS to "pst_cast_hypereutectic",
        ComponentGroup.RODS to "rod_powdered_metal",
        ComponentGroup.HEAD to "hd_cast_al",
        ComponentGroup.VALVES to "vlv_stainless"
    )

    val defaultPerformanceMap: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_al_356",
        ComponentGroup.CRANKSHAFT to "crk_forged_4340",
        ComponentGroup.PISTONS to "pst_forged_4032",
        ComponentGroup.RODS to "rod_forged_hbeam",
        ComponentGroup.HEAD to "hd_cast_al",
        ComponentGroup.VALVES to "vlv_sodium_inconel"
    )
}
