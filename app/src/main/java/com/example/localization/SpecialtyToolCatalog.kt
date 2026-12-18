package com.example.localization

import com.example.data.local.ToolType
import com.example.domain.calc.ToolCategoryFilter

data class SpecialtyFieldDef(
    val key: String,
    val labelFa: String,
    val labelEn: String,
    val unitFa: String = "",
    val unitEn: String = "",
    val defaultValue: String,
    val isCurrencyUnit: Boolean = false
)

data class SpecialtyToolSpec(
    val type: ToolType,
    val category: ToolCategoryFilter,
    val titleFa: String,
    val titleEn: String,
    val descFa: String,
    val descEn: String,
    val fields: List<SpecialtyFieldDef>,
    val unitPriceLabelFa: String? = null,
    val unitPriceLabelEn: String? = null
)

data class ToolCatalogEntry(
    val type: ToolType,
    val category: ToolCategoryFilter,
    val title: String,
    val description: String
)

object SpecialtyToolCatalog {

    val specialtySpecs: Map<ToolType, SpecialtyToolSpec> = listOf(
        SpecialtyToolSpec(
            type = ToolType.BUILT_UP_AREA,
            category = ToolCategoryFilter.AREA_PLANNING,
            titleFa = "محاسبه زیربنا",
            titleEn = "Built-up Area",
            descFa = "زیربنای کل، مفید و تراکم",
            descEn = "Gross, net & density",
            fields = listOf(
                SpecialtyFieldDef("landArea", "مساحت کل زمین", "Total Land Area", "مترمربع", "m²", "250"),
                SpecialtyFieldDef("occupancy", "درصد سطح اشغال", "Occupancy Ratio", "٪", "%", "60"),
                SpecialtyFieldDef("floors", "تعداد طبقات ساخت", "Number of Floors", "طبقه", "floors", "4"),
                SpecialtyFieldDef("usefulRatio", "نسبت سطح مفید به کل", "Useful-to-Gross Ratio", "٪", "%", "85")
            ),
            unitPriceLabelFa = "هزینه تخمینی هر مترمربع (اختیاری)",
            unitPriceLabelEn = "Est. Cost per m² (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.FLOOR_COUNT,
            category = ToolCategoryFilter.AREA_PLANNING,
            titleFa = "محاسبه تعداد طبقات",
            titleEn = "Floor Count",
            descFa = "طبقات مجاز طبق تراکم",
            descEn = "Allowable floors & height",
            fields = listOf(
                SpecialtyFieldDef("landArea", "مساحت زمین", "Land Area", "مترمربع", "m²", "300"),
                SpecialtyFieldDef("densityPercent", "تراکم مجاز کل", "Allowable Density", "٪", "%", "240"),
                SpecialtyFieldDef("occupancy", "سطح اشغال هر طبقه", "Floor Occupancy", "٪", "%", "60"),
                SpecialtyFieldDef("floorHeight", "ارتفاع هر طبقه", "Floor-to-Floor Height", "متر", "m", "3.2")
            ),
            unitPriceLabelFa = "هزینه هر طبقه (اختیاری)",
            unitPriceLabelEn = "Cost per Floor (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.BUILDING_MATERIALS,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "مصالح ساختمانی",
            titleEn = "Building Materials",
            descFa = "سیمان، شن، ماسه و آب",
            descEn = "Cement, sand, gravel & water",
            fields = listOf(
                SpecialtyFieldDef("volume", "حجم کار / بتن‌ریزی", "Concrete Volume", "مترمکعب", "m³", "10"),
                SpecialtyFieldDef("cementKgPerM3", "عیار سیمان", "Cement Grade", "ک‌گ/م۳", "kg/m³", "350"),
                SpecialtyFieldDef("sandKgPerM3", "مقدار ماسه در مترمکعب", "Sand per m³", "ک‌گ/م۳", "kg/m³", "750"),
                SpecialtyFieldDef("gravelKgPerM3", "مقدار شن در مترمکعب", "Gravel per m³", "ک‌گ/م۳", "kg/m³", "1050"),
                SpecialtyFieldDef("wastePercent", "درصد پرت و ضریب اطمینان", "Waste Allowance", "٪", "%", "5")
            ),
            unitPriceLabelFa = "قیمت هر مترمکعب (اختیاری)",
            unitPriceLabelEn = "Price per m³ (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.FOUNDATION,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "محاسبه فونداسیون",
            titleEn = "Foundation",
            descFa = "بتن، مگر، میلگرد و قالب",
            descEn = "Concrete, rebar & formwork",
            fields = listOf(
                SpecialtyFieldDef("length", "طول کل پی / فونداسیون", "Foundation Length", "متر", "m", "18"),
                SpecialtyFieldDef("width", "عرض معادل پی", "Foundation Width", "متر", "m", "12"),
                SpecialtyFieldDef("thicknessCm", "ارتفاع / ضخامت پی", "Thickness", "سانتی‌متر", "cm", "60"),
                SpecialtyFieldDef("leanConcreteCm", "ضخامت بتن مگر", "Lean Concrete", "سانتی‌متر", "cm", "10"),
                SpecialtyFieldDef("rebarRatio", "نسبت میلگرد (ک‌گ در م۳)", "Rebar Ratio", "ک‌گ/م۳", "kg/m³", "105"),
                SpecialtyFieldDef("safetyMargin", "ضریب اطمینان بتن", "Safety Margin", "٪", "%", "5")
            ),
            unitPriceLabelFa = "قیمت هر مترمکعب بتن (اختیاری)",
            unitPriceLabelEn = "Price per m³ (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.CONCRETE_STRUCTURE,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "اسکلت بتنی",
            titleEn = "Concrete Frame",
            descFa = "بتن، میلگرد و قالب‌بندی",
            descEn = "Concrete, steel & formwork",
            fields = listOf(
                SpecialtyFieldDef("builtUpArea", "زیربنای کل سازه", "Total Built-up Area", "مترمربع", "m²", "500"),
                SpecialtyFieldDef("concretePerSqm", "بتن مصرفی در مترمربع", "Concrete per m²", "م۳/م۲", "m³/m²", "0.42"),
                SpecialtyFieldDef("rebarPerSqm", "میلگرد مصرفی در مترمربع", "Rebar per m²", "ک‌گ/م۲", "kg/m²", "52"),
                SpecialtyFieldDef("formworkRatio", "ضریب قالب‌بندی", "Formwork Ratio", "م۲/م۲", "m²/m²", "2.2"),
                SpecialtyFieldDef("wastePercent", "درصد پرت مصالح", "Waste Percent", "٪", "%", "5")
            ),
            unitPriceLabelFa = "هزینه هر مترمربع اسکلت (اختیاری)",
            unitPriceLabelEn = "Cost per m² Frame (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.STEEL_STRUCTURE,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "اسکلت فلزی",
            titleEn = "Steel Frame",
            descFa = "وزن تیرآهن، تناژ و اتصالات",
            descEn = "Steel profiles, tons & bolts",
            fields = listOf(
                SpecialtyFieldDef("weightPerMeter", "وزن هر متر پروفیل", "Profile Unit Weight", "ک‌گ/م", "kg/m", "18.8"),
                SpecialtyFieldDef("memberLength", "طول هر شاخه / المان", "Member Length", "متر", "m", "6"),
                SpecialtyFieldDef("memberCount", "تعداد کل شاخه‌ها", "Member Count", "عدد", "pcs", "24"),
                SpecialtyFieldDef("connectionPercent", "درصد ورق و اتصالات", "Connections Allowance", "٪", "%", "12")
            ),
            unitPriceLabelFa = "قیمت هر کیلوگرم فولاد (اختیاری)",
            unitPriceLabelEn = "Price per kg Steel (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.BRICK_BLOCK,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "آجر و بلوک",
            titleEn = "Brick & Block",
            descFa = "تعداد دیوارچینی و ملات",
            descEn = "Units count & mortar",
            fields = listOf(
                SpecialtyFieldDef("wallLength", "طول دیوار", "Wall Length", "متر", "m", "12"),
                SpecialtyFieldDef("wallHeight", "ارتفاع دیوار", "Wall Height", "متر", "m", "3"),
                SpecialtyFieldDef("openingsArea", "مساحت در و پنجره", "Openings Area", "مترمربع", "m²", "3"),
                SpecialtyFieldDef("unitLengthCm", "طول آجر / بلوک", "Unit Length", "سانتی‌متر", "cm", "40"),
                SpecialtyFieldDef("unitHeightCm", "ارتفاع آجر / بلوک", "Unit Height", "سانتی‌متر", "cm", "20"),
                SpecialtyFieldDef("mortarJointCm", "ضخامت بند ملات", "Mortar Joint", "سانتی‌متر", "cm", "1.5"),
                SpecialtyFieldDef("wastePercent", "درصد پرت", "Waste Percent", "٪", "%", "7")
            ),
            unitPriceLabelFa = "قیمت هر عدد آجر/بلوک (اختیاری)",
            unitPriceLabelEn = "Price per Unit (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.PLASTER_CEMENT,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "گچ و سیمان",
            titleEn = "Plaster & Cement",
            descFa = "کیسه و وزن مصرفی سطح",
            descEn = "Bags & total kg needed",
            fields = listOf(
                SpecialtyFieldDef("surfaceArea", "مساحت کل سطح", "Surface Area", "مترمربع", "m²", "120"),
                SpecialtyFieldDef("thicknessCm", "ضخامت اجرا", "Thickness", "سانتی‌متر", "cm", "2"),
                SpecialtyFieldDef("consumptionKgPerSqmCm", "مصرف در مترمربع (۱ س‌م)", "Rate per m²/cm", "ک‌گ", "kg", "12"),
                SpecialtyFieldDef("bagWeightKg", "وزن هر کیسه", "Bag Weight", "کیلوگرم", "kg", "40"),
                SpecialtyFieldDef("wastePercent", "درصد پرت", "Waste Percent", "٪", "%", "5")
            ),
            unitPriceLabelFa = "قیمت هر کیسه (اختیاری)",
            unitPriceLabelEn = "Price per Bag (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.PLASTERING_WHITEWASH,
            category = ToolCategoryFilter.FINISHING_FACADE,
            titleFa = "گچ‌کاری و سفیدکاری",
            titleEn = "Plaster & Whitewash",
            descFa = "گچ‌وخاک زیرکار و سفیدکاری",
            descEn = "Base & finish plaster bags",
            fields = listOf(
                SpecialtyFieldDef("grossArea", "مساحت کل دیوار و سقف", "Gross Wall & Ceiling", "مترمربع", "m²", "180"),
                SpecialtyFieldDef("openingsArea", "کسر بازشوها", "Openings Area", "مترمربع", "m²", "12"),
                SpecialtyFieldDef("baseCoatCm", "ضخامت گچ و خاک", "Base Coat Thickness", "سانتی‌متر", "cm", "2.5"),
                SpecialtyFieldDef("finishCoatMm", "ضخامت سفیدکاری", "Whitewash Thickness", "میلی‌متر", "mm", "3"),
                SpecialtyFieldDef("wastePercent", "درصد پرت", "Waste Percent", "٪", "%", "5")
            ),
            unitPriceLabelFa = "دستمزد/مصالح هر مترمربع (اختیاری)",
            unitPriceLabelEn = "Rate per m² (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.MORTAR_SAND,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "ملات و ماسه",
            titleEn = "Mortar & Sand",
            descFa = "نسبت اختلاط، ماسه و سیمان",
            descEn = "Mix ratio, sand & cement",
            fields = listOf(
                SpecialtyFieldDef("area", "مساحت سطح اجرا", "Surface Area", "مترمربع", "m²", "80"),
                SpecialtyFieldDef("thicknessCm", "ضخامت ملات", "Mortar Thickness", "سانتی‌متر", "cm", "3"),
                SpecialtyFieldDef("sandParts", "نسبت ماسه به ۱ سیمان", "Sand Parts (1:N)", "واحد", "parts", "4"),
                SpecialtyFieldDef("dryFactor", "ضریب حجم خشک", "Dry Bulk Factor", "ضریب", "x", "1.30"),
                SpecialtyFieldDef("wastePercent", "درصد پرت", "Waste Percent", "٪", "%", "5")
            ),
            unitPriceLabelFa = "قیمت هر مترمکعب ملات (اختیاری)",
            unitPriceLabelEn = "Price per m³ Mortar (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.FACADE_STONE,
            category = ToolCategoryFilter.FINISHING_FACADE,
            titleFa = "سنگ و سرامیک نما",
            titleEn = "Facade Stone & Tile",
            descFa = "متراژ نما، اسکوپ و دوغاب",
            descEn = "Area, anchors & mortar",
            fields = listOf(
                SpecialtyFieldDef("grossArea", "مساحت کل نما", "Gross Facade Area", "مترمربع", "m²", "140"),
                SpecialtyFieldDef("openingsArea", "کسر پنجره‌های نما", "Facade Openings", "مترمربع", "m²", "24"),
                SpecialtyFieldDef("anchorsPerSqm", "تعداد اسکوپ در مترمربع", "Anchors per m²", "عدد", "pcs", "4"),
                SpecialtyFieldDef("mortarCm", "ضخامت دوغاب پشت سنگ", "Backing Mortar", "سانتی‌متر", "cm", "3.5"),
                SpecialtyFieldDef("wastePercent", "درصد پرت برش سنگ", "Cutting Waste", "٪", "%", "10")
            ),
            unitPriceLabelFa = "قیمت هر مترمربع سنگ/سرامیک (اختیاری)",
            unitPriceLabelEn = "Price per m² Stone (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.WATERPROOFING_ISOGAM,
            category = ToolCategoryFilter.FINISHING_FACADE,
            titleFa = "عایق و ایزوگام",
            titleEn = "Waterproofing & Isogam",
            descFa = "تعداد رول، ماهیچه و پرایمر",
            descEn = "Rolls, turn-up & primer",
            fields = listOf(
                SpecialtyFieldDef("area", "مساحت کف / پشت‌بام", "Surface Area", "مترمربع", "m²", "120"),
                SpecialtyFieldDef("parapetPerimeter", "طول قرنیز و جانپناه", "Parapet Perimeter", "متر", "m", "44"),
                SpecialtyFieldDef("turnUpCm", "ارتفاع برگردان دیواره", "Turn-up Height", "سانتی‌متر", "cm", "30"),
                SpecialtyFieldDef("overlapWaste", "همپوشانی و پرت رول", "Overlap & Waste", "٪", "%", "12"),
                SpecialtyFieldDef("rollCoverage", "متراژ هر رول استاندارد", "Roll Coverage", "مترمربع", "m²", "10")
            ),
            unitPriceLabelFa = "قیمت هر مترمربع ایزوگام (اختیاری)",
            unitPriceLabelEn = "Price per m² Isogam (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.PIPES_FITTINGS,
            category = ToolCategoryFilter.MEP_OPENINGS,
            titleFa = "لوله و اتصالات",
            titleEn = "Pipes & Fittings",
            descFa = "تعداد شاخه لوله و زانو",
            descEn = "Pipe sticks & fittings",
            fields = listOf(
                SpecialtyFieldDef("pipeRunM", "طول کل مسیر لوله‌کشی", "Total Pipe Run", "متر", "m", "85"),
                SpecialtyFieldDef("stockPipeM", "طول هر شاخه لوله", "Stock Pipe Length", "متر", "m", "4"),
                SpecialtyFieldDef("fittingsPer10m", "تخمین اتصال در هر ۱۰ متر", "Fittings per 10m", "عدد", "pcs", "4"),
                SpecialtyFieldDef("wastePercent", "درصد پرت برش", "Waste Percent", "٪", "%", "8")
            ),
            unitPriceLabelFa = "قیمت هر متر لوله (اختیاری)",
            unitPriceLabelEn = "Price per m Pipe (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.ELECTRICAL_WIRING,
            category = ToolCategoryFilter.MEP_OPENINGS,
            titleFa = "سیم و کابل برق",
            titleEn = "Electrical Wiring",
            descFa = "متراژ سیم و تعداد کلاف",
            descEn = "Wire length & coils",
            fields = listOf(
                SpecialtyFieldDef("routeLengthM", "طول مسیر لوله‌گذاری", "Conduit Route Length", "متر", "m", "120"),
                SpecialtyFieldDef("wiresPerRoute", "تعداد رشته سیم در مسیر", "Wires per Route", "رشته", "cores", "3"),
                SpecialtyFieldDef("coilLengthM", "متراژ هر حلقه / کلاف", "Coil Length", "متر", "m", "100"),
                SpecialtyFieldDef("slackPercent", "اضافه سربندی و تابلو", "Slack & Waste", "٪", "%", "10")
            ),
            unitPriceLabelFa = "قیمت هر متر سیم (اختیاری)",
            unitPriceLabelEn = "Price per m Wire (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.DOORS_WINDOWS,
            category = ToolCategoryFilter.MEP_OPENINGS,
            titleFa = "در و پنجره",
            titleEn = "Doors & Windows",
            descFa = "متراژ بازشو، شیشه و فریم",
            descEn = "Openings area & frames",
            fields = listOf(
                SpecialtyFieldDef("doorsCount", "تعداد در", "Doors Count", "عدد", "pcs", "6"),
                SpecialtyFieldDef("doorWidthCm", "عرض هر در", "Door Width", "سانتی‌متر", "cm", "90"),
                SpecialtyFieldDef("doorHeightCm", "ارتفاع هر در", "Door Height", "سانتی‌متر", "cm", "210"),
                SpecialtyFieldDef("windowsCount", "تعداد پنجره", "Windows Count", "عدد", "pcs", "5"),
                SpecialtyFieldDef("windowWidthCm", "عرض هر پنجره", "Window Width", "سانتی‌متر", "cm", "150"),
                SpecialtyFieldDef("windowHeightCm", "ارتفاع هر پنجره", "Window Height", "سانتی‌متر", "cm", "140")
            ),
            unitPriceLabelFa = "قیمت میانگین هر مترمربع (اختیاری)",
            unitPriceLabelEn = "Avg Price per m² (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.ROOF_CEILING,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "سقف و پوشش",
            titleEn = "Roof & Ceiling",
            descFa = "تیرچه، بلوک سقفی و کناف",
            descEn = "Joists, blocks & panels",
            fields = listOf(
                SpecialtyFieldDef("length", "طول دهانه سقف", "Roof Length", "متر", "m", "10"),
                SpecialtyFieldDef("width", "عرض / طول تیرچه", "Roof Width (Span)", "متر", "m", "5"),
                SpecialtyFieldDef("joistSpacingCm", "فاصله محور تیرچه‌ها", "Joist Spacing", "سانتی‌متر", "cm", "50"),
                SpecialtyFieldDef("unitCoverageSqm", "سطح پوشش هر بلوک/پانل", "Block / Panel Area", "مترمربع", "m²", "0.16"),
                SpecialtyFieldDef("wastePercent", "درصد پرت پوشش", "Waste Percent", "٪", "%", "7")
            ),
            unitPriceLabelFa = "قیمت هر مترمربع سقف (اختیاری)",
            unitPriceLabelEn = "Price per m² Roof (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.STAIRS,
            category = ToolCategoryFilter.STRUCTURE_MASONRY,
            titleFa = "پله و راه‌پله",
            titleEn = "Stairs & Staircase",
            descFa = "تعداد پله، خیز، بتن و سنگ",
            descEn = "Steps, rise, run & stone",
            fields = listOf(
                SpecialtyFieldDef("floorHeightCm", "ارتفاع کف تا کف طبقه", "Floor-to-Floor Height", "سانتی‌متر", "cm", "320"),
                SpecialtyFieldDef("targetRiserCm", "ارتفاع مطلوب هر خیز", "Target Riser Height", "سانتی‌متر", "cm", "18"),
                SpecialtyFieldDef("treadCm", "عرض کف پله", "Tread Depth", "سانتی‌متر", "cm", "30"),
                SpecialtyFieldDef("stairWidthCm", "عرض باکس پله", "Stair Width", "سانتی‌متر", "cm", "110"),
                SpecialtyFieldDef("waistCm", "ضخامت دال مایل پله", "Waist Slab Thickness", "سانتی‌متر", "cm", "15")
            ),
            unitPriceLabelFa = "هزینه هر پله (اختیاری)",
            unitPriceLabelEn = "Cost per Step (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.WALL_PARTITIONING,
            category = ToolCategoryFilter.FINISHING_FACADE,
            titleFa = "دیوار و تیغه‌چینی",
            titleEn = "Walls & Partitions",
            descFa = "متراژ تیغه، بلوک و وال‌پست",
            descEn = "Partition area & wall-post",
            fields = listOf(
                SpecialtyFieldDef("wallLength", "طول کل تیغه‌چینی", "Total Partition Length", "متر", "m", "20"),
                SpecialtyFieldDef("wallHeight", "ارتفاع تیغه", "Wall Height", "متر", "m", "2.9"),
                SpecialtyFieldDef("openingsArea", "کسر بازشوها", "Openings Area", "مترمربع", "m²", "4"),
                SpecialtyFieldDef("unitsPerSqm", "تعداد بلوک در مترمربع", "Units per m²", "عدد/م۲", "pcs/m²", "12.5"),
                SpecialtyFieldDef("postSpacingM", "فاصله وال‌پست / مهاربند", "Wall-Post Spacing", "متر", "m", "4"),
                SpecialtyFieldDef("wastePercent", "درصد پرت", "Waste Percent", "٪", "%", "5")
            ),
            unitPriceLabelFa = "قیمت هر مترمربع دیوارچینی (اختیاری)",
            unitPriceLabelEn = "Price per m² Wall (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.LABOR_WAGE,
            category = ToolCategoryFilter.COST_RISK,
            titleFa = "دستمزد نیروی انسانی",
            titleEn = "Labor & Workforce",
            descFa = "تعداد نیرو، روزکار و بیمه",
            descEn = "Crew days, wages & benefits",
            fields = listOf(
                SpecialtyFieldDef("workersCount", "تعداد کارگر / استادکار", "Workers Count", "نفر", "workers", "5"),
                SpecialtyFieldDef("workingDays", "تعداد روزهای کاری", "Working Days", "روز", "days", "20"),
                SpecialtyFieldDef("dailyWage", "دستمزد روزانه هر نفر", "Daily Wage per Worker", "", "", "1200000", isCurrencyUnit = true),
                SpecialtyFieldDef("overtimePercent", "اضافه‌کاری / پاداش", "Overtime / Bonus", "٪", "%", "0"),
                SpecialtyFieldDef("insurancePercent", "بیمه و کسورات کارفرما", "Insurance & Benefits", "٪", "%", "0")
            )
        ),
        SpecialtyToolSpec(
            type = ToolType.TRANSPORT_MACHINERY,
            category = ToolCategoryFilter.COST_RISK,
            titleFa = "حمل‌ونقل و ماشین‌آلات",
            titleEn = "Transport & Machinery",
            descFa = "کرایه حمل، جرثقیل و بیل",
            descEn = "Equipment hours & freight",
            fields = listOf(
                SpecialtyFieldDef("machineryHours", "مدت کارکرد ماشین‌آلات", "Machinery Hours / Days", "ساعت/روز", "hrs", "16"),
                SpecialtyFieldDef("machineryRate", "نرخ هر ساعت / روز کارکرد", "Rate per Hour / Day", "", "", "1500000", isCurrencyUnit = true),
                SpecialtyFieldDef("tripsCount", "تعداد سرویس حمل مصالح", "Transport Trips", "سرویس", "trips", "6"),
                SpecialtyFieldDef("tripRate", "کرایه هر سرویس حمل", "Freight per Trip", "", "", "2500000", isCurrencyUnit = true),
                SpecialtyFieldDef("extraLoading", "هزینه بارگیری و سوخت جانبی", "Loading & Fuel Extra", "", "", "0", isCurrencyUnit = true)
            )
        ),
        SpecialtyToolSpec(
            type = ToolType.MATERIAL_WASTE,
            category = ToolCategoryFilter.COST_RISK,
            titleFa = "محاسبه پرت مصالح",
            titleEn = "Material Waste",
            descFa = "مقدار پرت، سفارش کل و هزینه",
            descEn = "Waste qty & cost impact",
            fields = listOf(
                SpecialtyFieldDef("netQuantity", "مقدار خالص محاسبه‌شده", "Net Material Quantity", "واحد", "units", "100"),
                SpecialtyFieldDef("wastePercent", "درصد پرت مصالح", "Waste Percentage", "٪", "%", "8")
            ),
            unitPriceLabelFa = "قیمت واحد مصالح (اختیاری)",
            unitPriceLabelEn = "Material Unit Price (Optional)"
        ),
        SpecialtyToolSpec(
            type = ToolType.PERMITS_OVERHEAD,
            category = ToolCategoryFilter.COST_RISK,
            titleFa = "هزینه‌های جانبی و مجوزها",
            titleEn = "Permits & Legal",
            descFa = "جواز، عوارض، انشعاب و بیمه",
            descEn = "Permits, utilities & legal",
            fields = listOf(
                SpecialtyFieldDef("builtUpArea", "کل زیربنای پروژه", "Total Built-up Area", "مترمربع", "m²", "400"),
                SpecialtyFieldDef("permitRatePerSqm", "تعرفه عوارض/جواز هر مترمربع", "Permit Fee per m²", "", "", "2000000", isCurrencyUnit = true),
                SpecialtyFieldDef("engineeringFees", "حق‌الزحمه طراحی و نظارت", "Engineering & Supervision", "", "", "0", isCurrencyUnit = true),
                SpecialtyFieldDef("utilityFees", "انشعابات آب، برق و گاز", "Utility Connections", "", "", "0", isCurrencyUnit = true),
                SpecialtyFieldDef("insuranceAdmin", "بیمه و هزینه‌های اداری", "Insurance & Admin", "", "", "0", isCurrencyUnit = true)
            )
        ),
        SpecialtyToolSpec(
            type = ToolType.CONTINGENCY_RISK,
            category = ToolCategoryFilter.COST_RISK,
            titleFa = "ذخیره احتیاطی و ریسک",
            titleEn = "Contingency & Risk",
            descFa = "پیش‌بینی‌نشده و ریسک تورم",
            descEn = "Reserves & escalation buffer",
            fields = listOf(
                SpecialtyFieldDef("baseBudget", "بودجه پایه برآوردی پروژه", "Base Project Budget", "", "", "5000000000", isCurrencyUnit = true),
                SpecialtyFieldDef("contingencyPercent", "ذخیره احتیاطی فنی", "Technical Contingency", "٪", "%", "10"),
                SpecialtyFieldDef("inflationRiskPercent", "ذخیره ریسک تورم و تعدیل", "Inflation Risk Buffer", "٪", "%", "15")
            )
        )
    ).associateBy { it.type }

    fun getSpec(toolType: ToolType): SpecialtyToolSpec? = specialtySpecs[toolType]

    fun headerTitle(toolType: ToolType, strings: SakhtYarStrings, language: AppLanguage): String = when (toolType) {
        ToolType.TILE -> strings.tileHeaderTitle
        ToolType.PAINT -> strings.paintHeaderTitle
        ToolType.CONCRETE -> strings.concreteHeaderTitle
        ToolType.FLOORING -> strings.flooringHeaderTitle
        ToolType.AREA -> strings.areaHeaderTitle
        ToolType.COST -> strings.costHeaderTitle
        ToolType.QUICK_ESTIMATE -> strings.est.quickEstimationTitle
        ToolType.DETAILED_ESTIMATE -> strings.est.detailedEstimationTitle
        else -> specialtySpecs[toolType]?.let {
            if (language == AppLanguage.PERSIAN) it.titleFa else it.titleEn
        } ?: strings.toolsHeaderTitle
    }

    fun categoryLabel(filter: ToolCategoryFilter, language: AppLanguage): String = when (filter) {
        ToolCategoryFilter.ALL -> if (language == AppLanguage.PERSIAN) "همه ابزارها" else "All Tools"
        ToolCategoryFilter.AREA_PLANNING -> if (language == AppLanguage.PERSIAN) "متراژ و طبقات" else "Area & Planning"
        ToolCategoryFilter.STRUCTURE_MASONRY -> if (language == AppLanguage.PERSIAN) "سازه و سفت‌کاری" else "Structure & Masonry"
        ToolCategoryFilter.FINISHING_FACADE -> if (language == AppLanguage.PERSIAN) "نازک‌کاری و نما" else "Finishing & Facade"
        ToolCategoryFilter.MEP_OPENINGS -> if (language == AppLanguage.PERSIAN) "تأسیسات و بازشو" else "MEP & Openings"
        ToolCategoryFilter.COST_RISK -> if (language == AppLanguage.PERSIAN) "هزینه، دستمزد و ریسک" else "Cost, Labor & Risk"
    }

    fun allTools(strings: SakhtYarStrings, language: AppLanguage): List<ToolCatalogEntry> {
        val coreTools = listOf(
            ToolCatalogEntry(ToolType.TILE, ToolCategoryFilter.FINISHING_FACADE, strings.tileToolTitle, strings.tileToolDesc),
            ToolCatalogEntry(ToolType.PAINT, ToolCategoryFilter.FINISHING_FACADE, strings.paintToolTitle, strings.paintToolDesc),
            ToolCatalogEntry(ToolType.CONCRETE, ToolCategoryFilter.STRUCTURE_MASONRY, strings.concreteToolTitle, strings.concreteToolDesc),
            ToolCatalogEntry(ToolType.FLOORING, ToolCategoryFilter.FINISHING_FACADE, strings.flooringToolTitle, strings.flooringToolDesc),
            ToolCatalogEntry(ToolType.AREA, ToolCategoryFilter.AREA_PLANNING, strings.areaToolTitle, strings.areaToolDesc),
            ToolCatalogEntry(ToolType.COST, ToolCategoryFilter.COST_RISK, strings.costToolTitle, strings.costToolDesc),
            ToolCatalogEntry(
                ToolType.QUICK_ESTIMATE,
                ToolCategoryFilter.COST_RISK,
                strings.est.quickEstimationTitle,
                if (language == AppLanguage.PERSIAN) "برآورد سریع کل پروژه" else "Fast project budget wizard"
            ),
            ToolCatalogEntry(
                ToolType.DETAILED_ESTIMATE,
                ToolCategoryFilter.COST_RISK,
                if (language == AppLanguage.PERSIAN) "برآورد حرفه‌ای و جامع" else "Detailed Estimation",
                if (language == AppLanguage.PERSIAN) "برآورد ۱۶ فصلی پروژه" else "16-category cost breakdown"
            )
        )
        val specialtyEntries = specialtySpecs.values.map { spec ->
            ToolCatalogEntry(
                type = spec.type,
                category = spec.category,
                title = if (language == AppLanguage.PERSIAN) spec.titleFa else spec.titleEn,
                description = if (language == AppLanguage.PERSIAN) spec.descFa else spec.descEn
            )
        }
        return coreTools + specialtyEntries
    }
}
