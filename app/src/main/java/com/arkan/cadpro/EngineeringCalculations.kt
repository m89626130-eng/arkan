package com.arkan.cadpro

import kotlin.math.PI
import kotlin.math.max

/** Engineering quantity calculations. Lengths are metres, diameters millimetres. */
internal object EngineeringCalculations {
    data class PipeInput(val layer: String, val diameterMm: Int, val lengthM: Double,
        val startInvertM: Double? = null, val endInvertM: Double? = null)
    data class PipeResult(val layer: String, val diameterMm: Int, val lengthM: Double,
        val slopePercent: Double?, val flowDirection: String?)
    data class PipeSummary(val totalLengthM: Double, val lengthByLayerM: Map<String, Double>,
        val lengthByDiameterM: Map<Int, Double>, val segments: List<PipeResult>)

    fun calculatePipes(inputs: List<PipeInput>): PipeSummary {
        inputs.forEach {
            require(it.layer.isNotBlank()) { "اسم طبقة الأنبوب مطلوب." }
            require(it.diameterMm > 0) { "قطر الأنبوب يجب أن يكون أكبر من صفر." }
            positive(it.lengthM, "طول الأنبوب")
            listOfNotNull(it.startInvertM, it.endInvertM).forEach { level ->
                require(level.isFinite()) { "منسوب INV غير صالح." }
            }
        }
        val rows = inputs.map { p ->
            val slope = if (p.startInvertM != null && p.endInvertM != null)
                (p.startInvertM - p.endInvertM) / p.lengthM * 100.0 else null
            PipeResult(p.layer, p.diameterMm, p.lengthM, slope,
                when { slope == null -> null; slope > 0.0 -> "A_TO_B"; slope < 0.0 -> "B_TO_A"; else -> "LEVEL" })
        }
        return PipeSummary(rows.sumOf { it.lengthM },
            rows.groupBy { it.layer }.mapValues { (_, v) -> v.sumOf { it.lengthM } },
            rows.groupBy { it.diameterMm }.mapValues { (_, v) -> v.sumOf { it.lengthM } }, rows)
    }

    data class TrenchInput(val lengthM: Double, val widthM: Double, val depthM: Double,
        val pipeOuterDiameterMm: Double, val beddingThicknessM: Double)
    data class TrenchResult(val excavationM3: Double, val pipeDisplacementM3: Double,
        val beddingM3: Double, val backfillAboveBeddingM3: Double)

    fun calculateTrench(p: TrenchInput): TrenchResult {
        positive(p.lengthM, "طول الخندق"); positive(p.widthM, "عرض الخندق")
        positive(p.depthM, "عمق الخندق"); positive(p.pipeOuterDiameterMm, "القطر الخارجي للأنبوب")
        require(p.beddingThicknessM.isFinite() && p.beddingThicknessM >= 0.0) {
            "سمك الفرشة لا يمكن أن يكون سالباً."
        }
        require(p.beddingThicknessM <= p.depthM) { "سمك الفرشة أكبر من عمق الخندق." }
        val excavation = p.lengthM * p.widthM * p.depthM
        val radius = p.pipeOuterDiameterMm / 2000.0
        val pipe = PI * radius * radius * p.lengthM
        val bedding = p.lengthM * p.widthM * p.beddingThicknessM
        return TrenchResult(excavation, pipe, bedding, max(0.0, excavation - pipe - bedding))
    }

    data class RoadLayerInput(val name: String, val lengthM: Double, val widthM: Double,
        val compactedThicknessM: Double, val looseAllowanceFraction: Double = 0.0,
        val densityTonnesPerM3: Double? = null)
    data class RoadLayerResult(val name: String, val areaM2: Double, val compactedVolumeM3: Double,
        val looseVolumeM3: Double, val estimatedTonnes: Double?)

    fun calculateRoadLayer(p: RoadLayerInput): RoadLayerResult {
        require(p.name.isNotBlank()) { "اسم طبقة الطريق مطلوب." }
        positive(p.lengthM, "طول طبقة الطريق"); positive(p.widthM, "عرض طبقة الطريق")
        positive(p.compactedThicknessM, "سمك طبقة الطريق")
        require(p.looseAllowanceFraction.isFinite() && p.looseAllowanceFraction >= 0.0) {
            "نسبة الزيادة للمواد المفككة لا يمكن أن تكون سالبة."
        }
        p.densityTonnesPerM3?.let { positive(it, "كثافة المادة") }
        val area = p.lengthM * p.widthM
        val compacted = area * p.compactedThicknessM
        return RoadLayerResult(p.name, area, compacted,
            compacted * (1.0 + p.looseAllowanceFraction), p.densityTonnesPerM3?.let { compacted * it })
    }

    data class RebarInput(val diameterMm: Double, val totalLengthM: Double)
    data class BuildingMemberInput(val name: String, val kind: String, val lengthM: Double,
        val widthM: Double, val heightM: Double, val reinforcement: List<RebarInput> = emptyList())
    data class BuildingMemberResult(val name: String, val concreteM3: Double,
        val formworkM2: Double, val reinforcementKg: Double)

    fun calculateBuildingMember(p: BuildingMemberInput): BuildingMemberResult {
        require(p.name.isNotBlank()) { "اسم العنصر الإنشائي مطلوب." }
        positive(p.lengthM, "طول العنصر"); positive(p.widthM, "عرض العنصر")
        positive(p.heightM, "ارتفاع/سمك العنصر")
        val l = p.lengthM; val w = p.widthM; val h = p.heightM
        val formwork = when (p.kind.uppercase()) {
            "FOOTING", "COLUMN" -> 2.0 * (l + w) * h
            "BEAM" -> (2.0 * h + w) * l
            "SLAB" -> l * w
            "WALL" -> 2.0 * l * h + 2.0 * w * h
            else -> error("نوع العنصر غير مدعوم: " + p.kind)
        }
        val steel = p.reinforcement.sumOf { bar ->
            positive(bar.diameterMm, "قطر سيخ التسليح")
            positive(bar.totalLengthM, "إجمالي طول حديد التسليح")
            bar.totalLengthM * bar.diameterMm * bar.diameterMm / 162.0
        }
        return BuildingMemberResult(p.name, l * w * h, formwork, steel)
    }

    private fun positive(value: Double, label: String) {
        require(value.isFinite() && value > 0.0) { label + " يجب أن يكون رقماً موجباً وصحيحاً." }
    }
}
