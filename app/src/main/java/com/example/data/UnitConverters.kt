package com.example.data

enum class ConverterTab(
    val id: String,
    val label: String,
    val mobileLabel: String
) {
    LAND("land", "Land Units", "Land"),
    AREA("area", "Area", "Area"),
    LENGTH("length", "Length", "Length"),
    WEIGHT("weight", "Weight", "Weight"),
    TEMPERATURE("temperature", "Temperature", "Temp")
}

enum class UnitGroup(val label: String, val chipLabel: String) {
    ALL("All", "All"),
    METRIC("Metric", "Metric"),
    IMPERIAL("Imperial", "Imperial"),
    INDIAN("Indian / Survey", "Indian")
}

data class LinearUnit(
    val id: String,
    val label: String,
    val symbol: String,
    val toBase: Double,
    val group: UnitGroup,
    val note: String? = null
)

data class TempUnit(
    val id: String,
    val label: String,
    val symbol: String,
    val note: String
)

data class TempBenchmark(
    val label: String,
    val celsius: Double
)

data class CategoryMeta(
    val title: String,
    val subtitle: String,
    val defaultFrom: String,
    val defaultTo: String,
    val presets: List<String>
)

object UnitConvertersData {

    val AREA_UNITS = listOf(
        LinearUnit("sqft", "Square Foot", "sq ft", 0.09290304, UnitGroup.IMPERIAL),
        LinearUnit("sqm", "Square Meter", "m²", 1.0, UnitGroup.METRIC),
        LinearUnit("sqyd", "Square Yard", "sq yd", 0.83612736, UnitGroup.IMPERIAL),
        LinearUnit("sqin", "Square Inch", "sq in", 0.00064516, UnitGroup.IMPERIAL),
        LinearUnit("sqcm", "Square Centimeter", "cm²", 0.0001, UnitGroup.METRIC),
        LinearUnit("are", "Are (R)", "are", 100.0, UnitGroup.METRIC, "10 m × 10 m"),
        LinearUnit("hectare", "Hectare", "ha", 10000.0, UnitGroup.METRIC, "100 Are"),
        LinearUnit("sqkm", "Square Kilometer", "km²", 1000000.0, UnitGroup.METRIC),
        LinearUnit("acre", "Acre", "ac", 4046.8564224, UnitGroup.IMPERIAL),
        LinearUnit("sqmi", "Square Mile", "sq mi", 2589988.110336, UnitGroup.IMPERIAL),
        LinearUnit("cent", "Cent / Decimal", "cent", 40.468564224, UnitGroup.INDIAN, "1/100 acre"),
        LinearUnit("guntha", "Guntha", "guntha", 101.17141056, UnitGroup.INDIAN, "1/40 acre")
    )

    val LENGTH_UNITS = listOf(
        LinearUnit("mm", "Millimeter", "mm", 0.001, UnitGroup.METRIC),
        LinearUnit("cm", "Centimeter", "cm", 0.01, UnitGroup.METRIC),
        LinearUnit("m", "Meter", "m", 1.0, UnitGroup.METRIC),
        LinearUnit("km", "Kilometer", "km", 1000.0, UnitGroup.METRIC),
        LinearUnit("in", "Inch", "in", 0.0254, UnitGroup.IMPERIAL),
        LinearUnit("ft", "Foot", "ft", 0.3048, UnitGroup.IMPERIAL),
        LinearUnit("yd", "Yard", "yd", 0.9144, UnitGroup.IMPERIAL),
        LinearUnit("mi", "Mile", "mi", 1609.344, UnitGroup.IMPERIAL),
        LinearUnit("nmi", "Nautical Mile", "nmi", 1852.0, UnitGroup.IMPERIAL),
        LinearUnit("haath", "Haath (Cubit)", "haath", 0.4572, UnitGroup.INDIAN, "18 inches"),
        LinearUnit("gaj", "Gaj / Vaar", "gaj", 0.9144, UnitGroup.INDIAN, "3 feet"),
        LinearUnit("karam", "Karam", "karam", 1.6764, UnitGroup.INDIAN, "5.5 feet (Punjab/UP)"),
        LinearUnit("chain", "Gunter's Chain", "ch", 20.1168, UnitGroup.INDIAN, "66 feet (revenue survey)"),
        LinearUnit("furlong", "Furlong", "fur", 201.168, UnitGroup.INDIAN, "10 chains")
    )

    val WEIGHT_UNITS = listOf(
        LinearUnit("mg", "Milligram", "mg", 0.000001, UnitGroup.METRIC),
        LinearUnit("g", "Gram", "g", 0.001, UnitGroup.METRIC),
        LinearUnit("kg", "Kilogram", "kg", 1.0, UnitGroup.METRIC),
        LinearUnit("quintal", "Quintal", "q", 100.0, UnitGroup.METRIC, "100 kg (grain markets)"),
        LinearUnit("tonne", "Metric Ton (Tonne)", "t", 1000.0, UnitGroup.METRIC),
        LinearUnit("oz", "Ounce", "oz", 0.028349523125, UnitGroup.IMPERIAL),
        LinearUnit("lb", "Pound", "lb", 0.45359237, UnitGroup.IMPERIAL),
        LinearUnit("st", "Stone", "st", 6.35029318, UnitGroup.IMPERIAL),
        LinearUnit("tola", "Tola", "tola", 0.0116638038, UnitGroup.INDIAN, "11.6638 g (bullion)"),
        LinearUnit("seer", "Seer (Ser)", "seer", 0.933104304, UnitGroup.INDIAN, "80 Tola"),
        LinearUnit("maund", "Maund (Mann)", "maund", 37.32417216, UnitGroup.INDIAN, "40 Seer")
    )

    val TEMP_UNITS = listOf(
        TempUnit("c", "Celsius", "°C", "Water freezes 0° · boils 100°"),
        TempUnit("f", "Fahrenheit", "°F", "Water freezes 32° · boils 212°"),
        TempUnit("k", "Kelvin", "K", "Absolute zero 0 K"),
        TempUnit("r", "Rankine", "°R", "Engineering absolute scale")
    )

    val TEMP_BENCHMARKS = listOf(
        TempBenchmark("Water freezes", 0.0),
        TempBenchmark("Room temp", 22.0),
        TempBenchmark("Hot summer", 40.0),
        TempBenchmark("Human body", 37.0),
        TempBenchmark("Water boils", 100.0)
    )

    fun getCategoryMeta(tab: ConverterTab): CategoryMeta = when (tab) {
        ConverterTab.AREA -> CategoryMeta(
            title = "Area Converter",
            subtitle = "Convert between metric, imperial, and common survey area units.",
            defaultFrom = "sqft",
            defaultTo = "sqm",
            presets = listOf("100", "500", "1000", "2400", "43560")
        )
        ConverterTab.LENGTH -> CategoryMeta(
            title = "Length & Survey Distance",
            subtitle = "Includes metric, imperial, and Indian survey units like Gaj, Karam, Haath, and Gunter's Chain.",
            defaultFrom = "ft",
            defaultTo = "m",
            presets = listOf("1", "10", "33", "66", "100")
        )
        ConverterTab.WEIGHT -> CategoryMeta(
            title = "Weight & Commodity Mass",
            subtitle = "Convert grams, kilograms, quintals, pounds, and traditional Tola, Seer, and Maund units.",
            defaultFrom = "kg",
            defaultTo = "lb",
            presets = listOf("1", "5", "10", "50", "100")
        )
        else -> CategoryMeta(
            title = "Temperature Converter",
            subtitle = "Exact conversions across Celsius, Fahrenheit, Kelvin, and Rankine scales.",
            defaultFrom = "c",
            defaultTo = "f",
            presets = listOf("0", "22", "37", "40", "100")
        )
    }

    fun getLinearUnits(tab: ConverterTab): List<LinearUnit> = when (tab) {
        ConverterTab.AREA -> AREA_UNITS
        ConverterTab.LENGTH -> LENGTH_UNITS
        ConverterTab.WEIGHT -> WEIGHT_UNITS
        else -> emptyList()
    }

    fun convertLinear(value: Double, from: LinearUnit, to: LinearUnit): Double {
        if (!value.isFinite()) return 0.0
        return (value * from.toBase) / to.toBase
    }

    fun convertTemperature(value: Double, fromId: String, toId: String): Double {
        if (!value.isFinite()) return 0.0
        val celsius = when (fromId) {
            "c" -> value
            "f" -> (value - 32.0) * (5.0 / 9.0)
            "k" -> value - 273.15
            "r" -> (value - 491.67) * (5.0 / 9.0)
            else -> value
        }
        return when (toId) {
            "c" -> celsius
            "f" -> celsius * (9.0 / 5.0) + 32.0
            "k" -> celsius + 273.15
            "r" -> (celsius + 273.15) * (9.0 / 5.0)
            else -> celsius
        }
    }

    fun getTempFormulaNote(fromId: String, toId: String): String {
        if (fromId == toId) return "Identity conversion (1:1)"
        return when ("${fromId}_${toId}") {
            "c_f" -> "°F = (°C × 9/5) + 32"
            "f_c" -> "°C = (°F − 32) × 5/9"
            "c_k" -> "K = °C + 273.15"
            "k_c" -> "°C = K − 273.15"
            "f_k" -> "K = (°F − 32) × 5/9 + 273.15"
            "k_f" -> "°F = (K − 273.15) × 9/5 + 32"
            "c_r" -> "°R = (°C + 273.15) × 9/5"
            "r_c" -> "°C = (°R − 491.67) × 5/9"
            "f_r" -> "°R = °F + 459.67"
            "r_f" -> "°F = °R − 459.67"
            "k_r" -> "°R = K × 9/5"
            "r_k" -> "K = °R × 5/9"
            else -> ""
        }
    }
}
