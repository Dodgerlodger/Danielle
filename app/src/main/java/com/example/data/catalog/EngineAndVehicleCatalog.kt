package com.example.data.catalog

import com.example.data.model.ComponentGroup
import com.example.data.model.EngineLayout
import com.example.data.model.EnginePartSpec
import com.example.data.model.EnginePlatform
import com.example.data.model.FuelType
import com.example.data.model.InductionType
import com.example.data.model.QuickQuizQuestion
import com.example.data.model.RepairStep
import com.example.data.model.SkillLevel
import com.example.data.model.StorageTier
import com.example.data.model.Subsystem
import com.example.data.model.VehicleRepairTutorial

object EngineAndVehicleCatalog {

    private fun baseParts(
        prefix: String,
        sparkCount: Int,
        materials: Map<ComponentGroup, String> = MaterialsCatalog.defaultStreetMap
    ): List<EnginePartSpec> {
        val blockMat = MaterialsCatalog.byId(materials[ComponentGroup.BLOCK], ComponentGroup.BLOCK).name
        val crankMat = MaterialsCatalog.byId(materials[ComponentGroup.CRANKSHAFT], ComponentGroup.CRANKSHAFT).name
        val pistonMat = MaterialsCatalog.byId(materials[ComponentGroup.PISTONS], ComponentGroup.PISTONS).name
        val headMat = MaterialsCatalog.byId(materials[ComponentGroup.HEAD], ComponentGroup.HEAD).name
        val valveMat = MaterialsCatalog.byId(materials[ComponentGroup.VALVES], ComponentGroup.VALVES).name
        return listOf(
            EnginePartSpec(
                id = "${prefix}_block",
                name = "Engine Block",
                subsystem = Subsystem.BOTTOM_END,
                orderIndex = 1,
                material = blockMat,
                torqueSpec = "Foundation Casting",
                roleSummary = "Structural backbone housing cylinder bores, coolant jackets, and oil galleries.",
                failureSymptom = "Coolant leaks, hairline cracks, or scored cylinder walls."
            ),
            EnginePartSpec(
                id = "${prefix}_crank",
                name = "Crankshaft & Main Bearings",
                subsystem = Subsystem.BOTTOM_END,
                orderIndex = 2,
                material = crankMat,
                torqueSpec = "65 Nm + 90°",
                roleSummary = "Converts linear piston force into smooth rotational torque for the transmission.",
                failureSymptom = "Deep knocking under load and sudden drop in oil pressure."
            ),
            EnginePartSpec(
                id = "${prefix}_pistons",
                name = "Pistons & Connecting Rods",
                subsystem = Subsystem.BOTTOM_END,
                orderIndex = 3,
                material = pistonMat,
                torqueSpec = "48 Nm (Rod Caps)",
                roleSummary = "Seals combustion gases with rings and transmits expanding cylinder pressure to the crank.",
                failureSymptom = "Blue exhaust smoke, low compression, or blow-by."
            ),
            EnginePartSpec(
                id = "${prefix}_oilpump",
                name = "Oil Pump & Pickup Pan",
                subsystem = Subsystem.COOLING,
                orderIndex = 4,
                material = "Hardened Sintered Steel / Aluminum Pan",
                torqueSpec = "12 Nm (Pan Bolts)",
                roleSummary = "Pressurizes motor oil across bearings, cylinder walls, and overhead cams.",
                failureSymptom = "Dashboard oil warning light and noisy hydraulic lifters."
            ),
            EnginePartSpec(
                id = "${prefix}_head",
                name = "Cylinder Head & MLS Gasket",
                subsystem = Subsystem.VALVETRAIN,
                orderIndex = 5,
                material = headMat,
                torqueSpec = "40 Nm -> 70 Nm -> +90°",
                roleSummary = "Caps combustion chambers and directs intake air and exhaust gases cleanly.",
                failureSymptom = "White exhaust steam, overheating, or milky coolant."
            ),
            EnginePartSpec(
                id = "${prefix}_cams",
                name = "DOHC Camshafts & Valves",
                subsystem = Subsystem.VALVETRAIN,
                orderIndex = 6,
                material = valveMat,
                torqueSpec = "14 Nm (Cam Caps)",
                roleSummary = "Opens and closes intake/exhaust valves synchronized to crankshaft rotation.",
                failureSymptom = "Ticking top-end noise, sluggish RPM climb, or rough idle."
            ),
            EnginePartSpec(
                id = "${prefix}_timing",
                name = "Timing Chain & Tensioner",
                subsystem = Subsystem.VALVETRAIN,
                orderIndex = 7,
                material = "Roller Steel Chain / Hydraulic Guide",
                torqueSpec = "24 Nm (Tensioner)",
                roleSummary = "Locks crankshaft and camshafts in exact 2:1 phase alignment.",
                failureSymptom = "Cold-start rattle, check engine P0016, or valve-piston contact."
            ),
            EnginePartSpec(
                id = "${prefix}_fuelrail",
                name = "Fuel Rail & Injectors",
                subsystem = Subsystem.FUEL_AIR,
                orderIndex = 8,
                material = "Stainless Rail / Piezo Injectors",
                torqueSpec = "21 Nm (Rail Bolts)",
                roleSummary = "Atomizes pressurized gasoline into the intake port or cylinder chamber.",
                failureSymptom = "Hard cold starts, lean misfires, and poor fuel economy."
            ),
            EnginePartSpec(
                id = "${prefix}_sparks",
                name = "Spark Plugs & Coils (x$sparkCount)",
                subsystem = Subsystem.IGNITION,
                orderIndex = 9,
                material = "Iridium Electrode / Ceramic Insulator",
                torqueSpec = "18–25 Nm (Dry Thread)",
                roleSummary = "Delivers a high-voltage arc just before Top Dead Center to ignite the mixture.",
                failureSymptom = "Rough idle, hesitation under throttle, and flashing MIL."
            )
        )
    }

    private val ironBlockTurboMap: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_cast_iron",
        ComponentGroup.CRANKSHAFT to "crk_forged_4340",
        ComponentGroup.PISTONS to "pst_forged_2618",
        ComponentGroup.RODS to "rod_forged_hbeam",
        ComponentGroup.HEAD to "hd_cast_al",
        ComponentGroup.VALVES to "vlv_sodium_inconel"
    )

    private val superchargedV8Map: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_cast_iron",
        ComponentGroup.CRANKSHAFT to "crk_forged_4340",
        ComponentGroup.PISTONS to "pst_forged_4032",
        ComponentGroup.RODS to "rod_forged_hbeam",
        ComponentGroup.HEAD to "hd_cast_al",
        ComponentGroup.VALVES to "vlv_sodium_inconel"
    )

    private val ironBlockOhvMap: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_cast_iron",
        ComponentGroup.CRANKSHAFT to "crk_cast_nodular",
        ComponentGroup.PISTONS to "pst_cast_hypereutectic",
        ComponentGroup.RODS to "rod_powdered_metal",
        ComponentGroup.HEAD to "hd_cast_iron",
        ComponentGroup.VALVES to "vlv_stainless"
    )

    private val raceFlat6Map: Map<ComponentGroup, String> = mapOf(
        ComponentGroup.BLOCK to "blk_al_356",
        ComponentGroup.CRANKSHAFT to "crk_billet_steel",
        ComponentGroup.PISTONS to "pst_forged_4032",
        ComponentGroup.RODS to "rod_titanium",
        ComponentGroup.HEAD to "hd_cnc_billet",
        ComponentGroup.VALVES to "vlv_titanium"
    )

    val engines: List<EnginePlatform> = listOf(
        // JAPAN — Honda, Toyota, Subaru, Nissan, Mazda
        EnginePlatform(
            id = "k20_i4",
            code = "K20C2",
            name = "2.0L DOHC Inline-4",
            vehicleFitment = "Honda Civic Sport",
            layout = EngineLayout.INLINE_4,
            displacementLiters = 2.0f,
            compressionRatio = "10.8:1",
            horsepower = 158,
            redlineRpm = 6700,
            firingOrder = "1-3-4-2",
            storageTier = StorageTier.LITE,
            parts = baseParts("k20", 4, MaterialsCatalog.defaultStreetMap),
            boreMm = 86.0f,
            strokeMm = 86.0f,
            compressionValue = 10.8f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = MaterialsCatalog.defaultStreetMap
        ),
        EnginePlatform(
            id = "2gr_v6",
            code = "2GR-FE",
            name = "3.5L Dual VVT-i V6",
            vehicleFitment = "Toyota Camry XSE",
            layout = EngineLayout.V6,
            displacementLiters = 3.5f,
            compressionRatio = "10.8:1",
            horsepower = 301,
            redlineRpm = 6600,
            firingOrder = "1-2-3-4-5-6",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("2gr", 6, MaterialsCatalog.defaultStreetMap),
            boreMm = 94.0f,
            strokeMm = 83.0f,
            compressionValue = 10.8f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = MaterialsCatalog.defaultStreetMap
        ),
        EnginePlatform(
            id = "2jz_gte",
            code = "2JZ-GTE",
            name = "3.0L Twin-Turbo Inline-6",
            vehicleFitment = "Toyota Supra MK4",
            layout = EngineLayout.INLINE_6,
            displacementLiters = 3.0f,
            compressionRatio = "8.5:1",
            horsepower = 320,
            redlineRpm = 6800,
            firingOrder = "1-5-3-6-2-4",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("2jz", 6, ironBlockTurboMap),
            boreMm = 86.0f,
            strokeMm = 86.0f,
            compressionValue = 8.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 12.0f,
            fuelType = FuelType.OCT_93,
            materialIds = ironBlockTurboMap
        ),
        EnginePlatform(
            id = "fa20_boxer",
            code = "FA20F",
            name = "2.0L Direct-Injected Boxer",
            vehicleFitment = "Subaru WRX",
            layout = EngineLayout.BOXER_4,
            displacementLiters = 2.0f,
            compressionRatio = "10.6:1",
            horsepower = 268,
            redlineRpm = 6700,
            firingOrder = "1-3-2-4",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("fa20", 4, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 86.0f,
            strokeMm = 86.0f,
            compressionValue = 10.6f,
            inductionType = InductionType.TURBO,
            boostPsi = 13.5f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "rb26_dett",
            code = "RB26DETT",
            name = "2.6L Twin-Turbo Inline-6",
            vehicleFitment = "Nissan Skyline GT-R",
            layout = EngineLayout.INLINE_6,
            displacementLiters = 2.6f,
            compressionRatio = "8.5:1",
            horsepower = 320,
            redlineRpm = 8000,
            firingOrder = "1-5-3-6-2-4",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("rb26", 6, ironBlockTurboMap),
            boreMm = 86.0f,
            strokeMm = 73.7f,
            compressionValue = 8.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 11.5f,
            fuelType = FuelType.OCT_93,
            materialIds = ironBlockTurboMap
        ),
        EnginePlatform(
            id = "vr38_dett",
            code = "VR38DETT",
            name = "3.8L Twin-Turbo V6",
            vehicleFitment = "Nissan GT-R R35",
            layout = EngineLayout.V6,
            displacementLiters = 3.8f,
            compressionRatio = "9.0:1",
            horsepower = 565,
            redlineRpm = 7100,
            firingOrder = "1-2-3-4-5-6",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("vr38", 6, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 95.5f,
            strokeMm = 88.4f,
            compressionValue = 9.0f,
            inductionType = InductionType.TURBO,
            boostPsi = 14.5f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "skyactiv_25t",
            code = "PY-VPTS",
            name = "2.5L Skyactiv-G Turbo I4",
            vehicleFitment = "Mazda Mazda3 Turbo",
            layout = EngineLayout.INLINE_4,
            displacementLiters = 2.5f,
            compressionRatio = "10.5:1",
            horsepower = 250,
            redlineRpm = 6300,
            firingOrder = "1-3-4-2",
            storageTier = StorageTier.LITE,
            parts = baseParts("maz25", 4, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 89.0f,
            strokeMm = 100.0f,
            compressionValue = 10.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 11.0f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),

        // AMERICAN — Ford, Chevrolet, Dodge, Jeep
        EnginePlatform(
            id = "coyote_v8",
            code = "Coyote 5.0",
            name = "5.0L Ti-VCT V8",
            vehicleFitment = "Ford Mustang GT",
            layout = EngineLayout.V8,
            displacementLiters = 5.0f,
            compressionRatio = "12.0:1",
            horsepower = 460,
            redlineRpm = 7500,
            firingOrder = "1-5-4-8-6-3-7-2",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("coy", 8, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 93.0f,
            strokeMm = 92.7f,
            compressionValue = 12.0f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "chevy_ls3",
            code = "LS3 6.2",
            name = "6.2L OHV Small-Block V8",
            vehicleFitment = "Chevrolet Camaro SS",
            layout = EngineLayout.V8,
            displacementLiters = 6.2f,
            compressionRatio = "10.7:1",
            horsepower = 430,
            redlineRpm = 6600,
            firingOrder = "1-8-7-2-6-5-4-3",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("ls3", 8, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 103.25f,
            strokeMm = 92.0f,
            compressionValue = 10.7f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "dodge_hellcat",
            code = "HEMI 6.2 SC",
            name = "6.2L Supercharged V8",
            vehicleFitment = "Dodge Challenger Hellcat",
            layout = EngineLayout.V8,
            displacementLiters = 6.2f,
            compressionRatio = "9.5:1",
            horsepower = 717,
            redlineRpm = 6200,
            firingOrder = "1-8-4-3-6-5-7-2",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("hlct", 8, superchargedV8Map),
            boreMm = 103.9f,
            strokeMm = 90.9f,
            compressionValue = 9.5f,
            inductionType = InductionType.SUPERCHARGED,
            boostPsi = 11.6f,
            fuelType = FuelType.OCT_93,
            materialIds = superchargedV8Map
        ),
        EnginePlatform(
            id = "dodge_392",
            code = "HEMI 392",
            name = "6.4L Apache V8",
            vehicleFitment = "Dodge Charger Scat Pack",
            layout = EngineLayout.V8,
            displacementLiters = 6.4f,
            compressionRatio = "10.9:1",
            horsepower = 485,
            redlineRpm = 6400,
            firingOrder = "1-8-4-3-6-5-7-2",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("h392", 16, superchargedV8Map),
            boreMm = 103.9f,
            strokeMm = 94.5f,
            compressionValue = 10.9f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_91,
            materialIds = superchargedV8Map
        ),
        EnginePlatform(
            id = "dodge_viper_v10",
            code = "Viper 8.4",
            name = "8.4L Naturally Aspirated V10",
            vehicleFitment = "Dodge Viper SRT",
            layout = EngineLayout.V10,
            displacementLiters = 8.4f,
            compressionRatio = "10.2:1",
            horsepower = 645,
            redlineRpm = 6400,
            firingOrder = "1-10-9-4-3-6-5-8-7-2",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("vpr", 10, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 103.0f,
            strokeMm = 100.6f,
            compressionValue = 10.2f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "dodge_hurricane",
            code = "Hurricane 3.0",
            name = "3.0L Twin-Turbo Inline-6",
            vehicleFitment = "Dodge Charger Sixpack",
            layout = EngineLayout.INLINE_6,
            displacementLiters = 3.0f,
            compressionRatio = "9.5:1",
            horsepower = 550,
            redlineRpm = 6100,
            firingOrder = "1-5-3-6-2-4",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("hur", 6, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 84.0f,
            strokeMm = 90.0f,
            compressionValue = 9.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 22.0f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "chrysler_52_318",
            code = "5.2L Magnum",
            name = "5.2L (318 ci) LA / Magnum V8",
            vehicleFitment = "Dodge Ram · Dakota · Jeep ZJ",
            layout = EngineLayout.V8,
            displacementLiters = 5.2f,
            compressionRatio = "9.1:1",
            horsepower = 230,
            redlineRpm = 5200,
            firingOrder = "1-8-4-3-6-5-7-2",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("m318", 8, ironBlockOhvMap),
            boreMm = 99.3f,
            strokeMm = 84.1f,
            compressionValue = 9.1f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1967–1991 (LA) · 1992–2003 (Magnum)",
            factoryFitments = listOf(
                "1967–1976 Dodge Dart / Charger / Coronet (LA 318)",
                "1967–1974 Plymouth Barracuda / Duster / Satellite (LA 318)",
                "1978–1989 Chrysler Fifth Avenue / Cordoba / New Yorker (LA 318)",
                "1992–2001 Dodge Ram 1500 / 2500 & Ram Van (5.2L Magnum)",
                "1992–1999 Dodge Dakota & 1998–2000 Durango (5.2L Magnum)",
                "1993–1998 Jeep Grand Cherokee ZJ (5.2L Magnum)"
            ),
            howItsMade = "Built at Chrysler's Mound Road and Toluca engine plants using sand-cast grey iron deep-skirt cylinder blocks with thick siamesed cooling jackets and precision-honed 3.910-inch bores. It uses a single center-mounted hydraulic roller camshaft (introduced with Magnum in 1992), pushrods operating stud-mounted stamped-steel rockers inside cast-iron wedge heads, an internally balanced nodular-iron crankshaft, and hypereutectic aluminum pistons. In 1992, Chrysler upgraded oiling through hollow pushrods, raised compression to 9.1:1, and added a two-piece aluminum 'kegger' barrel intake manifold with multi-port sequential EFI."
        ),
        EnginePlatform(
            id = "chrysler_59_360",
            code = "5.9L SLT V8",
            name = "5.9L (360 ci) Magnum V8 · SLT",
            vehicleFitment = "Ram 1500 · 2500 · 3500 SLT",
            layout = EngineLayout.V8,
            displacementLiters = 5.9f,
            compressionRatio = "8.9:1",
            horsepower = 250,
            redlineRpm = 5200,
            firingOrder = "1-8-4-3-6-5-7-2",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("m360", 8, ironBlockOhvMap),
            boreMm = 101.6f,
            strokeMm = 90.9f,
            compressionValue = 8.9f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1971–1992 (LA) · 1993–2003 (Ram 1500 / 2500 / 3500 SLT Magnum)",
            factoryFitments = listOf(
                "1994–2001 Dodge Ram 1500 SLT / Sport / Laramie (5.9L Magnum, 245 hp)",
                "1994–2002 Dodge Ram 2500 SLT Light-Duty & Heavy-Duty (5.9L Magnum V8)",
                "1994–2002 Dodge Ram 3500 SLT Dually / Chassis Cab (5.9L Magnum V8)",
                "1998–2003 Dodge Dakota R/T & Durango R/T / SLT (5.9L Magnum)",
                "1998 Jeep Grand Cherokee 5.9 Limited ZJ (245 hp Factory Special)",
                "1971–1976 Dodge Dart 360 / Charger & 1978–1979 Lil' Red Express (LA 360)"
            ),
            howItsMade = "Built from a sand-cast grey iron deep-skirt block with 4.000-inch bores and a 3.580-inch stroke, assembled at Chrysler's Mound Road & Toluca plants. The Magnum update (1993+) brought a hydraulic roller cam with 1.6:1 rockers, hollow-pushrod oiling, externally balanced nodular-iron crank (weighted flexplate/balancer), iron wedge heads, and a two-piece aluminum 'kegger' barrel intake manifold with sequential EFI.",
            knownProblems = listOf(
                "Blown Intake Plenum Belly-Pan Gasket: #1 failure — oil gets sucked from lifter valley, causing burning oil, heavy detonation ping, and clogged catalytic converters.",
                "Cracked Cylinder Heads Between Valve Seats: Thin castings on stock 5.9L Magnum heads crack easily if overheated; look for coolant loss or white smoke.",
                "46RE / 47RE Automatic Transmission Wear: Overdrive bands, governor pressure solenoid, and torque converter drainback fail early under towing loads.",
                "Front-End 'Death Wobble' (2500/3500 Solid Axle): Worn track bar, ball joints, drag link, and steering gearbox play trigger violent shaking over bumps.",
                "Timing Chain Stretch & Plastic-Edged Oil Sludging: Older 5.9s develop lazy timing, rough cold starts, and CEL P0016/P0340 sync codes.",
                "Cracked Dashboard & Leaking Heater Core: Brittle 2nd-gen Ram dash tops shatter and evaporator/heater cores require full dash pull.",
                "Exhaust Manifold Bolts & Rear Main Seal Leaks: Heat cycles snap manifold studs and age hardens the two-piece rear main seal.",
                "Freeze Plugs & Water Pump Bypass Hose: Steel core plugs behind the engine mounts rust through silently until sudden coolant loss."
            )
        ),
        EnginePlatform(
            id = "ram_59_cummins",
            code = "5.9L Cummins",
            name = "5.9L 12V / 24V Turbo Diesel I6 (Ref.)",
            vehicleFitment = "Ram 2500 · 3500 SLT HD",
            layout = EngineLayout.INLINE_6,
            displacementLiters = 5.9f,
            compressionRatio = "17.2:1",
            horsepower = 245,
            redlineRpm = 3200,
            firingOrder = "1-5-3-6-2-4",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("cum", 6, ironBlockTurboMap),
            boreMm = 102.0f,
            strokeMm = 120.0f,
            compressionValue = 13.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 20.0f,
            fuelType = FuelType.E85,
            materialIds = ironBlockTurboMap,
            factoryYears = "1989–1998 (12V 6BT) · 1998.5–2002 (24V ISB) · 2003–2007 (Common-Rail)",
            factoryFitments = listOf(
                "1994–1998 Dodge Ram 2500 / 3500 SLT (5.9L 12-Valve Cummins · P7100 Pump)",
                "1998.5–2002 Dodge Ram 2500 / 3500 SLT (5.9L 24-Valve Cummins · VP44 Pump)",
                "2003–2007 Dodge Ram 2500 / 3500 SLT (5.9L Common-Rail Turbo Diesel)"
            ),
            howItsMade = "Cast in Columbus, Indiana by Cummins using a massive deep-skirt, non-sleeved grey iron straight-6 block with a forged-steel 7-main-bearing crankshaft built for heavy industrial longevity. Long 120 mm stroke produces massive low-RPM pulling torque, fed by a Bosch P7100 mechanical pump (12V), VP44 rotary electronic pump (24V), or Bosch CP3 high-pressure common-rail (2003–2007). Note: Dyno curve above uses our educational gas/high-octane model scaled for comparison.",
            knownProblems = listOf(
                "Killer Dowel Pin (KDP) on 12V & Early 24V: A loose steel alignment pin walks out of the timing cover and drops straight into cam/crank timing gears.",
                "Block #53 Casting Cracks (1998.5–2001): Thinner water-jacket casting on blocks stamped '53' can crack along the passenger side near freeze plugs.",
                "VP44 Injection Pump & Weak Lift Pump (24V): Factory tank/block lift pumps starve the VP44 of cooling fuel flow, burning out expensive electronics.",
                "47RE / 48RE Transmission Slipping: High diesel torque quickly overwhelms factory torque converters and clutches without upgrades.",
                "Heavy Front-End Ball Joints & Steering Box Play: Diesel block weight eats ball joints, tie rods, and trac-bars quickly on 2500/3500 SLT rigs.",
                "Grid Heater & Cracked 2nd-Gen Dashboard: Aged intake heater relays stick ON draining batteries, and sun-baked dash pads crack severely."
            )
        ),
        EnginePlatform(
            id = "chevy_53_lm7",
            code = "Vortec 5.3",
            name = "5.3L LM7 / LS Pickup V8",
            vehicleFitment = "Chevy Silverado 1500 · Tahoe",
            layout = EngineLayout.V8,
            displacementLiters = 5.3f,
            compressionRatio = "9.5:1",
            horsepower = 295,
            redlineRpm = 5800,
            firingOrder = "1-8-7-2-6-5-4-3",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("lm7", 8, ironBlockOhvMap),
            boreMm = 96.0f,
            strokeMm = 92.0f,
            compressionValue = 9.5f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1999–2007 (LM7 Iron) · 2007–2013 (LC9/LY5 AFM) · 2014+ (L83/L84)",
            factoryFitments = listOf(
                "1999–2007 Chevrolet Silverado 1500 LT / LS & GMC Sierra 1500 (LM7 5.3L)",
                "2000–2006 Chevrolet Tahoe / Suburban / Avalanche 1500 (5.3L Vortec)",
                "2007–2013 Chevrolet Silverado 1500 (5.3L LC9 / LY5 w/ AFM)",
                "2014–2024 Chevrolet Silverado 1500 (5.3L EcoTec3 L83 / L84)"
            ),
            howItsMade = "Part of GM's legendary Gen III/IV small-block LS architecture, built with a deep-skirt cast-iron block (LM7) or high-pressure die-cast aluminum block (L33/LC9), 6-bolt cross-bolted main caps for rock-solid crank support, lightweight aluminum cylinder heads, powdered-metal rods, and composite nylon intake manifold runners. Individual coil-near-plug ignition replaced the old distributor completely.",
            knownProblems = listOf(
                "AFM / DOD Lifter Collapse (2007+ Models): Active Fuel Management oil-activated lifters stick and wipe out camshaft lobes, causing loud ticking and misfires.",
                "Cracked Castech '706' Cylinder Heads (1999–2006): Specific early head castings develop hairline coolant cracks under rocker bolts, mixing coolant into oil.",
                "Rear Exhaust Manifold Bolts Snapping: Thermal expansion pops the rearmost bolts clean off inside aluminum heads, causing cold-start exhaust ticks.",
                "Knock Sensors Rusting Under Intake: Water collects in the valley wells beneath the composite intake manifold, corroding both knock sensors (P0327/P0332).",
                "Cold-Start Piston Slap & Pickup Tube O-Ring: Hardened oil pickup O-rings drop cold oil pressure and cause brief startup rattle.",
                "4L60E Transmission 3-4 Clutch Pack Failure: Weak factory sun shell and 3-4 clutches wear out under towing or larger tires."
            )
        ),
        EnginePlatform(
            id = "chevy_60_lq4",
            code = "Vortec 6.0",
            name = "6.0L LQ4 / LQ9 Heavy-Duty V8",
            vehicleFitment = "Chevy Silverado 2500HD · 3500HD",
            layout = EngineLayout.V8,
            displacementLiters = 6.0f,
            compressionRatio = "9.4:1",
            horsepower = 300,
            redlineRpm = 6000,
            firingOrder = "1-8-7-2-6-5-4-3",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("lq4", 8, ironBlockOhvMap),
            boreMm = 101.6f,
            strokeMm = 92.0f,
            compressionValue = 9.4f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1999–2007 (LQ4/LQ9) · 2007–2019 (LY6/L96 HD)",
            factoryFitments = listOf(
                "1999–2007 Chevrolet Silverado 2500HD / 3500HD & GMC Sierra HD (LQ4 6.0L)",
                "2002–2007 Silverado SS & Cadillac Escalade (High-Output LQ9 6.0L)",
                "2007–2019 Chevrolet Silverado 2500HD / 3500HD & Express 3500 (LY6 / L96)"
            ),
            howItsMade = "Stroked/bored evolution of GM's Gen III/IV cast-iron block featuring massive 4.000-inch cylinder bores, thick iron walls built for non-stop fleet towing, aluminum 317/823 cathedral- or rectangle-port cylinder heads, cross-bolted 6-bolt main caps, and heavy-duty nodular-iron crankshaft paired with the stout 4L80E or 6L90E gearbox.",
            knownProblems = listOf(
                "Broken Exhaust Manifold Studs: Nearly every high-mileage 6.0L HD snaps front or rear exhaust bolts into the aluminum heads.",
                "Oil Pump Pickup O-Ring & Oil Pan Gasket Seep: Aging seals reduce idle oil pressure and weep along the aluminum oil pan rail.",
                "Intake Manifold Gasket Vacuum Leaks: Cold-weather lean codes (P0171/P0174) from flattened orange OEM intake runner seals.",
                "Water Pump Weep Hole & Heater Hose Tees: Plastic coolant T-fittings at the firewall turn brittle and crack unexpectedly.",
                "Heavy Fuel Consumption: Built for durability and towing rather than MPG (typically 10–13 mpg loaded)."
            )
        ),
        EnginePlatform(
            id = "chevy_57_350",
            code = "SBC 350",
            name = "5.7L Small-Block 350 Vortec V8",
            vehicleFitment = "Chevy C/K 1500 · Tahoe · Suburban",
            layout = EngineLayout.V8,
            displacementLiters = 5.7f,
            compressionRatio = "9.4:1",
            horsepower = 255,
            redlineRpm = 5400,
            firingOrder = "1-8-4-3-6-5-7-2",
            storageTier = StorageTier.LITE,
            parts = baseParts("s350", 8, ironBlockOhvMap),
            boreMm = 101.6f,
            strokeMm = 88.4f,
            compressionValue = 9.4f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1987–1995 (TBI L05) · 1996–2000 (Vortec L31)",
            factoryFitments = listOf(
                "1988–1995 Chevrolet C1500 / K1500 / C2500 Silverado (5.7L TBI 350)",
                "1996–2000 Chevrolet C1500 / K1500 / K2500 & Tahoe (5.7L Vortec L31)",
                "1996–2002 Chevrolet Express 2500 / 3500 Cargo Van (5.7L Vortec)"
            ),
            howItsMade = "Classic Chevrolet sand-cast grey iron small-block refined with a hydraulic roller camshaft (Vortec L31), fast-burn cast-iron Vortec heads (062/906) modeled after LT1 airflow geometry, and a central multi-port 'spider' fuel injection manifold under a composite upper plenum.",
            knownProblems = listOf(
                "Intake Manifold Gasket Coolant Leaks (L31): Plastic-framed lower intake gaskets deteriorate from Dex-Cool sludge, leaking coolant into oil.",
                "CSFI 'Spider' Injector Poppet Sticking: Brittle poppet nozzles clog or stick open, triggering misfires and rich fuel washdown.",
                "Plastic Distributor Housing & Gear Wear: Distributor drive gear teeth chew down over high mileage causing P1345 cam/crank sync faults.",
                "In-Tank Fuel Pump Module Failure: Classic OBS trucks burn through electric fuel pumps quickly when run below 1/4 tank."
            )
        ),
        EnginePlatform(
            id = "ford_ranger_40",
            code = "Ranger 4.0",
            name = "4.0L Cologne SOHC V6",
            vehicleFitment = "Ford Ranger FX4 · XLT · Explorer",
            layout = EngineLayout.V6,
            displacementLiters = 4.0f,
            compressionRatio = "9.7:1",
            horsepower = 207,
            redlineRpm = 5600,
            firingOrder = "1-4-2-5-3-6",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("rng4", 6, ironBlockOhvMap),
            boreMm = 100.4f,
            strokeMm = 84.4f,
            compressionValue = 9.7f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = ironBlockOhvMap,
            factoryYears = "1990–2000 (4.0L OHV) · 2001–2011 (4.0L SOHC Ranger)",
            factoryFitments = listOf(
                "2001–2011 Ford Ranger XLT / Edge / FX4 Off-Road (4.0L SOHC V6)",
                "1990–2000 Ford Ranger STX / XLT (4.0L Pushrod OHV V6)",
                "1997–2010 Ford Explorer & 2001–2005 Sport Trac (4.0L SOHC V6)",
                "2005–2010 Ford Mustang V6 (4.0L SOHC)"
            ),
            howItsMade = "Built at Ford's Cologne, Germany plant around a sturdy sand-cast iron 60° V6 block topped with aluminum cylinder heads. The SOHC redesign uses a central jackshaft driving TWO overhead chains — one at the front of the block for the driver head, and a second chain placed at the REAR firewall side for the passenger head.",
            knownProblems = listOf(
                "Timing Chain Plastic Guide Failure (SOHC 2001–2004): Brittle plastic cassettes shatter causing loud startup rattle — rear chain requires pulling the entire engine out!",
                "Cracking Plastic Thermostat Housing: The two-piece OEM composite housing splits cleanly along the seam and dumps coolant suddenly.",
                "5R55E Automatic Valve Body Leaks: Blown valve-body gaskets cause harsh 2–3 shift flares and reverse engagement delay.",
                "Early OHV Cracked Heads & Lower Intake Gaskets: 1990–2000 pushrod 4.0L engines crack heads when overheated.",
                "Exhaust Manifold & EGR Tube Rust: Northern-climate Rangers rust out manifolds and rear frame shackles quickly."
            )
        ),
        EnginePlatform(
            id = "ford_ranger_23",
            code = "Ranger 2.3",
            name = "2.3L Duratec / EcoBoost I4",
            vehicleFitment = "Ford Ranger XL · XLT · Lariat",
            layout = EngineLayout.INLINE_4,
            displacementLiters = 2.3f,
            compressionRatio = "10.0:1",
            horsepower = 270,
            redlineRpm = 6200,
            firingOrder = "1-3-4-2",
            storageTier = StorageTier.LITE,
            parts = baseParts("rng23", 4, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 87.5f,
            strokeMm = 94.0f,
            compressionValue = 10.0f,
            inductionType = InductionType.TURBO,
            boostPsi = 18.0f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap,
            factoryYears = "2001–2011 (2.3L Duratec NA) · 2019–2025 (2.3L EcoBoost Turbo)",
            factoryFitments = listOf(
                "2019–2025 Ford Ranger XL / XLT / Lariat (2.3L EcoBoost Turbo I4 · 270 hp)",
                "2001–2011 Ford Ranger XL / XLT (2.3L Duratec DOHC NA I4 · 143 hp)",
                "1983–1997 Ford Ranger (2.3L Lima SOHC Iron I4)"
            ),
            howItsMade = "Modern Ranger 2.3L EcoBoost engines pair a die-cast open-deck aluminum cylinder block with a forged-steel crankshaft, twin-scroll turbocharger, and high-pressure direct fuel injection for big low-RPM pulling torque from a compact 4-cylinder package. Earlier Duratec 2.3Ls share Mazda's ultra-reliable chain-driven aluminum DOHC architecture.",
            knownProblems = listOf(
                "Intake Valve Carbon Buildup (EcoBoost DI): Direct-only injection skips washing intake valves with fuel, gradually causing rough idle over 75k+ miles.",
                "EVAP Purge Valve & Coolant Sensor Faults: Stuck-open purge solenoids stall the engine right after filling up the gas tank.",
                "10R80 10-Speed Transmission CDF Drum Shift Flare: Harsh cold-morning 3–4 or 1–3 bangs on early 2019–2022 EcoBoost Rangers.",
                "Duratec 2.3L Plastic Intake Flaps & IMRC: Swirl-flap bushings rattle loudly and rear thermostat housings weep coolant."
            )
        ),
        EnginePlatform(
            id = "jeep_pentastar",
            code = "Pentastar 3.6",
            name = "3.6L DOHC VVT V6",
            vehicleFitment = "Jeep Wrangler JL",
            layout = EngineLayout.V6,
            displacementLiters = 3.6f,
            compressionRatio = "11.3:1",
            horsepower = 285,
            redlineRpm = 6400,
            firingOrder = "1-2-3-4-5-6",
            storageTier = StorageTier.LITE,
            parts = baseParts("pent", 6, MaterialsCatalog.defaultStreetMap),
            boreMm = 96.0f,
            strokeMm = 83.0f,
            compressionValue = 11.3f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_87,
            materialIds = MaterialsCatalog.defaultStreetMap
        ),

        // GERMAN / EUROPEAN — BMW, Audi, Volkswagen, Porsche
        EnginePlatform(
            id = "bmw_b58",
            code = "B58B30",
            name = "3.0L TwinPower Turbo I6",
            vehicleFitment = "BMW M340i / Supra",
            layout = EngineLayout.INLINE_6,
            displacementLiters = 3.0f,
            compressionRatio = "11.0:1",
            horsepower = 382,
            redlineRpm = 7000,
            firingOrder = "1-5-3-6-2-4",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("b58", 6, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 82.0f,
            strokeMm = 94.6f,
            compressionValue = 11.0f,
            inductionType = InductionType.TURBO,
            boostPsi = 16.0f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "audi_daza",
            code = "DAZA 2.5T",
            name = "2.5L TFSI Turbo Inline-5",
            vehicleFitment = "Audi RS3 / TT RS",
            layout = EngineLayout.INLINE_5,
            displacementLiters = 2.5f,
            compressionRatio = "10.0:1",
            horsepower = 394,
            redlineRpm = 7000,
            firingOrder = "1-2-4-5-3",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("daza", 5, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 82.5f,
            strokeMm = 92.8f,
            compressionValue = 10.0f,
            inductionType = InductionType.TURBO,
            boostPsi = 18.5f,
            fuelType = FuelType.OCT_93,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "vw_ea888",
            code = "EA888 Gen3",
            name = "2.0L TSI Turbo Inline-4",
            vehicleFitment = "Volkswagen Golf GTI",
            layout = EngineLayout.INLINE_4,
            displacementLiters = 2.0f,
            compressionRatio = "9.6:1",
            horsepower = 241,
            redlineRpm = 6500,
            firingOrder = "1-3-4-2",
            storageTier = StorageTier.LITE,
            parts = baseParts("ea88", 4, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 82.5f,
            strokeMm = 92.8f,
            compressionValue = 9.6f,
            inductionType = InductionType.TURBO,
            boostPsi = 15.0f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        ),
        EnginePlatform(
            id = "porsche_flat6",
            code = "MA1.75",
            name = "3.8L High-Rev Flat-6",
            vehicleFitment = "Porsche 911 GT3 / S",
            layout = EngineLayout.BOXER_6,
            displacementLiters = 3.8f,
            compressionRatio = "12.5:1",
            horsepower = 475,
            redlineRpm = 9000,
            firingOrder = "1-6-2-4-3-5",
            storageTier = StorageTier.CLOUD_CAD,
            parts = baseParts("ma1", 6, raceFlat6Map),
            boreMm = 102.0f,
            strokeMm = 77.5f,
            compressionValue = 12.5f,
            inductionType = InductionType.NA,
            boostPsi = 0f,
            fuelType = FuelType.OCT_93,
            materialIds = raceFlat6Map
        ),

        // KOREAN — Hyundai
        EnginePlatform(
            id = "hyundai_theta2",
            code = "G4KH 2.0T",
            name = "2.0L Theta II Turbo I4",
            vehicleFitment = "Hyundai Elantra N",
            layout = EngineLayout.INLINE_4,
            displacementLiters = 2.0f,
            compressionRatio = "9.5:1",
            horsepower = 276,
            redlineRpm = 6700,
            firingOrder = "1-3-4-2",
            storageTier = StorageTier.STANDARD,
            parts = baseParts("th2", 4, MaterialsCatalog.defaultPerformanceMap),
            boreMm = 86.0f,
            strokeMm = 86.0f,
            compressionValue = 9.5f,
            inductionType = InductionType.TURBO,
            boostPsi = 15.5f,
            fuelType = FuelType.OCT_91,
            materialIds = MaterialsCatalog.defaultPerformanceMap
        )
    )

    val tutorials: List<VehicleRepairTutorial> = listOf(
        VehicleRepairTutorial(
            id = "civic_spark_plugs",
            make = "Honda",
            model = "Civic",
            years = "2018–2024",
            engineCode = "K20C2",
            title = "Spark Plug & Ignition Coil Service",
            subsystem = Subsystem.IGNITION,
            difficulty = SkillLevel.BEGINNER,
            estimatedMinutes = 25,
            tools = listOf("10mm Socket", "5/8\" Magnetic Spark Socket", "Torque Wrench", "Feeler Gauge"),
            overview = "Eliminate misfires and restore crisp throttle response by inspecting coils and torquing iridium plugs properly on a cold aluminum head.",
            steps = listOf(
                RepairStep(1, "Cool Engine & Disconnect Battery", "Wait until engine block is cold to the touch, then isolate the negative 12V terminal.", null, "Never remove spark plugs from a hot aluminum cylinder head — threads can strip."),
                RepairStep(2, "Remove Coil Pack Harness", "Press each locking tab gently and lift the 4 coil connectors straight upward.", null),
                RepairStep(3, "Unbolt & Inspect Ignition Coils", "Remove the four 10mm bolts and check rubber boots for carbon tracking or oil residue.", "9.8 Nm"),
                RepairStep(4, "Swap & Torque Iridium Plugs", "Lower new plugs gently into each well with a magnetic socket — never drop them.", "18 Nm (13 lb-ft)"),
                RepairStep(5, "Reinstall Coils & Clear Codes", "Seat each coil firmly, hand-start 10mm bolts, reconnect battery, and verify smooth idle.", "9.8 Nm")
            )
        ),
        VehicleRepairTutorial(
            id = "camry_oil_coolant",
            make = "Toyota",
            model = "Camry",
            years = "2018–2025",
            engineCode = "2GR-FE",
            title = "Oil Filter Housing & Cooling Check",
            subsystem = Subsystem.COOLING,
            difficulty = SkillLevel.BEGINNER,
            estimatedMinutes = 20,
            tools = listOf("14mm Wrench", "Toyota Cup Wrench", "Drain Pan", "Funnel", "Nitrile Gloves"),
            overview = "Protect the 2GR-FE V6 timing chain tensioners and VVT-i gears with a clean 0W-16 synthetic oil service and coolant level inspection.",
            steps = listOf(
                RepairStep(1, "Warm Engine 3 Minutes & Lift Safely", "Warm oil flows faster; always engage rated jack stands before working underneath.", null, "Never rely solely on a hydraulic floor jack."),
                RepairStep(2, "Drain Old Oil & Swap Crush Washer", "Remove the 14mm sump plug, drain completely, and install a fresh aluminum washer.", "40 Nm (30 lb-ft)"),
                RepairStep(3, "Replace Cartridge Filter Element", "Unscrew the filter housing, install new O-rings coated with fresh oil, and torque evenly.", "25 Nm (18 lb-ft)"),
                RepairStep(4, "Refill 0W-16 & Bleed Visual Check", "Add spec oil, wait 60 seconds, read dipstick, and inspect pink SLLC coolant reservoir.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "mustang_intake_tb",
            make = "Ford",
            model = "Mustang GT",
            years = "2018–2024",
            engineCode = "Coyote 5.0",
            title = "Throttle Body & MAF Sensor Cleaning",
            subsystem = Subsystem.FUEL_AIR,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 30,
            tools = listOf("8mm Nut Driver", "Throttle Body Cleaner", "MAF-Safe Spray", "Microfiber Towels"),
            overview = "Smooth out low-RPM hunting and restore crisp rev-matching on the 5.0L Coyote V8 by cleaning carbon buildup around the butterfly plate.",
            steps = listOf(
                RepairStep(1, "Disconnect Intake Ducting", "Unclip the airbox lid, loosen the 8mm worm clamps, and pull the sound tube off gently.", null),
                RepairStep(2, "Spray MAF Sensor Only With MAF Cleaner", "Remove the two Torx screws and mist the sensing wire — never touch it physically.", null, "Brake cleaner will permanently destroy the hot-film MAF element."),
                RepairStep(3, "Clean Throttle Bore & Plate", "Unbolt the 4 throttle body bolts, wipe away dark carbon ring gently, and inspect O-ring.", "10 Nm (89 lb-in)"),
                RepairStep(4, "Reassemble & Perform Idle Relearn", "Torque housing evenly, reconnect battery, and idle 5 minutes with A/C off for PCM calibration.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "wrx_valve_cover",
            make = "Subaru",
            model = "WRX",
            years = "2015–2022",
            engineCode = "FA20F",
            title = "Boxer Valve Cover & Spark Tube Seal",
            subsystem = Subsystem.VALVETRAIN,
            difficulty = SkillLevel.ADVANCED,
            estimatedMinutes = 65,
            tools = listOf("10mm Ratchet & Swivel", "RTV Silicone", "Inch-Pound Torque Wrench", "Brake Cleaner"),
            overview = "Stop weeping oil onto the exhaust manifold on horizontally opposed Boxer engines by replacing both perimeter gaskets and spark well seals.",
            steps = listOf(
                RepairStep(1, "Clear Battery & Intake Clearance", "Remove battery tray and turbo inlet elbow to expose the flat-4 outer valve covers.", null),
                RepairStep(2, "Unbolt Cover in Cross Pattern", "Loosen perimeter 10mm bolts evenly in two passes to prevent warping the aluminum cover.", null),
                RepairStep(3, "Prep Mating Surface & Corner RTV", "Degrease aluminum cam housing thoroughly and apply tiny 3mm RTV dabs at half-moon seams.", null),
                RepairStep(4, "Seat New Seals & Torque Sequence", "Work from center outward in two stages so rubber gasket compression stays uniform.", "6.4 Nm (57 lb-in)")
            )
        ),
        VehicleRepairTutorial(
            id = "wrangler_belt_tension",
            make = "Jeep",
            model = "Wrangler",
            years = "2018–2024",
            engineCode = "Pentastar 3.6",
            title = "Serpentine Belt & Pulley Diagnostics",
            subsystem = Subsystem.BOTTOM_END,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 25,
            tools = listOf("3/8\" Breaker Bar", "15mm Socket", "Belt Routing Diagram", "Flashlight"),
            overview = "Diagnose squealing accessory drives and prevent roadside alternator or water pump loss on trail rigs.",
            steps = listOf(
                RepairStep(1, "Photograph Existing Belt Routing", "Snap a quick reference photo of how ribs wrap around crank, alternator, and idler pulleys.", null),
                RepairStep(2, "Relieve Spring Tensioner", "Insert 3/8\" breaker bar square drive, rotate smoothly clockwise, and slip belt off alternator.", null, "Keep fingers clear of the pulley pinch zone while holding spring tension."),
                RepairStep(3, "Spin Idler & Alternator Bearings", "Check every pulley by hand for wobble, grit, or harsh metallic bearing rumble.", null),
                RepairStep(4, "Route New Belt & Confirm Rib Seating", "Verify every single rib rests cleanly inside pulley grooves before cold-starting.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "bmw_b58_coolant",
            make = "BMW",
            model = "M340i",
            years = "2020–2025",
            engineCode = "B58B30",
            title = "B58 Coolant Bleed & Housing Check",
            subsystem = Subsystem.COOLING,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 35,
            tools = listOf("E10 Torx Socket", "OBD2 Scanner", "BMW HT-12 Coolant", "Flashlight"),
            overview = "Inspect the dual-loop cooling system on the B58 inline-6 and run the electronic water pump air-bleed cycle properly.",
            steps = listOf(
                RepairStep(1, "Inspect Expansion Tank & Cap", "Verify engine is cold before removing the pressure cap; look for dried green crust at hoses.", null, "Opening a pressurized hot coolant cap causes severe steam burns."),
                RepairStep(2, "Check Oil Filter Housing Seam", "Shine a light below the intake manifold for coolant weeping along the plastic housing gasket.", null),
                RepairStep(3, "Run Electronic Bleed Procedure", "Ignition ON (engine off), heater to MAX, fan low, hold accelerator pedal 10 seconds to trigger pump.", null),
                RepairStep(4, "Top Off & Verify No Fault Codes", "Wait 12 minutes for pump cycle to complete, confirm tank sits at MAX mark, and recheck seams.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "camaro_ls3_rocker",
            make = "Chevrolet",
            model = "Camaro SS",
            years = "2010–2015",
            engineCode = "LS3 6.2",
            title = "OHV Rocker Arm & Trunnion Inspection",
            subsystem = Subsystem.VALVETRAIN,
            difficulty = SkillLevel.ADVANCED,
            estimatedMinutes = 55,
            tools = listOf("10mm Socket", "8mm Socket", "Inch-Pound Torque Wrench", "Feeler Gauge"),
            overview = "Check pushrod seating and needle-bearing trunnions on Chevy's iconic LS3 small-block V8 to prevent top-end ticking.",
            steps = listOf(
                RepairStep(1, "Remove Coil Brackets & Valve Covers", "Unplug the coil sub-harness and lift covers carefully to preserve reusable rubber gaskets.", null),
                RepairStep(2, "Inspect Rocker Tips & Bearings", "Rotate each rocker by hand feeling for gritty spots or side-play in factory trunnions.", null),
                RepairStep(3, "Roll Pushrods on Flat Glass", "Pull suspect pushrods and roll across a flat surface to spot any bend before reassembly.", null),
                RepairStep(4, "Torque Rocker Bolts on Base Circle", "Bring cylinder to TDC compression and torque rocker pedestal bolts evenly.", "30 Nm (22 lb-ft)")
            )
        ),
        VehicleRepairTutorial(
            id = "gti_ea888_coils",
            make = "Volkswagen",
            model = "Golf GTI",
            years = "2015–2023",
            engineCode = "EA888 Gen3",
            title = "Coil Pack & Direct-Injection Spark Check",
            subsystem = Subsystem.IGNITION,
            difficulty = SkillLevel.BEGINNER,
            estimatedMinutes = 25,
            tools = listOf("10mm Socket", "5/8\" Deep Magnetic Socket", "Dielectric Grease", "Torque Wrench"),
            overview = "Cure turbo load misfires on VW/Audi EA888 engines by replacing worn coils and properly gapping colder plugs.",
            steps = listOf(
                RepairStep(1, "Release Coil Ground Bolts Carefully", "Hold the threaded stud from spinning with a thin wrench while backing off the 10mm nut.", null),
                RepairStep(2, "Extract Direct-Fit Coils Straight Up", "Pull slowly after warming slightly so rubber boots do not tear inside spark wells.", null),
                RepairStep(3, "Torque New Spark Plugs Dry", "Confirm gap matches turbo spec (0.024–0.028 in for tuned engines) and torque squarely.", "30 Nm (22 lb-ft)"),
                RepairStep(4, "Re-Seat Ground Straps & Test Boost", "Clean ring terminals before tightening so ignition coils have strong electrical ground.", "9 Nm")
            )
        ),
        VehicleRepairTutorial(
            id = "elantra_n_boost_leak",
            make = "Hyundai",
            model = "Elantra N",
            years = "2022–2025",
            engineCode = "G4KH 2.0T",
            title = "Charge Pipe & Boost Leak Pressure Test",
            subsystem = Subsystem.FUEL_AIR,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 30,
            tools = listOf("7mm Deep Socket", "Silicone Tester Cap", "Soapy Water Spray", "Compressor"),
            overview = "Track down lost boost PSI and whistle noises across intercooler couplers and diverter valves on Hyundai's 2.0T.",
            steps = listOf(
                RepairStep(1, "Detach Turbo Inlet Intake Pipe", "Clamp your pressure tester cap squarely onto the compressor inlet mouth.", null),
                RepairStep(2, "Pressurize Gently to 15 PSI Max", "Slowly dial air regulator up — never shock hoses above operating boost pressure.", null, "Excess air pressure can rupture intake gaskets or valve cover seals."),
                RepairStep(3, "Mist Couplers With Soapy Water", "Watch for rising bubbles around T-bolt clamps, intercooler end-tanks, and throttle body O-ring.", null),
                RepairStep(4, "Re-Clamp & Torque Charge Pipes", "Clean oil film off silicone inside before sliding onto beaded aluminum pipes.", "5.5 Nm")
            )
        ),
        VehicleRepairTutorial(
            id = "mazda3_intake_turbo",
            make = "Mazda",
            model = "Mazda3 Turbo",
            years = "2021–2025",
            engineCode = "PY-VPTS",
            title = "Airbox & Turbo Inlet Inspection",
            subsystem = Subsystem.FUEL_AIR,
            difficulty = SkillLevel.BEGINNER,
            estimatedMinutes = 15,
            tools = listOf("10mm Socket", "Phillips Driver", "Inspection Mirror", "Clean Cloth"),
            overview = "Maintain crisp spool and clean airflow on the torque-rich 2.5L Skyactiv-G Turbo by inspecting intake seals and PCV lines.",
            steps = listOf(
                RepairStep(1, "Unlatch Airbox Clips & Swap Filter", "Seat the pleated panel filter flush inside the perimeter gasket channel.", null),
                RepairStep(2, "Inspect PCV Breather Hose", "Look for oily dust residue around the turbo inlet coupling indicating a loose O-ring.", null),
                RepairStep(3, "Check Compressor Blade Play Safely", "Only with engine completely OFF and cold, confirm zero radial scraping inside housing.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "gtr_vr38_intake",
            make = "Nissan",
            model = "GT-R R35",
            years = "2009–2024",
            engineCode = "VR38DETT",
            title = "Dual Intake & MAF Balance Check",
            subsystem = Subsystem.FUEL_AIR,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 35,
            tools = listOf("10mm Socket", "T20 Torx Bit", "MAF-Safe Cleaner", "Torque Wrench"),
            overview = "Keep both turbocharger banks breathing equally on the twin-turbo VR38DETT V6 by servicing twin filters and dual MAF sensors together.",
            steps = listOf(
                RepairStep(1, "Remove Upper Front Trim Clips", "Release plastic fasteners gently to uncover both front-mounted intake ducts.", null),
                RepairStep(2, "Swap Left & Right Air Elements", "Always replace both sides together so fuel trims stay balanced across Banks 1 and 2.", null),
                RepairStep(3, "Clean Both MAF Sensors Lightly", "Mist elements cleanly and let air-dry 10 minutes before reinstalling.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "porsche_911_belt",
            make = "Porsche",
            model = "911 Carrera / S",
            years = "2012–2019",
            engineCode = "MA1.75",
            title = "Flat-6 Rear Access Belt & Plug Prep",
            subsystem = Subsystem.BOTTOM_END,
            difficulty = SkillLevel.ADVANCED,
            estimatedMinutes = 45,
            tools = listOf("24mm Wrench", "10mm Socket", "Trim Tool", "Belt Diagram"),
            overview = "Navigate tight rear-engine Porsche packaging to inspect the serpentine belt and rear-access cooling fans.",
            steps = listOf(
                RepairStep(1, "Remove Cooling Fan Decklid Assembly", "Disconnect twin decklid fan harnesses and lift the upper plastic shroud clear.", null),
                RepairStep(2, "Release Tensioner With 24mm Box Wrench", "Rotate smoothly to slacken belt ribs without kinking the backing cord.", null, "Always block wheels firmly before working inside the rear engine bay."),
                RepairStep(3, "Inspect Idler Pulleys & Water Pump", "Check for coolant crust under the pulley hub and verify crisp bearing spin.", null),
                RepairStep(4, "Re-Route Belt & Verify Fan Connectors", "Double-check belt ribs sit centered in every groove before closing decklid.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "dodge_hellcat_sc_belt",
            make = "Dodge",
            model = "Challenger Hellcat",
            years = "2015–2023",
            engineCode = "HEMI 6.2 SC",
            title = "Supercharger Belt & Intercooler Pump Check",
            subsystem = Subsystem.COOLING,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 35,
            tools = listOf("1/2\" Breaker Bar", "10mm Socket", "Belt Routing Diagram", "Flashlight"),
            overview = "Prevent boost slip and heat-soak on the supercharged 6.2L HEMI by inspecting the 8-rib blower belt and verifying intercooler coolant flow.",
            steps = listOf(
                RepairStep(1, "Inspect 8-Rib Blower Belt Ribs", "Look across the supercharger pulley edge for glazing, rubber dust, or hairline cracking.", null),
                RepairStep(2, "Relieve Dedicated SC Tensioner", "Use a 1/2\" breaker bar on the supercharger tensioner arm to unload belt pressure smoothly.", null, "Keep hands clear of the spring-loaded arm and ribbed pulley edges."),
                RepairStep(3, "Check Intercooler Reservoir Level", "With engine cool, verify orange OAT coolant sits at the full line with zero air pockets.", null),
                RepairStep(4, "Verify Electric Pump Flow", "Cycle ignition ON and confirm coolant circulation inside the low-temp tank to prevent power pull.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "dodge_392_16plug",
            make = "Dodge",
            model = "Charger Scat Pack",
            years = "2015–2023",
            engineCode = "HEMI 392",
            title = "Dual-Plug (16-Spark) HEMI Service",
            subsystem = Subsystem.IGNITION,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 50,
            tools = listOf("10mm Socket", "5/8\" Swivel Spark Socket", "6\" Extension", "Torque Wrench"),
            overview = "The 6.4L 392 HEMI fires TWO spark plugs per cylinder for clean flame travel—service all 16 properly while protecting rear aluminum head threads.",
            steps = listOf(
                RepairStep(1, "Cool Engine & Remove Coil Packs", "Unbolt the eight 10mm coil retainers (each coil drives a pair of plugs) and label wires clearly.", null),
                RepairStep(2, "Use Swivel Socket for Rear Plugs", "Cylinders 7 and 8 near the firewall benefit from a short swivel extension to avoid side-loading.", null, "Never force a dry plug sideways into cold aluminum cylinder head threads."),
                RepairStep(3, "Gap & Torque All 16 Plugs", "Check 0.044 in gap carefully before lowering each plug gently into its well.", "18 Nm (13 lb-ft)"),
                RepairStep(4, "Seat Dual Coils & Verify Idle", "Confirm coil boots snap flush on every ceramic insulator and bolt down evenly.", "9 Nm")
            )
        ),
        VehicleRepairTutorial(
            id = "chrysler_magnum_plenum",
            make = "Dodge",
            model = "Ram 1500 / Durango",
            years = "1992–2003",
            engineCode = "5.2L / 5.9L Magnum",
            title = "Intake Plenum Belly-Pan Gasket Repair",
            subsystem = Subsystem.FUEL_AIR,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 95,
            tools = listOf("1/2\" Socket", "1/4\" Torque Wrench", "Gasket Scraper", "Brake Cleaner", "RTV Silicone"),
            overview = "The #1 known weakness on Chrysler's two-piece aluminum 'kegger' manifold is the thin steel belly-pan gasket blowing out into the lifter valley—causing oil burning, pinging, and clogged catalytic converters.",
            steps = listOf(
                RepairStep(1, "Relieve Fuel Pressure & Drain Coolant", "Disconnect negative battery cable, pull fuel pump relay, and drain radiator below intake head level.", null, "Catch coolant safely in a sealed pan and protect against open flame near fuel rails."),
                RepairStep(2, "Remove Throttle Body, Rail & Kegger Manifold", "Label every vacuum line and injector plug, then unbolt the twelve 1/2\" manifold bolts in reverse cross-pattern.", null),
                RepairStep(3, "Flip Manifold & Upgrade Belly Pan Plate", "Inspect for pooled oil inside the plenum floor, remove the 15 perimeter bolts, and install a thicker aluminum plate + fresh gasket.", "9.5 Nm (84 lb-in)"),
                RepairStep(4, "Reinstall Intake With End Seals & Torque", "Apply small RTV dabs at all 4 block corners and tighten intake bolts in two progressive stages from center out.", "16 Nm (12 lb-ft)")
            )
        ),
        VehicleRepairTutorial(
            id = "chrysler_360_distributor",
            make = "Chrysler",
            model = "LA / Magnum 318 & 360",
            years = "1967–2003",
            engineCode = "5.9L Magnum",
            title = "Distributor Cap, Rotor & Fuel Sync Check",
            subsystem = Subsystem.IGNITION,
            difficulty = SkillLevel.BEGINNER,
            estimatedMinutes = 30,
            tools = listOf("Phillips Screwdriver", "1/2\" Hold-Down Wrench", "Feeler Gauge", "Dielectric Grease"),
            overview = "Keep Chrysler's rear-mounted small-block distributor sparking cleanly across all 8 brass terminals (firing order 1-8-4-3-6-5-7-2).",
            steps = listOf(
                RepairStep(1, "Label All 8 Spark Plug Wires", "Mark each boot 1 through 8 (driver side odd: 1-3-5-7, passenger even: 2-4-6-8) before pulling any wire.", null),
                RepairStep(2, "Remove Cap & Inspect Brass Contacts", "Check inside the cap for green oxidation, carbon tracks, or a worn spring-loaded center button.", null),
                RepairStep(3, "Swap Rotor & Confirm Shaft Play", "Pull the rotor straight off and verify minimal side-to-side distributor bushing wobble.", null),
                RepairStep(4, "Re-Seat Cap & Verify Wire Separation", "Route cylinder 5 and 7 wires apart cleanly to prevent inductive crossfire knock.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "ram_59_head_check",
            make = "Dodge",
            model = "Ram 1500 / 2500 / 3500 SLT",
            years = "1994–2003",
            engineCode = "5.9L SLT V8",
            title = "Head Crack Inspection & Plenum Check",
            subsystem = Subsystem.COOLING,
            difficulty = SkillLevel.ADVANCED,
            estimatedMinutes = 60,
            tools = listOf("Block Tester Kit", "Compression Gauge", "Flashlight", "Inspection Mirror"),
            overview = "Diagnose the two deadliest 5.9L Magnum SLT failures—blown belly-pan oil burning and cracked cylinder heads between valve seats—before investing in parts.",
            steps = listOf(
                RepairStep(1, "Shine Light Through Throttle Body", "Hold throttle blade wide open and inspect floor of aluminum kegger plenum for wet pooled engine oil.", null),
                RepairStep(2, "Check Combustion Gas in Radiator", "Run a block-tester fluid syringe over the cold radiator neck as engine warms up; yellow fluid means head/gasket breach.", null, "Never remove a pressurized radiator cap while the cooling system is hot."),
                RepairStep(3, "Inspect Spark Plug Tips #7 & #8", "Rear cylinders run hottest and show oily ash from plenum failure or steam-cleaned porcelain from coolant leaks.", null),
                RepairStep(4, "Inspect Freeze Plugs & Heater Core", "Check beneath motor mounts for rusty orange streaks and passenger carpet for damp sweet-smelling coolant.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "ram_cummins_kdp",
            make = "Dodge",
            model = "Ram 2500 / 3500 SLT",
            years = "1994–2002",
            engineCode = "5.9L Cummins",
            title = "Killer Dowel Pin & Lift Pump Check",
            subsystem = Subsystem.BOTTOM_END,
            difficulty = SkillLevel.ADVANCED,
            estimatedMinutes = 90,
            tools = listOf("10mm Socket", "Fuel Pressure Gauge", "KDP Tab Kit", "Torque Wrench", "RTV"),
            overview = "Protect your 5.9L Cummins block and VP44 pump by verifying the timing-case dowel pin is tabbed securely and confirming healthy lift-pump fuel pressure.",
            steps = listOf(
                RepairStep(1, "Check Lift Pump PSI (24V VP44)", "Connect a mechanical test gauge at the fuel filter housing — healthy pressure stays above 10–14 PSI at idle.", null, "Low lift-pump pressure rapidly destroys the VP44 injection pump."),
                RepairStep(2, "Verify Block Casting Number", "Look along the lower driver/passenger side oil pan rail for stamped '53' indicating early thin-jacket casting.", null),
                RepairStep(3, "Pull Timing Gear Cover & Check Pin", "Unbolt fan shroud and front cover to inspect the dowel pin hole located near the 10 o'clock cam gear position.", null),
                RepairStep(4, "Tap Pin Flush & Install Retainer Tab", "Secure the dowel pin with a bolted aluminum retainer tab using threadlocker so it can never drop into the gears.", "18 Nm")
            )
        ),
        VehicleRepairTutorial(
            id = "silverado_53_knock_sensors",
            make = "Chevrolet",
            model = "Silverado 1500 / 2500HD",
            years = "1999–2007",
            engineCode = "Vortec 5.3 / 6.0",
            title = "Knock Sensor Harness & Exhaust Stud Check",
            subsystem = Subsystem.IGNITION,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 55,
            tools = listOf("10mm Socket", "22mm Deep Socket", "RTV Silicone", "Torque Wrench"),
            overview = "Eliminate nagging P0327/P0332 knock sensor codes and cold-start exhaust ticks on GM LM7/LQ4 Vortec pickup V8s.",
            steps = listOf(
                RepairStep(1, "Inspect Rear Exhaust Manifold Bolts", "Look closely at the rearmost bolts on both aluminum heads — snapped heads cause rhythmic ticking until warm.", null),
                RepairStep(2, "Pull Composite Intake Manifold", "Disconnect fuel rail quick-connect, harness plugs, and ten 8mm intake bolts to lift the manifold straight up.", null),
                RepairStep(3, "Replace Both Sensors & Sub-Harness", "Remove corroded rubber boots inside valley wells, blow out dirt, and swap both sensors together.", "20 Nm (15 lb-ft)"),
                RepairStep(4, "Build Silicone Water-Dam Around Rear Boot", "Lay a neat U-shaped bead of RTV around the front/sides of the rear rubber boot leaving the rear open to drain.", null)
            )
        ),
        VehicleRepairTutorial(
            id = "ranger_40_timing_thermo",
            make = "Ford",
            model = "Ranger FX4 / XLT",
            years = "2001–2011",
            engineCode = "Ranger 4.0",
            title = "Thermostat Housing & Timing Tensioner Service",
            subsystem = Subsystem.COOLING,
            difficulty = SkillLevel.INTERMEDIATE,
            estimatedMinutes = 45,
            tools = listOf("8mm & 10mm Sockets", "27mm Deep Socket", "Coolant Drain Pan", "Torque Wrench"),
            overview = "Catch plastic coolant housing leaks and early timing chain cassette rattle on Ford's 4.0L Cologne SOHC V6 before the rear chain fails.",
            steps = listOf(
                RepairStep(1, "Listen on Cold Start for Chain Rattle", "A 2–5 second metallic buzz at cold startup warns of worn hydraulic tensioners or cracked plastic cassettes.", null),
                RepairStep(2, "Drain Coolant & Remove Air Intake", "Expose the composite thermostat housing directly above the front water pump valley.", null),
                RepairStep(3, "Upgrade to Aluminum Thermostat Housing", "Swap the split-prone OEM plastic housing for a cast aluminum unit with fresh Viton O-rings.", "10 Nm"),
                RepairStep(4, "Replace Both External Tensioners", "Always prime new spring-loaded hydraulic tensioners with clean oil before installing and torquing.", "45 Nm")
            )
        )
    )

    val quizQuestions: List<QuickQuizQuestion> = listOf(
        QuickQuizQuestion(
            id = "q_four_stroke",
            subsystem = Subsystem.BOTTOM_END,
            question = "In a 4-stroke gasoline engine, which stroke forces spent gases out of the cylinder?",
            options = listOf("Intake", "Compression", "Power", "Exhaust"),
            correctIndex = 3,
            explanation = "The piston rises during the Exhaust stroke while the exhaust valve is open to push burned gases out."
        ),
        QuickQuizQuestion(
            id = "q_timing_ratio",
            subsystem = Subsystem.VALVETRAIN,
            question = "How many times does the crankshaft spin for every ONE full rotation of the camshaft?",
            options = listOf("1 revolution", "2 revolutions", "3 revolutions", "4 revolutions"),
            correctIndex = 1,
            explanation = "Each valve opens once every 4 strokes (720° of crank rotation), so the cam spins at half crank speed (2:1)."
        ),
        QuickQuizQuestion(
            id = "q_ignition_timing",
            subsystem = Subsystem.IGNITION,
            question = "When does the spark plug normally fire under load in a running gas engine?",
            options = listOf("At bottom dead center", "Slightly before top dead center (BTDC)", "Halfway down the intake stroke", "After the exhaust valve opens"),
            correctIndex = 1,
            explanation = "Firing slightly BTDC gives combustion pressure time to peak right after TDC for maximum downward torque."
        ),
        QuickQuizQuestion(
            id = "q_maf_cleaning",
            subsystem = Subsystem.FUEL_AIR,
            question = "Which cleaner is safe for a hot-film Mass Airflow (MAF) sensor?",
            options = listOf("Carburetor solvent", "Brake parts cleaner", "Dedicated MAF sensor cleaner", "Pressurized WD-40"),
            correctIndex = 2,
            explanation = "Dedicated MAF cleaner evaporates residue-free without melting the fragile sensing element."
        ),
        QuickQuizQuestion(
            id = "q_oil_cool",
            subsystem = Subsystem.COOLING,
            question = "What critical sign points toward a blown head gasket?",
            options = listOf("Coolant mixed into milky oil", "Clean dry exhaust pipe", "New serpentine belt squeal", "High tire pressure"),
            correctIndex = 0,
            explanation = "When the head gasket fails between oil and coolant passages, oil turns frothy and milky."
        ),
        QuickQuizQuestion(
            id = "q_iron_vs_al",
            subsystem = Subsystem.BOTTOM_END,
            question = "Why are cast iron blocks like the Toyota 2JZ-GTE prized for high-boost builds?",
            options = listOf("They are lighter than aluminum", "They resist cylinder distortion under extreme boost", "They never need motor oil", "They lower octane requirements"),
            correctIndex = 1,
            explanation = "Cast iron is heavier and holds more heat, but its rigidity prevents bore flex under extreme combustion pressure."
        )
    )

    fun engineById(id: String): EnginePlatform = engines.firstOrNull { it.id == id } ?: engines.first()
    fun tutorialById(id: String): VehicleRepairTutorial = tutorials.firstOrNull { it.id == id } ?: tutorials.first()
}
