package com.example.data.catalog

import com.example.data.model.CompatibilityWarning
import com.example.data.model.ComponentGroup
import com.example.data.model.DynoPoint
import com.example.data.model.DynoReport
import com.example.data.model.EnginePlatform
import com.example.data.model.InductionType
import com.example.data.model.MaterialComparisonResult
import com.example.data.model.MaterialSpec
import com.example.data.model.WarningSeverity
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

object EnginePhysicsEvaluator {

    fun calculateDisplacementLiters(boreMm: Float, strokeMm: Float, cylinders: Int): Float {
        val radiusCm = (boreMm / 2f) / 10f
        val strokeCm = strokeMm / 10f
        val singleCylCc = PI.toFloat() * radiusCm * radiusCm * strokeCm
        return ((singleCylCc * cylinders) / 1000f).coerceIn(0.4f, 12.0f)
    }

    fun resolveMaterials(engine: EnginePlatform): Map<ComponentGroup, MaterialSpec> {
        return ComponentGroup.entries.associateWith { group ->
            MaterialsCatalog.byId(engine.materialIds[group], group)
        }
    }

    fun compareMaterials(
        group: ComponentGroup,
        current: MaterialSpec,
        candidate: MaterialSpec
    ): MaterialComparisonResult {
        val weightDelta = candidate.weightDeltaKg - current.weightDeltaKg
        val boostDelta = candidate.maxBoostPsi - current.maxBoostPsi
        val rpmDelta = candidate.maxSafeRpm - current.maxSafeRpm
        val tempDelta = candidate.maxTempC - current.maxTempC
        val torqueDelta = candidate.maxTorqueLbFt - current.maxTorqueLbFt
        val costDelta = candidate.costTier.level - current.costTier.level

        val bullets = buildList {
            if (weightDelta != 0f) {
                val sign = if (weightDelta > 0) "+" else ""
                val effect = if (weightDelta < 0) "lighter response & better balance" else "heavier front-end mass"
                add("Mass: ${sign}${String.format("%.1f", weightDelta)} kg ($effect)")
            } else {
                add("Mass: Same approximate component weight")
            }
            if (boostDelta != 0) {
                val sign = if (boostDelta > 0) "+" else ""
                add("Boost Ceiling: ${sign}$boostDelta PSI (${current.maxBoostPsi} → ${candidate.maxBoostPsi} PSI)")
            }
            if (rpmDelta != 0) {
                val sign = if (rpmDelta > 0) "+" else ""
                add("Safe Redline: ${sign}$rpmDelta RPM (${current.maxSafeRpm} → ${candidate.maxSafeRpm} RPM)")
            }
            if (tempDelta != 0) {
                val sign = if (tempDelta > 0) "+" else ""
                add("Heat Limit: ${sign}$tempDelta °C (${candidate.maxTempC} °C max)")
            }
            add("Expansion & Feel: ${candidate.thermalExpansionLabel} — ${candidate.dailyReliabilityNote}")
            if (costDelta > 0) {
                add("Cost Tier: Up from ${current.costTier.label} to ${candidate.costTier.label}")
            } else if (costDelta < 0) {
                add("Cost Tier: Drops from ${current.costTier.label} to ${candidate.costTier.label}")
            }
        }

        return MaterialComparisonResult(
            componentGroup = group,
            current = current,
            candidate = candidate,
            weightDeltaKg = weightDelta,
            boostDeltaPsi = boostDelta,
            rpmDelta = rpmDelta,
            tempDeltaC = tempDelta,
            torqueLimitDeltaLbFt = torqueDelta,
            costDeltaLevel = costDelta,
            impactBullets = bullets
        )
    }

    fun evaluate(engine: EnginePlatform): DynoReport {
        val materials = resolveMaterials(engine)
        val disp = calculateDisplacementLiters(engine.boreMm, engine.strokeMm, engine.layout.cylinders)
        val boost = if (engine.inductionType == InductionType.NA) 0f else engine.boostPsi.coerceAtLeast(0f)

        // Effective compression ratio climbs sharply with boost
        val effectiveCr = engine.compressionValue * (1f + boost / 14.7f * 0.52f)

        // Mean piston speed (m/s) = 2 * stroke(m) * RPM / 60
        val meanPistonSpeed = 2f * (engine.strokeMm / 1000f) * engine.redlineRpm / 60f

        // Material multipliers & base weight
        val matHpFactor = materials.values.fold(1.0f) { acc, m -> acc * m.hpBonusFactor }
        val baseWeight = when (engine.layout.cylinders) {
            10 -> 212f
            8 -> 178f
            6 -> 152f
            5 -> 138f
            else -> 124f
        }
        val estimatedWeight = (baseWeight + materials.values.sumOf { it.weightDeltaKg.toDouble() }.toFloat())
            .coerceAtLeast(85f)

        // Physics-inspired torque estimation (lb-ft)
        val crEfficiency = (0.82f + (engine.compressionValue - 8.5f).coerceAtLeast(0f) * 0.036f).coerceIn(0.80f, 1.15f)
        val boostMultiplier = when (engine.inductionType) {
            InductionType.NA -> 1.0f
            InductionType.TURBO -> 1.0f + (boost / 14.7f) * 0.88f
            InductionType.SUPERCHARGED -> 1.0f + (boost / 14.7f) * 0.78f
        }
        val naTorquePerLiter = 78f * crEfficiency * engine.fuelType.powerFactor * matHpFactor
        val theoreticalPeakTq = disp * naTorquePerLiter * boostMultiplier

        // Peak torque RPM depends on bore/stroke ratio & induction
        val oversquareRatio = (engine.boreMm / engine.strokeMm.coerceAtLeast(40f)).coerceIn(0.7f, 1.4f)
        val torquePeakRpm = (engine.redlineRpm * when (engine.inductionType) {
            InductionType.NA -> (0.58f + (oversquareRatio - 0.9f) * 0.16f)
            InductionType.TURBO -> 0.52f
            InductionType.SUPERCHARGED -> 0.48f
        }).roundToInt().coerceIn(2400, (engine.redlineRpm * 0.82f).roundToInt())

        val stepCount = 12
        val minRpm = 1000
        val maxRpm = engine.redlineRpm.coerceAtLeast(3500)
        val points = (0..stepCount).map { idx ->
            val rpm = minRpm + ((maxRpm - minRpm) * idx / stepCount)
            val norm = (rpm - torquePeakRpm).toFloat() / (maxRpm - minRpm).toFloat()
            val shape = when {
                rpm < torquePeakRpm -> {
                    val spoolLag = if (engine.inductionType == InductionType.TURBO && rpm < 2600) 0.78f else 0.94f
                    (1f - norm.pow(2) * 1.15f) * spoolLag
                }
                else -> (1f - norm.pow(2) * 0.92f)
            }.coerceIn(0.45f, 1.0f)

            val tq = (theoreticalPeakTq * shape).coerceAtLeast(35f)
            val hp = (tq * rpm) / 5252f
            DynoPoint(rpm = rpm, horsepower = hp, torqueLbFt = tq)
        }

        val peakHpPt = points.maxByOrNull { it.horsepower } ?: DynoPoint(maxRpm, 100f, 100f)
        val peakTqPt = points.maxByOrNull { it.torqueLbFt } ?: DynoPoint(torquePeakRpm, 100f, 100f)

        val warnings = evaluateWarnings(
            engine = engine,
            materials = materials,
            boost = boost,
            effectiveCr = effectiveCr,
            meanPistonSpeed = meanPistonSpeed,
            peakTorque = peakTqPt.torqueLbFt.roundToInt()
        )

        return DynoReport(
            points = points,
            peakHorsepower = peakHpPt.horsepower.roundToInt(),
            peakHpRpm = peakHpPt.rpm,
            peakTorqueLbFt = peakTqPt.torqueLbFt.roundToInt(),
            peakTorqueRpm = peakTqPt.rpm,
            displacementLiters = disp,
            meanPistonSpeedMs = meanPistonSpeed,
            estimatedEngineWeightKg = estimatedWeight,
            effectiveCompressionRatio = effectiveCr,
            warnings = warnings
        )
    }

    private fun evaluateWarnings(
        engine: EnginePlatform,
        materials: Map<ComponentGroup, MaterialSpec>,
        boost: Float,
        effectiveCr: Float,
        meanPistonSpeed: Float,
        peakTorque: Int
    ): List<CompatibilityWarning> {
        val list = mutableListOf<CompatibilityWarning>()

        // Material boost ceiling checks
        materials.forEach { (group, mat) ->
            if (boost > mat.maxBoostPsi) {
                list += CompatibilityWarning(
                    id = "boost_${group.name}",
                    title = "${mat.name} exceeds boost limit",
                    detail = "${boost.roundToInt()} PSI exceeds recommended ${mat.maxBoostPsi} PSI for ${group.displayName.lowercase()}. Risk of fracture or blown seals.",
                    severity = WarningSeverity.CRITICAL,
                    componentGroup = group
                )
            } else if (boost > mat.maxBoostPsi * 0.85f && boost >= 6f) {
                list += CompatibilityWarning(
                    id = "boost_near_${group.name}",
                    title = "${group.displayName} near boost ceiling",
                    detail = "Running ${boost.roundToInt()} PSI out of ${mat.maxBoostPsi} PSI safe limit on ${mat.name}.",
                    severity = WarningSeverity.CAUTION,
                    componentGroup = group
                )
            }

            // Material RPM ceiling checks
            if (engine.redlineRpm > mat.maxSafeRpm) {
                list += CompatibilityWarning(
                    id = "rpm_${group.name}",
                    title = "Redline exceeds ${group.displayName} rating",
                    detail = "${engine.redlineRpm} RPM is above ${mat.name}'s ${mat.maxSafeRpm} RPM rating. Expect valve float or fatigue.",
                    severity = WarningSeverity.CRITICAL,
                    componentGroup = group
                )
            }

            // Torque limit checks on bottom end
            if ((group == ComponentGroup.CRANKSHAFT || group == ComponentGroup.RODS || group == ComponentGroup.BLOCK) &&
                peakTorque > mat.maxTorqueLbFt
            ) {
                list += CompatibilityWarning(
                    id = "tq_${group.name}",
                    title = "Torque overloads ${mat.name}",
                    detail = "Estimated $peakTorque lb-ft exceeds safe ${mat.maxTorqueLbFt} lb-ft ceiling for ${group.displayName.lowercase()}.",
                    severity = WarningSeverity.CRITICAL,
                    componentGroup = group
                )
            }
        }

        // Octane vs Effective Compression knock check
        val headMat = materials[ComponentGroup.HEAD]
        val ironHeadKnockPenalty = if (headMat?.id == "hd_cast_iron") 1.1f else 0f
        val knockThreshold = 10.7f + engine.fuelType.knockResistanceBoost * 0.25f - ironHeadKnockPenalty
        if (effectiveCr > knockThreshold + 1.4f) {
            list += CompatibilityWarning(
                id = "knock_critical",
                title = "Severe Detonation / Knock Risk",
                detail = "Effective compression ${String.format("%.1f", effectiveCr)}:1 is too high for ${engine.fuelType.label}. Lower compression/boost or switch to 93/E85.",
                severity = WarningSeverity.CRITICAL,
                componentGroup = ComponentGroup.PISTONS
            )
        } else if (effectiveCr > knockThreshold) {
            list += CompatibilityWarning(
                id = "knock_caution",
                title = "Marginal Octane Safety",
                detail = "With ${engine.fuelType.label} and ${String.format("%.1f", effectiveCr)}:1 effective compression, timing will pull under hot weather.",
                severity = WarningSeverity.CAUTION,
                componentGroup = ComponentGroup.PISTONS
            )
        }

        // Piston speed advisory
        if (meanPistonSpeed > 25.5f) {
            list += CompatibilityWarning(
                id = "piston_speed_high",
                title = "Extreme Mean Piston Speed",
                detail = "${String.format("%.1f", meanPistonSpeed)} m/s puts race-level inertia loads on rods and rings. Reduce stroke or redline.",
                severity = WarningSeverity.CRITICAL,
                componentGroup = ComponentGroup.RODS
            )
        } else if (meanPistonSpeed > 21.5f) {
            list += CompatibilityWarning(
                id = "piston_speed_caution",
                title = "High Piston Speed",
                detail = "${String.format("%.1f", meanPistonSpeed)} m/s requires forged internals and frequent oil analysis.",
                severity = WarningSeverity.CAUTION,
                componentGroup = ComponentGroup.RODS
            )
        }

        // Thermal note on 2618 pistons daily driving
        if (materials[ComponentGroup.PISTONS]?.id == "pst_forged_2618" && boost < 8f) {
            list += CompatibilityWarning(
                id = "piston_2618_cold",
                title = "2618 Forged Piston Cold Clearances",
                detail = "2618 aluminum expands heavily when hot and can tick slightly on cold starts. 4032 forged works better for mild street builds.",
                severity = WarningSeverity.CAUTION,
                componentGroup = ComponentGroup.PISTONS
            )
        }

        if (list.isEmpty()) {
            list += CompatibilityWarning(
                id = "all_safe",
                title = "Balanced & Reliable Setup",
                detail = "All materials, fuel octane, boost pressure, and piston speeds sit cleanly inside safe engineering margins.",
                severity = WarningSeverity.SAFE
            )
        }

        return list.sortedByDescending {
            when (it.severity) {
                WarningSeverity.CRITICAL -> 3
                WarningSeverity.CAUTION -> 2
                WarningSeverity.SAFE -> 1
            }
        }
    }
}
