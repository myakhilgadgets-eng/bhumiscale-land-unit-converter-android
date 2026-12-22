package com.example.data

enum class LandUnitCategory {
    METRIC,
    IMPERIAL,
    REGIONAL
}

data class LandUnit(
    val id: String,
    val label: String,
    val shortLabel: String,
    val toSqFt: Double,
    val category: LandUnitCategory,
    val note: String? = null
)

data class StateLandProfile(
    val id: String,
    val name: String,
    val region: String,
    val defaultFrom: String,
    val defaultTo: String,
    val summary: String,
    val bighaSqFt: Double? = null,
    val bighaNote: String? = null,
    val gunthaSqFt: Double? = null,
    val units: List<LandUnit>
)

data class DimensionLengthUnit(
    val id: String,
    val label: String,
    val toFeet: Double
)

data class ScaleBenchmark(
    val id: String,
    val label: String,
    val sqFt: Double
)

data class StateTaxPreset(
    val stampDutyPct: Double,
    val registrationPct: Double
)

object LandUnitsData {

    val FEATURED_STATE_IDS = listOf(
        "maharashtra",
        "gujarat",
        "up",
        "rajasthan",
        "wb",
        "bihar",
        "punjab",
        "karnataka",
        "tamilnadu",
        "kerala"
    )

    val REGIONS = listOf("All", "North", "West", "Central", "East", "South", "Northeast")

    val DIMENSION_LENGTH_UNITS = listOf(
        DimensionLengthUnit("ft", "Feet (ft)", 1.0),
        DimensionLengthUnit("m", "Meters (m)", 3.280839895),
        DimensionLengthUnit("yd", "Yards / Gaj (yd)", 3.0),
        DimensionLengthUnit("in", "Inches (in)", 1.0 / 12.0)
    )

    val SCALE_BENCHMARKS = listOf(
        ScaleBenchmark("guntha", "1 Guntha", 1089.0),
        ScaleBenchmark("tennis", "Tennis court", 2808.0),
        ScaleBenchmark("acre", "1 Acre", 43560.0),
        ScaleBenchmark("football", "Football pitch", 76850.0)
    )

    const val SQFT_PER_SQM = 10.7639104167
    const val SQFT_PER_ACRE = 43560.0

    val STATE_PROFILES: List<StateLandProfile> = listOf(
        StateLandProfile(
            id = "standard",
            name = "Standard (All India)",
            region = "National",
            defaultFrom = "acre",
            defaultTo = "sqft",
            summary = "Standard revenue equivalents across India using the 27,225 sq ft pucca bigha reference.",
            bighaSqFt = 27225.0,
            bighaNote = "Pucca (standard) reference",
            gunthaSqFt = 1089.0,
            units = listOf(
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("sqyd", "Square Yard (Gaj)", "sq yd", 9.0, LandUnitCategory.IMPERIAL),
                LandUnit("guntha", "Guntha", "guntha", 1089.0, LandUnitCategory.REGIONAL, "1/40 acre"),
                LandUnit("bigha", "Bigha (Pucca)", "bigha", 27225.0, LandUnitCategory.REGIONAL, "Standard reference"),
                LandUnit("cent", "Cent / Decimal", "cent", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("are", "Are (R)", "are", 1076.39104167, LandUnitCategory.METRIC, "100 sq m"),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC, "10,000 sq m")
            )
        ),
        StateLandProfile(
            id = "maharashtra",
            name = "Maharashtra",
            region = "West",
            defaultFrom = "guntha",
            defaultTo = "sqft",
            summary = "Revenue records (7/12 extract) use Hectare and Are (R), while plots are traded in Guntha and sq ft.",
            bighaSqFt = 27225.0,
            bighaNote = "25 Guntha (standard; varies by district)",
            gunthaSqFt = 1089.0,
            units = listOf(
                LandUnit("guntha", "Guntha", "guntha", 1089.0, LandUnitCategory.REGIONAL, "40 Guntha = 1 Acre"),
                LandUnit("bigha", "Bigha", "bigha", 27225.0, LandUnitCategory.REGIONAL, "25 Guntha (standard)"),
                LandUnit("are", "R (Are)", "R", 1076.39104167, LandUnitCategory.METRIC, "Used on 7/12 extract"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("sqyd", "Square Yard", "sq yd", 9.0, LandUnitCategory.IMPERIAL),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "40 Guntha"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC, "100 R")
            )
        ),
        StateLandProfile(
            id = "gujarat",
            name = "Gujarat",
            region = "West",
            defaultFrom = "vigha",
            defaultTo = "sqyd",
            summary = "Agricultural plots commonly use Vigha (16 Guntha = 17,424 sq ft) and urban plots use Vaar (sq yd).",
            bighaSqFt = 17424.0,
            bighaNote = "16 Guntha (standard Gujarat Vigha)",
            gunthaSqFt = 1089.0,
            units = listOf(
                LandUnit("vigha", "Vigha (16 Guntha)", "vigha", 17424.0, LandUnitCategory.REGIONAL, "Standard Gujarat"),
                LandUnit("vigha_24", "Vigha (24 Guntha)", "vigha-24", 26136.0, LandUnitCategory.REGIONAL, "Saurashtra / regional"),
                LandUnit("guntha", "Guntha", "guntha", 1089.0, LandUnitCategory.REGIONAL, "121 Vaar"),
                LandUnit("sqyd", "Vaar (Sq Yard)", "vaar", 9.0, LandUnitCategory.REGIONAL, "9 sq ft"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "2.5 Vigha (16 Guntha)"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "up",
            name = "Uttar Pradesh",
            region = "North",
            defaultFrom = "bigha_pucca",
            defaultTo = "biswa",
            summary = "UP distinguishes Pucca Bigha (27,225 sq ft) from Kachha Bigha (9,075 sq ft), subdivided into 20 Biswa.",
            bighaSqFt = 27225.0,
            bighaNote = "Pucca: 20 Biswa (Kachha: 9,075 sq ft)",
            units = listOf(
                LandUnit("bigha_pucca", "Bigha (Pucca)", "p-bigha", 27225.0, LandUnitCategory.REGIONAL, "20 Biswa"),
                LandUnit("bigha_kachha", "Bigha (Kachha)", "k-bigha", 9075.0, LandUnitCategory.REGIONAL, "1/3 Pucca Bigha"),
                LandUnit("biswa", "Biswa (Pucca)", "biswa", 1361.25, LandUnitCategory.REGIONAL, "20 Biswansi"),
                LandUnit("biswansi", "Biswansi", "biswansi", 68.0625, LandUnitCategory.REGIONAL, "1/20 Biswa"),
                LandUnit("sqyd", "Gaj (Sq Yard)", "gaj", 9.0, LandUnitCategory.REGIONAL),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "1.6 Pucca Bigha"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC, "3.954 Pucca Bigha")
            )
        ),
        StateLandProfile(
            id = "rajasthan",
            name = "Rajasthan",
            region = "North",
            defaultFrom = "bigha_pucca",
            defaultTo = "sqyd",
            summary = "Pucca Bigha equals 27,225 sq ft (165 × 165 ft); Kachha Bigha is commonly 17,424 sq ft in parts of Rajasthan.",
            bighaSqFt = 27225.0,
            bighaNote = "Pucca: 27,225 (Kachha: 17,424 sq ft)",
            units = listOf(
                LandUnit("bigha_pucca", "Bigha (Pucca)", "p-bigha", 27225.0, LandUnitCategory.REGIONAL, "165 ft × 165 ft"),
                LandUnit("bigha_kachha", "Bigha (Kachha)", "k-bigha", 17424.0, LandUnitCategory.REGIONAL, "132 ft × 132 ft"),
                LandUnit("biswa_pucca", "Biswa (Pucca)", "p-biswa", 1361.25, LandUnitCategory.REGIONAL, "1/20 Pucca Bigha"),
                LandUnit("biswa_kachha", "Biswa (Kachha)", "k-biswa", 871.2, LandUnitCategory.REGIONAL, "1/20 Kachha Bigha"),
                LandUnit("sqyd", "Gaj (Sq Yard)", "gaj", 9.0, LandUnitCategory.REGIONAL),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "mp",
            name = "Madhya Pradesh",
            region = "Central",
            defaultFrom = "bigha",
            defaultTo = "sqft",
            summary = "Standard MP revenue Bigha is 12,000 sq ft (20 Kattha of 600 sq ft each). Northern districts also reference Biswa.",
            bighaSqFt = 12000.0,
            bighaNote = "20 Kattha (600 sq ft each)",
            units = listOf(
                LandUnit("bigha", "Bigha (MP Standard)", "bigha", 12000.0, LandUnitCategory.REGIONAL, "20 Kattha"),
                LandUnit("kattha", "Kattha", "kattha", 600.0, LandUnitCategory.REGIONAL, "1/20 Bigha"),
                LandUnit("biswa", "Biswa (North MP)", "biswa", 1361.25, LandUnitCategory.REGIONAL, "Used near UP border"),
                LandUnit("decimal", "Decimal (Dismil)", "dec", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("sqyd", "Square Yard", "sq yd", 9.0, LandUnitCategory.IMPERIAL),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "3.63 Bigha"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "bihar",
            name = "Bihar",
            region = "East",
            defaultFrom = "bigha",
            defaultTo = "kattha",
            summary = "In Patna and central Bihar, 1 Bigha equals 27,220 sq ft (20 Kattha). Decimal (Dismil) is used on deeds.",
            bighaSqFt = 27220.0,
            bighaNote = "20 Kattha (Patna standard)",
            units = listOf(
                LandUnit("bigha", "Bigha", "bigha", 27220.0, LandUnitCategory.REGIONAL, "20 Kattha"),
                LandUnit("kattha", "Kattha", "kattha", 1361.0, LandUnitCategory.REGIONAL, "20 Dhur"),
                LandUnit("dhur", "Dhur", "dhur", 68.05, LandUnitCategory.REGIONAL, "20 Dhurki"),
                LandUnit("dhurki", "Dhurki", "dhurki", 3.4025, LandUnitCategory.REGIONAL, "1/20 Dhur"),
                LandUnit("decimal", "Dismil (Decimal)", "dismil", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "100 Dismil"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "wb",
            name = "West Bengal",
            region = "East",
            defaultFrom = "bigha",
            defaultTo = "katha",
            summary = "Standard Bengal Bigha is 14,400 sq ft (20 Katha). Deeds also quote Shatak (Decimal = 435.6 sq ft).",
            bighaSqFt = 14400.0,
            bighaNote = "20 Katha (33.06 Shatak)",
            units = listOf(
                LandUnit("bigha", "Bigha", "bigha", 14400.0, LandUnitCategory.REGIONAL, "20 Katha"),
                LandUnit("katha", "Katha", "katha", 720.0, LandUnitCategory.REGIONAL, "16 Chhatak"),
                LandUnit("chhatak", "Chhatak", "chhatak", 45.0, LandUnitCategory.REGIONAL, "1/16 Katha"),
                LandUnit("decimal", "Shatak (Decimal)", "shatak", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "3.025 Bigha"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "assam",
            name = "Assam",
            region = "Northeast",
            defaultFrom = "bigha",
            defaultTo = "katha",
            summary = "Assam land records follow Bigha–Katha–Lessa: 1 Bigha = 5 Katha = 100 Lessa = 14,400 sq ft.",
            bighaSqFt = 14400.0,
            bighaNote = "5 Katha = 100 Lessa",
            units = listOf(
                LandUnit("bigha", "Bigha", "bigha", 14400.0, LandUnitCategory.REGIONAL, "5 Katha"),
                LandUnit("katha", "Katha", "katha", 2880.0, LandUnitCategory.REGIONAL, "20 Lessa"),
                LandUnit("lessa", "Lessa", "lessa", 144.0, LandUnitCategory.REGIONAL, "12 ft × 12 ft"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "3.025 Bigha"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "punjab",
            name = "Punjab & Haryana",
            region = "North",
            defaultFrom = "kanal",
            defaultTo = "marla",
            summary = "Jamabandi records use Killa (Acre), Kanal, and Marla. 1 Killa = 8 Kanal = 160 Marla.",
            bighaSqFt = 10890.0,
            bighaNote = "2 Kanal (regional: 1/4 Killa = 10,890)",
            units = listOf(
                LandUnit("killa", "Killa (Acre)", "killa", 43560.0, LandUnitCategory.REGIONAL, "8 Kanal"),
                LandUnit("kanal", "Kanal", "kanal", 5445.0, LandUnitCategory.REGIONAL, "20 Marla"),
                LandUnit("marla", "Marla", "marla", 272.25, LandUnitCategory.REGIONAL, "9 Sarsahi"),
                LandUnit("sarsahi", "Sarsahi", "sarsahi", 30.25, LandUnitCategory.REGIONAL, "5.5 ft × 5.5 ft"),
                LandUnit("bigha", "Bigha (Local)", "bigha", 10890.0, LandUnitCategory.REGIONAL, "1/4 Acre (2 Kanal)"),
                LandUnit("biswa", "Biswa", "biswa", 544.5, LandUnitCategory.REGIONAL, "1/20 Bigha"),
                LandUnit("sqyd", "Gaj (Sq Yard)", "gaj", 9.0, LandUnitCategory.REGIONAL),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "karnataka",
            name = "Karnataka",
            region = "South",
            defaultFrom = "guntha",
            defaultTo = "sqft",
            summary = "RTC (Pahani) documents record Acre and Guntha (40 Guntha = 1 Acre), while coastal districts use Cent.",
            gunthaSqFt = 1089.0,
            units = listOf(
                LandUnit("guntha", "Gunta (Guntha)", "gunta", 1089.0, LandUnitCategory.REGIONAL, "40 Gunta = 1 Acre"),
                LandUnit("cent", "Cent", "cent", 435.6, LandUnitCategory.REGIONAL, "Coastal Karnataka"),
                LandUnit("ankanam", "Ankanam", "ankanam", 72.0, LandUnitCategory.REGIONAL, "8 ft × 9 ft"),
                LandUnit("ground", "Ground", "ground", 2400.0, LandUnitCategory.REGIONAL, "Urban plot unit"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("sqyd", "Square Yard", "sq yd", 9.0, LandUnitCategory.IMPERIAL),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "tamilnadu",
            name = "Tamil Nadu",
            region = "South",
            defaultFrom = "cent",
            defaultTo = "ground",
            summary = "Urban residential plots use Ground (2,400 sq ft) and agricultural land uses Cent, Acre, and Hectare.",
            units = listOf(
                LandUnit("ground", "Ground", "ground", 2400.0, LandUnitCategory.REGIONAL, "40 ft × 60 ft"),
                LandUnit("cent", "Cent", "cent", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("kuzhi", "Kuzhi", "kuzhi", 144.0, LandUnitCategory.REGIONAL, "12 ft × 12 ft"),
                LandUnit("ma", "Ma", "ma", 14400.0, LandUnitCategory.REGIONAL, "100 Kuzhi"),
                LandUnit("kani", "Kani", "kani", 57600.0, LandUnitCategory.REGIONAL, "4 Ma (1.32 Acre)"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "ap_ts",
            name = "Andhra & Telangana",
            region = "South",
            defaultFrom = "gunta",
            defaultTo = "sqyd",
            summary = "Telangana commonly uses Acre–Gunta and Gajam (sq yd); Andhra Pradesh uses Acre–Cent and Ankanam.",
            gunthaSqFt = 1089.0,
            units = listOf(
                LandUnit("gunta", "Gunta", "gunta", 1089.0, LandUnitCategory.REGIONAL, "121 Gajam"),
                LandUnit("sqyd", "Gajam (Sq Yard)", "gajam", 9.0, LandUnitCategory.REGIONAL, "9 sq ft"),
                LandUnit("cent", "Cent", "cent", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("ankanam", "Ankanam", "ankanam", 72.0, LandUnitCategory.REGIONAL, "Nellore / Rayalaseema"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL, "40 Gunta"),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "kerala",
            name = "Kerala",
            region = "South",
            defaultFrom = "cent",
            defaultTo = "sqft",
            summary = "Residential and agricultural plots are measured primarily in Cent (435.6 sq ft), Are, and Acre.",
            units = listOf(
                LandUnit("cent", "Cent", "cent", 435.6, LandUnitCategory.REGIONAL, "100 Cent = 1 Acre"),
                LandUnit("are", "Are", "are", 1076.39104167, LandUnitCategory.METRIC, "2.471 Cent"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("sqyd", "Square Yard", "sq yd", 9.0, LandUnitCategory.IMPERIAL),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC, "100 Are")
            )
        ),
        StateLandProfile(
            id = "odisha",
            name = "Odisha",
            region = "East",
            defaultFrom = "guntha",
            defaultTo = "decimal",
            summary = "Odisha revenue Guntha equals 1,742.4 sq ft (25 Guntha = 1 Acre), larger than Maharashtra/Karnataka Guntha.",
            gunthaSqFt = 1742.4,
            units = listOf(
                LandUnit("guntha", "Guntha (Odisha)", "guntha", 1742.4, LandUnitCategory.REGIONAL, "25 Guntha = 1 Acre"),
                LandUnit("decimal", "Decimal", "dec", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("mana", "Mana", "mana", 43560.0, LandUnitCategory.REGIONAL, "Equal to 1 Acre"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "uk_hp",
            name = "Uttarakhand & Himachal",
            region = "North",
            defaultFrom = "nali",
            defaultTo = "sqft",
            summary = "Hill districts use Nali (2,160 sq ft) and Mutthi (135 sq ft); plains and HP commonly use the 8,712 sq ft Bigha.",
            bighaSqFt = 8712.0,
            bighaNote = "20 Biswa (HP / Uttarakhand standard)",
            units = listOf(
                LandUnit("nali", "Nali", "nali", 2160.0, LandUnitCategory.REGIONAL, "16 Mutthi"),
                LandUnit("mutthi", "Mutthi", "mutthi", 135.0, LandUnitCategory.REGIONAL, "1/16 Nali"),
                LandUnit("bigha", "Bigha (HP/UK)", "bigha", 8712.0, LandUnitCategory.REGIONAL, "5 Bigha = 1 Acre"),
                LandUnit("biswa", "Biswa", "biswa", 435.6, LandUnitCategory.REGIONAL, "1/20 Bigha"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        ),
        StateLandProfile(
            id = "jharkhand",
            name = "Jharkhand",
            region = "East",
            defaultFrom = "kattha",
            defaultTo = "decimal",
            summary = "Standard Jharkhand records use 27,225 sq ft Bigha (20 Kattha), Dhur, and Decimal (Dismil).",
            bighaSqFt = 27225.0,
            bighaNote = "20 Kattha (standard)",
            units = listOf(
                LandUnit("bigha", "Bigha", "bigha", 27225.0, LandUnitCategory.REGIONAL, "20 Kattha"),
                LandUnit("kattha", "Kattha", "kattha", 1361.25, LandUnitCategory.REGIONAL, "20 Dhur"),
                LandUnit("dhur", "Dhur", "dhur", 68.0625, LandUnitCategory.REGIONAL, "1/20 Kattha"),
                LandUnit("decimal", "Decimal (Dismil)", "dismil", 435.6, LandUnitCategory.REGIONAL, "1/100 acre"),
                LandUnit("sqft", "Square Foot", "sq ft", 1.0, LandUnitCategory.IMPERIAL),
                LandUnit("sqm", "Square Meter", "sq m", 10.7639104167, LandUnitCategory.METRIC),
                LandUnit("acre", "Acre", "acre", 43560.0, LandUnitCategory.IMPERIAL),
                LandUnit("hectare", "Hectare", "ha", 107639.104167, LandUnitCategory.METRIC)
            )
        )
    )

    val COMMON_BIGHA_SQFT_PRESETS = listOf(
        "27,225" to 27225.0,
        "27,220" to 27220.0,
        "17,424" to 17424.0,
        "14,400" to 14400.0,
        "13,612.5" to 13612.5,
        "12,000" to 12000.0,
        "10,890" to 10890.0,
        "9,075" to 9075.0,
        "8,712" to 8712.0
    )

    fun getTaxPresetForState(stateId: String): StateTaxPreset = when (stateId) {
        "maharashtra" -> StateTaxPreset(6.0, 1.0)
        "gujarat" -> StateTaxPreset(4.9, 1.0)
        "up" -> StateTaxPreset(7.0, 1.0)
        "rajasthan" -> StateTaxPreset(6.0, 1.0)
        "mp" -> StateTaxPreset(7.5, 3.0)
        "bihar" -> StateTaxPreset(6.0, 2.0)
        "wb" -> StateTaxPreset(6.0, 1.0)
        "assam" -> StateTaxPreset(8.25, 2.0)
        "punjab" -> StateTaxPreset(7.0, 1.0)
        "karnataka" -> StateTaxPreset(5.6, 1.0)
        "tamilnadu" -> StateTaxPreset(7.0, 2.0)
        "ap_ts" -> StateTaxPreset(5.5, 0.5)
        "kerala" -> StateTaxPreset(8.0, 2.0)
        "odisha" -> StateTaxPreset(5.0, 2.0)
        "uk_hp" -> StateTaxPreset(5.0, 2.0)
        "jharkhand" -> StateTaxPreset(4.0, 3.0)
        else -> StateTaxPreset(6.0, 1.0)
    }

    fun getStateById(id: String): StateLandProfile =
        STATE_PROFILES.find { it.id == id } ?: STATE_PROFILES.first()

    /**
     * Returns a derived StateLandProfile with any user-saved district overrides applied.
     */
    fun applyOverrides(
        state: StateLandProfile,
        overrides: Map<String, CustomUnitOverride>
    ): StateLandProfile {
        if (overrides.isEmpty()) return state
        val stateOverrides = overrides.values.filter { it.stateId == state.id }
        if (stateOverrides.isEmpty()) return state

        val byUnit = stateOverrides.associateBy { it.unitId }
        val updatedUnits = state.units.map { unit ->
            val ov = byUnit[unit.id]
            if (ov != null && ov.toSqFt > 0.0 && ov.toSqFt.isFinite()) {
                val customLabel = if (ov.districtNote.isNotBlank()) {
                    "Custom · ${ov.districtNote}"
                } else {
                    "Custom ratio"
                }
                unit.copy(toSqFt = ov.toSqFt, note = customLabel)
            } else {
                unit
            }
        }
        val bighaOverride = byUnit["bigha"] ?: byUnit["bigha_pucca"] ?: byUnit["vigha"]
        val gunthaOverride = byUnit["guntha"] ?: byUnit["gunta"]
        return state.copy(
            bighaSqFt = bighaOverride?.toSqFt ?: state.bighaSqFt,
            gunthaSqFt = gunthaOverride?.toSqFt ?: state.gunthaSqFt,
            units = updatedUnits
        )
    }

    fun convertLandArea(value: Double, fromUnit: LandUnit, toUnit: LandUnit): Double {
        if (!value.isFinite()) return 0.0
        val sqFt = value * fromUnit.toSqFt
        return sqFt / toUnit.toSqFt
    }

    /**
     * Picks the natural 3-tier hierarchy of units for mixed/compound entry per state.
     * Example: Maharashtra -> Acre, Guntha, Sq Ft; Punjab -> Killa, Kanal, Marla.
     */
    fun getCompoundDefaultUnits(state: StateLandProfile): Triple<String, String, String> {
        val ids = state.units.map { it.id }.toSet()
        return when (state.id) {
            "maharashtra", "karnataka" -> Triple("acre", "guntha", "sqft")
            "ap_ts" -> Triple("acre", "gunta", "sqyd")
            "gujarat" -> Triple("vigha", "guntha", "sqyd")
            "up" -> Triple("bigha_pucca", "biswa", "sqft")
            "rajasthan" -> Triple("bigha_pucca", "biswa_pucca", "sqyd")
            "mp" -> Triple("bigha", "kattha", "sqft")
            "bihar", "jharkhand" -> Triple("bigha", "kattha", "dhur")
            "wb" -> Triple("bigha", "katha", "chhatak")
            "assam" -> Triple("bigha", "katha", "lessa")
            "punjab" -> Triple("killa", "kanal", "marla")
            "tamilnadu" -> Triple("acre", "ground", "cent")
            "kerala" -> Triple("acre", "cent", "sqft")
            "odisha" -> Triple("acre", "guntha", "decimal")
            "uk_hp" -> Triple("nali", "mutthi", "sqft")
            else -> {
                val sorted = state.units.sortedByDescending { it.toSqFt }
                val u1 = if ("acre" in ids) "acre" else sorted.first().id
                val u2 = if ("guntha" in ids) "guntha" else sorted.getOrNull(1)?.id ?: u1
                val u3 = if ("sqft" in ids) "sqft" else sorted.last().id
                Triple(u1, u2, u3)
            }
        }
    }

    /**
     * Breaks down a total area (in sq ft) into whole counts of the given descending units,
     * with the smallest unit carrying any remaining decimal.
     */
    fun computeCompoundBreakdown(
        totalSqFt: Double,
        slotUnits: List<LandUnit>
    ): List<Pair<LandUnit, Double>> {
        if (totalSqFt <= 0.0 || !totalSqFt.isFinite() || slotUnits.isEmpty()) return emptyList()
        val ordered = slotUnits.distinctBy { it.id }.sortedByDescending { it.toSqFt }
        var remaining = totalSqFt
        val result = mutableListOf<Pair<LandUnit, Double>>()
        ordered.forEachIndexed { idx, unit ->
            if (idx == ordered.lastIndex) {
                val lastVal = remaining / unit.toSqFt
                if (lastVal > 0.0001) {
                    result.add(unit to lastVal)
                }
            } else {
                val whole = kotlin.math.floor((remaining + 1e-9) / unit.toSqFt)
                if (whole >= 1.0) {
                    result.add(unit to whole)
                    remaining -= whole * unit.toSqFt
                    if (remaining < 0.0) remaining = 0.0
                }
            }
        }
        return result
    }
}
