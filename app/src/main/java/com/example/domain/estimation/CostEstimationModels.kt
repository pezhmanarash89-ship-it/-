package com.example.domain.estimation

enum class QuickProjectType(val id: String, val titleFa: String, val titleEn: String, val multiplier: Double) {
    APARTMENT("apartment", "ساختمان مسکونی (آپارتمان)", "Apartment Building", 1.00),
    VILLA("villa", "ویلا", "Villa", 1.12),
    RESIDENTIAL_HOUSE("house", "خانه مسکونی ویلایی / حیاط‌دار", "Residential House", 0.96),
    COMMERCIAL("commercial", "ساختمان تجاری / اداری", "Commercial Building", 1.18);

    companion object {
        fun fromId(id: String): QuickProjectType = entries.firstOrNull { it.id == id } ?: APARTMENT
    }
}

enum class StructuralSystem(val id: String, val titleFa: String, val titleEn: String, val multiplier: Double) {
    REINFORCED_CONCRETE("concrete", "بتن آرمه", "Reinforced Concrete", 1.00),
    STEEL_STRUCTURE("steel", "اسکلت فلزی", "Steel Structure", 1.08),
    OTHER("other", "سایر (مصالح بنایی / ترکیبی)", "Other / Masonry", 0.90);

    companion object {
        fun fromId(id: String): StructuralSystem = entries.firstOrNull { it.id == id } ?: REINFORCED_CONCRETE
    }
}

enum class ConstructionQuality(val id: String, val titleFa: String, val titleEn: String, val multiplier: Double) {
    ECONOMIC("economic", "اقتصادی", "Economic", 0.80),
    STANDARD("standard", "استاندارد", "Standard", 1.00),
    PREMIUM("premium", "ممتاز", "Premium", 1.32),
    LUXURY("luxury", "لوکس", "Luxury", 1.75);

    companion object {
        fun fromId(id: String): ConstructionQuality = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

enum class ProjectCondition(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val multiplier: Double,
    val defaultContingencyPercent: Double
) {
    NEW_CONSTRUCTION("new", "ساخت جدید (نوساز)", "New Construction", 1.00, 10.0),
    RENOVATION("renovation", "بازسازی و نوسازی", "Renovation", 0.65, 15.0),
    UNFINISHED_COMPLETION("unfinished", "تکمیل ساختمان نیمه‌کاره", "Completion of Unfinished Building", 0.55, 15.0);

    companion object {
        fun fromId(id: String): ProjectCondition = entries.firstOrNull { it.id == id } ?: NEW_CONSTRUCTION
    }
}

enum class IranMeasurementUnit(val id: String, val titleFa: String, val titleEn: String) {
    SQ_METER("sqm", "متر مربع", "m²"),
    LINEAR_METER("m", "متر طول", "m"),
    CUBIC_METER("m3", "متر مکعب", "m³"),
    KILOGRAM("kg", "کیلوگرم", "kg"),
    TON("ton", "تن", "ton"),
    PIECE("pcs", "عدد", "pcs"),
    DEVICE("device", "دستگاه", "unit"),
    PERSON_DAY("person_day", "نفر-روز", "person-day"),
    PROJECT("project", "پروژه", "project"),
    LUMP_SUM_LABOR("lump_labor", "دستمزد مقطوع", "lump sum");

    companion object {
        fun fromId(id: String): IranMeasurementUnit = entries.firstOrNull { it.id == id } ?: SQ_METER
    }
}

enum class CostCategoryType(
    val id: String,
    val order: Int,
    val titleFa: String,
    val titleEn: String,
    val isIndirectOrLegal: Boolean = false
) {
    PRE_CONSTRUCTION("pre_construction", 1, "مطالعات، طراحی و مهندسی", "Pre-construction & Engineering"),
    SITE_PREPARATION("site_preparation", 2, "تجهیز و آماده‌سازی کارگاه", "Site Preparation"),
    FOUNDATION("foundation", 3, "فونداسیون و پی‌سازی", "Foundation"),
    STRUCTURAL_FRAMEWORK("structural_framework", 4, "اسکلت و سازه", "Structural Framework"),
    MASONRY_ROUGH("masonry_rough", 5, "سفت‌کاری و دیوارچینی", "Masonry & Rough Construction"),
    FACADE_ENVELOPE("facade_envelope", 6, "نما و عایق خارجی", "Facade & Exterior Envelope"),
    MECHANICAL("mechanical", 7, "تأسیسات مکانیکی", "Mechanical Installations"),
    ELECTRICAL("electrical", 8, "تأسیسات برقی", "Electrical Installations"),
    INTERIOR_FINISHING("interior_finishing", 9, "نازک‌کاری داخلی", "Interior Finishing"),
    INTERIOR_EQUIPMENT("interior_equipment", 10, "تجهیزات داخلی", "Interior Equipment"),
    SHARED_EQUIPMENT("shared_equipment", 11, "تجهیزات مشاعات ساختمان", "Shared Building Equipment"),
    EXTERNAL_WORKS("external_works", 12, "محوطه‌سازی و فضاهای بیرونی", "External Works & Common Areas"),
    LABOR_WORKFORCE("labor_workforce", 13, "دستمزد و نیروی انسانی (مجزا)", "Labor & Workforce"),
    MACHINERY_TRANSPORT("machinery_transport", 14, "ماشین‌آلات و حمل‌ونقل", "Machinery & Transportation"),
    LEGAL_ADMIN("legal_admin", 15, "هزینه‌های قانونی و اداری", "Legal & Administrative Expenses", isIndirectOrLegal = true),
    INDIRECT_OVERHEAD("indirect_overhead", 16, "هزینه‌های بالاسری و غیرمستقیم", "Additional & Indirect Costs", isIndirectOrLegal = true);

    companion object {
        fun fromId(id: String): CostCategoryType = entries.firstOrNull { it.id == id } ?: PRE_CONSTRUCTION
    }
}

data class CostCatalogTemplateItem(
    val category: CostCategoryType,
    val titleFa: String,
    val titleEn: String,
    val defaultUnit: IranMeasurementUnit,
    val applyWasteByDefault: Boolean = false,
    val structuralSubType: StructuralSystem? = null
)

object CostItemCatalog {
    val templates: List<CostCatalogTemplateItem> = listOf(
        // 1. Pre-construction and engineering
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "طراحی معماری", "Architectural Design", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "طراحی سازه", "Structural Design", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "طراحی تأسیسات مکانیکی", "Mechanical Design", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "طراحی تأسیسات برقی", "Electrical Design", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "آزمایش خاک و ژئوتکنیک", "Soil Testing", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "نقشه‌برداری و پیاده‌سازی", "Surveying", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "نظارت مهندسی", "Engineering Supervision", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.PRE_CONSTRUCTION, "سایر خدمات مهندسی", "Other Engineering Services", IranMeasurementUnit.PROJECT),

        // 2. Site preparation
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "تخریب بنای قبلی", "Demolition", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "گودبرداری و خاک‌برداری", "Excavation", IranMeasurementUnit.CUBIC_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "عملیات خاکی و تسطیح", "Earthmoving", IranMeasurementUnit.CUBIC_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "حمل خاک و نخاله", "Soil Transportation", IranMeasurementUnit.CUBIC_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "تراز و کوبیدن بستر", "Leveling", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "پایدارسازی و نیلینگ گود", "Ground Stabilization", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.SITE_PREPARATION, "زهکشی و آب‌کشی گود", "Dewatering", IranMeasurementUnit.PROJECT),

        // 3. Foundation
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "بتن مگر (نظافت)", "Lean Concrete", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "آرماتوربندی و میلگرد فونداسیون", "Foundation Reinforcement", IranMeasurementUnit.KILOGRAM, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "قالب‌بندی فونداسیون", "Foundation Formwork", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "بتن‌ریزی فونداسیون", "Foundation Concrete", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "عایق رطوبتی پی", "Foundation Waterproofing", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "زهکشی پیرامونی پی", "Foundation Drainage", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.FOUNDATION, "دستمزد اجرای فونداسیون", "Foundation Labor", IranMeasurementUnit.SQ_METER),

        // 4. Structural framework (Concrete)
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "ستون‌های بتنی", "Concrete Columns", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "تیرهای بتنی", "Concrete Beams", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "سقف و دال بتنی", "Concrete Slabs", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "میلگرد اسکلت بتنی", "Structural Reinforcement Bars", IranMeasurementUnit.KILOGRAM, applyWasteByDefault = true, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "قالب‌بندی اسکلت بتنی", "Structural Formwork", IranMeasurementUnit.SQ_METER, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "بتن آماده و پمپاژ اسکلت", "Concrete Pouring", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true, structuralSubType = StructuralSystem.REINFORCED_CONCRETE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "اجرای راه‌پله", "Staircases", IranMeasurementUnit.PIECE),

        // 4. Structural framework (Steel)
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "ستون‌های فولادی", "Steel Columns", IranMeasurementUnit.KILOGRAM, applyWasteByDefault = true, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "تیرآهن و شاه‌تیر فولادی", "Steel Beams", IranMeasurementUnit.KILOGRAM, applyWasteByDefault = true, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "اتصالات و ورق‌های تقویتی", "Steel Connections", IranMeasurementUnit.KILOGRAM, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "جوشکاری اسکلت فلزی", "Welding", IranMeasurementUnit.TON, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "پیچ و مهره پرمقاومت", "Bolts", IranMeasurementUnit.PIECE, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "ساخت کارخانه‌ای اسکلت", "Steel Fabrication", IranMeasurementUnit.TON, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "نصب اسکلت فلزی", "Steel Installation", IranMeasurementUnit.TON, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "ضدزنگ و پوشش ضدخوردگی", "Corrosion Protection", IranMeasurementUnit.SQ_METER, structuralSubType = StructuralSystem.STEEL_STRUCTURE),
        CostCatalogTemplateItem(CostCategoryType.STRUCTURAL_FRAMEWORK, "پوشش ضدحریق اسکلت", "Fire Protection", IranMeasurementUnit.SQ_METER, structuralSubType = StructuralSystem.STEEL_STRUCTURE),

        // 5. Masonry and rough construction
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "دیوارچینی پیرامونی (خارجی)", "Exterior Walls", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "تیغه‌چینی و دیوارهای داخلی", "Interior Partitions", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "آجرچینی", "Brickwork", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "بلوک‌چینی (سفالی/سیمانی/هبلکس)", "Blockwork", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "ملات ماسه‌سیمان و گچ‌وخاک", "Mortar", IranMeasurementUnit.CUBIC_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "نعل‌درگاه و وال‌پست", "Lintels & Wall Posts", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.MASONRY_ROUGH, "گچ‌وخاک و آستر اولیه", "Initial Plastering", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),

        // 6. Facade and exterior envelope
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "نمای آجری", "Brick Facade", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "نمای سنگی و اسکوپ", "Stone Facade", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "نمای سیمانی / شسته", "Cement Facade", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "عایق حرارتی و صوتی نما", "Facade Insulation", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "پنجره‌های دوجداره خارجی", "Exterior Windows", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "شیشه‌گذاری نما و پنجره", "Glass", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "درب ورودی اصلی و ضدسرقت", "Exterior Doors", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.FACADE_ENVELOPE, "ایزولاسیون و آب‌بندی نما و بام", "Envelope Waterproofing", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),

        // 7. Mechanical installations
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "لوله‌کشی آب سرد", "Cold Water Piping", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "لوله‌کشی آب گرم", "Hot Water Piping", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "لوله‌کشی فاضلاب و هواکش", "Wastewater Piping", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "لوله‌کشی گاز", "Gas Piping", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "سیستم گرمایشی (رادیاتور/از کف)", "Heating Systems", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "سیستم سرمایشی (اسپلیت/داکت/چیلر)", "Cooling Systems", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "پکیج شوفاژ دیواری یا موتورخانه", "Boiler or Package Unit", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "کانال‌کشی و تهویه مطبوع", "Ventilation", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "پمپ‌های تأسیساتی و بوستر", "Mechanical Pumps", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.MECHANICAL, "سایر تجهیزات مکانیکی", "Mechanical Equipment", IranMeasurementUnit.PROJECT),

        // 8. Electrical installations
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "لوله‌گذاری برق", "Electrical Conduits", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "سیم‌کشی داخلی", "Wiring", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "کابل‌کشی اصلی و تابلو", "Cables", IranMeasurementUnit.LINEAR_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "تابلوهای برق واحدها و مشاعات", "Distribution Panels", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "کلیدها", "Switches", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "پریزها", "Sockets", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "روشنایی و چراغ‌ها", "Lighting", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "چاه ارت و هم‌بندی", "Earthing", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "آیفون تصویری", "Intercom", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "دوربین مداربسته", "CCTV", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.ELECTRICAL, "سیستم‌های حفاظتی و دزدگیر", "Security Systems", IranMeasurementUnit.PROJECT),

        // 9. Interior finishing
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "سفیدکاری و گچ‌کاری", "Plastering", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "پوشش و آماده‌سازی دیوارها", "Wall Finishing", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "نقاشی ساختمان", "Painting", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "کاشی و سرامیک", "Ceramic Tiles", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "کف‌سازی و موزاییک", "Flooring", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "پارکت و لمینت", "Parquet", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "سنگ‌کاری داخلی و پله", "Interior Stonework", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "سقف کاذب", "False Ceilings", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "کناف و دیوار/سقف گچی", "Gypsum Board", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_FINISHING, "عایق‌کاری سرویس‌ها و آشپزخانه", "Interior Waterproofing", IranMeasurementUnit.SQ_METER, applyWasteByDefault = true),

        // 10. Interior equipment
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "کابینت آشپزخانه", "Kitchen Cabinets", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "صفحه کابینت و کانتر", "Countertops", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "شیرآلات بهداشتی", "Faucets", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "سینک ظرف‌شویی", "Sinks", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "توالت فرنگی و ایرانی", "Toilets", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "روشویی و آینه", "Washbasins", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "تجهیزات دوش و حمام", "Shower Equipment", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "درب‌های داخلی اتاق‌ها و سرویس", "Interior Doors", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.INTERIOR_EQUIPMENT, "کمد دیواری", "Built-in Wardrobes", IranMeasurementUnit.SQ_METER),

        // 11. Shared building equipment
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "آسانسور و تجهیزات چاهک", "Elevator", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "سیستم اعلام حریق", "Fire Alarm System", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "سیستم اطفای حریق و جعبه‌آتش‌نشانی", "Firefighting Equipment", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "مخازن ذخیره آب", "Water Tanks", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "پمپ آبرسانی ساختمان", "Shared Water Pumps", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "برق اضطراری / دیزل ژنراتور", "Emergency Electrical Systems", IranMeasurementUnit.DEVICE),
        CostCatalogTemplateItem(CostCategoryType.SHARED_EQUIPMENT, "کنترل تردد و جک پارکینگی", "Access Control", IranMeasurementUnit.DEVICE),

        // 12. External works and common areas
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "کف‌سازی و خط‌کشی پارکینگ", "Parking Areas", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "فضای سبز و محوطه‌سازی", "Landscaping", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "دیوارکشی حیاط و محوطه", "Garden Walls", IranMeasurementUnit.LINEAR_METER),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "درب ورودی حیاط و پارکینگ", "Entrance Gates", IranMeasurementUnit.PIECE),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "سنگ‌فرش و جدول‌گذاری محوطه", "Outdoor Paving", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "نازک‌کاری حیاط و مشاعات", "Courtyard Finishing", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.EXTERNAL_WORKS, "نورپردازی محوطه و نما", "Site Lighting", IranMeasurementUnit.PIECE),

        // 13. Labor and workforce
        CostCatalogTemplateItem(CostCategoryType.LABOR_WORKFORCE, "دستمزد کارگر و استادکار (مجزا)", "General Labor & Workforce", IranMeasurementUnit.PERSON_DAY),
        CostCatalogTemplateItem(CostCategoryType.LABOR_WORKFORCE, "پیمانکاری دستمزد سفت‌کاری", "Rough Construction Labor Contract", IranMeasurementUnit.LUMP_SUM_LABOR),
        CostCatalogTemplateItem(CostCategoryType.LABOR_WORKFORCE, "پیمانکاری دستمزد نازک‌کاری", "Finishing Labor Contract", IranMeasurementUnit.LUMP_SUM_LABOR),

        // 14. Machinery and transportation
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "اجاره جرثقیل و تاور کرین", "Cranes", IranMeasurementUnit.PERSON_DAY),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "میکسر و پمپ بتن", "Concrete Mixers", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "بالابر کارگاهی", "Hoists", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "بیل مکانیکی و لودر", "Excavators", IranMeasurementUnit.PERSON_DAY),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "سایر ماشین‌آلات کارگاهی", "Construction Machinery", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "حمل‌ونقل مصالح به کارگاه", "Material Transportation", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.MACHINERY_TRANSPORT, "بارگیری و تخلیه مصالح", "Loading & Unloading", IranMeasurementUnit.PROJECT),

        // 15. Legal and administrative expenses
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "عوارض شهرداری و تراکم", "Municipal Fees", IranMeasurementUnit.SQ_METER),
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "پروانه ساختمان و صدور جواز", "Construction Permits", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "بیمه کارگاهی و مسئولیت مدنی", "Construction Insurance", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "انشعابات آب، برق و گاز", "Utility Connections", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "هزینه‌های اداری و دفتر فنی", "Administrative Expenses", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.LEGAL_ADMIN, "حق‌الزحمه بازرسی و تأییدیه‌ها", "Inspection & Supervision Fees", IranMeasurementUnit.PROJECT),

        // 16. Additional and indirect costs
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "تجهیز و برچیدن کارگاه", "Site Setup", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "مدیریت و سرپرستی کارگاه", "Site Management", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "هزینه بالاسری پیمانکار", "Contractor Overhead", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "سود پیمانکاری / حق مدیریت پیمان", "Contractor Profit", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "هزینه‌های تأمین مالی و تسهیلات", "Financing Costs", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "ذخیره تعدیل و افزایش قیمت مصالح", "Price Escalation Allowance", IranMeasurementUnit.PROJECT),
        CostCatalogTemplateItem(CostCategoryType.INDIRECT_OVERHEAD, "ذخیره پیش‌بینی‌نشده (Contingency)", "Contingency Reserve", IranMeasurementUnit.PROJECT)
    )

    fun itemsForCategory(category: CostCategoryType): List<CostCatalogTemplateItem> =
        templates.filter { it.category == category }
}
