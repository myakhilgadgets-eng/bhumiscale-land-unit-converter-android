package com.example.utils

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sqrt

data class IrregularPlotResult(
    val areaSqFt: Double,
    val perimeterFt: Double,
    val triangle1SqFt: Double? = null,
    val triangle2SqFt: Double? = null,
    val isExact: Boolean = false,
    val isInvalidDiagonal: Boolean = false,
    val hasAllSides: Boolean = false,
    val hasDiagonal: Boolean = false
)

object IrregularPlotMath {

    /**
     * Calculates area and perimeter of a 4-sided irregular plot.
     * Sides are in clockwise order: North (A), East (B), South (C), West (D).
     * Optional diagonal connects corner North-West to South-East (splitting into A-B-diag and C-D-diag).
     *
     * - With a valid diagonal: Exact area via Heron's formula on both triangles.
     * - Without a diagonal: Traditional average-opposite-sides approximation ((A+C)/2 * (B+D)/2).
     */
    fun calculate(
        northFt: Double,
        eastFt: Double,
        southFt: Double,
        westFt: Double,
        diagonalFt: Double?
    ): IrregularPlotResult {
        val a = max(0.0, if (northFt.isFinite()) northFt else 0.0)
        val b = max(0.0, if (eastFt.isFinite()) eastFt else 0.0)
        val c = max(0.0, if (southFt.isFinite()) southFt else 0.0)
        val d = max(0.0, if (westFt.isFinite()) westFt else 0.0)
        val diag = diagonalFt?.takeIf { it.isFinite() && it > 0.0 }

        val perimeter = a + b + c + d
        val hasAllSides = a > 0.0 && b > 0.0 && c > 0.0 && d > 0.0

        if (!hasAllSides) {
            return IrregularPlotResult(
                areaSqFt = 0.0,
                perimeterFt = perimeter,
                isExact = false,
                isInvalidDiagonal = false,
                hasAllSides = false,
                hasDiagonal = diag != null
            )
        }

        if (diag != null) {
            val t1Valid = isValidTriangle(a, b, diag)
            val t2Valid = isValidTriangle(c, d, diag)
            if (!t1Valid || !t2Valid) {
                return IrregularPlotResult(
                    areaSqFt = 0.0,
                    perimeterFt = perimeter,
                    isExact = false,
                    isInvalidDiagonal = true,
                    hasAllSides = true,
                    hasDiagonal = true
                )
            }
            val t1 = heronArea(a, b, diag)
            val t2 = heronArea(c, d, diag)
            return IrregularPlotResult(
                areaSqFt = t1 + t2,
                perimeterFt = perimeter,
                triangle1SqFt = t1,
                triangle2SqFt = t2,
                isExact = true,
                isInvalidDiagonal = false,
                hasAllSides = true,
                hasDiagonal = true
            )
        }

        val approxArea = ((a + c) / 2.0) * ((b + d) / 2.0)
        return IrregularPlotResult(
            areaSqFt = approxArea,
            perimeterFt = perimeter,
            isExact = false,
            isInvalidDiagonal = false,
            hasAllSides = true,
            hasDiagonal = false
        )
    }

    private fun isValidTriangle(x: Double, y: Double, z: Double): Boolean {
        return (x + y > z + 1e-9) && (x + z > y + 1e-9) && (y + z > x + 1e-9)
    }

    private fun heronArea(x: Double, y: Double, z: Double): Double {
        val s = (x + y + z) / 2.0
        val radicand = s * (s - x) * (s - y) * (s - z)
        return if (radicand > 0.0) sqrt(radicand) else 0.0
    }

    /**
     * Suggests the valid range (min, max) for diagonal A-C so users know what values are geometrically possible.
     */
    fun validDiagonalRange(
        northFt: Double,
        eastFt: Double,
        southFt: Double,
        westFt: Double
    ): Pair<Double, Double>? {
        if (northFt <= 0 || eastFt <= 0 || southFt <= 0 || westFt <= 0) return null
        val minDiag = max(abs(northFt - eastFt), abs(southFt - westFt))
        val maxDiag = minOf(northFt + eastFt, southFt + westFt)
        return if (maxDiag > minDiag) (minDiag to maxDiag) else null
    }
}
