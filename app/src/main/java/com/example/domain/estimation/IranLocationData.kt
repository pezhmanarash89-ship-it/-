package com.example.domain.estimation

data class IranProvince(
    val nameFa: String,
    val nameEn: String,
    val cities: List<IranCity>
)

data class IranCity(
    val nameFa: String,
    val nameEn: String
)

object IranLocationData {
    val provinces: List<IranProvince> = listOf(
        IranProvince("تهران", "Tehran", listOf(
            IranCity("تهران", "Tehran"),
            IranCity("شهریار", "Shahriar"),
            IranCity("اسلامشهر", "Eslamshahr"),
            IranCity("ورامین", "Varamin"),
            IranCity("پردیس", "Pardis"),
            IranCity("دماوند", "Damavand")
        )),
        IranProvince("البرز", "Alborz", listOf(
            IranCity("کرج", "Karaj"),
            IranCity("فردیس", "Fardis"),
            IranCity("نظرآباد", "Nazarabad"),
            IranCity("هشتگرد", "Hashtgerd")
        )),
        IranProvince("اصفهان", "Isfahan", listOf(
            IranCity("اصفهان", "Isfahan"),
            IranCity("کاشان", "Kashan"),
            IranCity("خمینی‌شهر", "Khomeyni Shahr"),
            IranCity("نجف‌آباد", "Najafabad"),
            IranCity("شاهین‌شهر", "Shahin Shahr")
        )),
        IranProvince("خراسان رضوی", "Razavi Khorasan", listOf(
            IranCity("مشهد", "Mashhad"),
            IranCity("نیشابور", "Neyshabur"),
            IranCity("سبزوار", "Sabzevar"),
            IranCity("تربت حیدریه", "Torbat-e Heydarieh")
        )),
        IranProvince("فارس", "Fars", listOf(
            IranCity("شیراز", "Shiraz"),
            IranCity("مرودشت", "Marvdasht"),
            IranCity("جهرم", "Jahrom"),
            IranCity("کازرون", "Kazerun")
        )),
        IranProvince("آذربایجان شرقی", "East Azerbaijan", listOf(
            IranCity("تبریز", "Tabriz"),
            IranCity("مراغه", "Maragheh"),
            IranCity("مرند", "Marand"),
            IranCity("میانه", "Mianeh")
        )),
        IranProvince("آذربایجان غربی", "West Azerbaijan", listOf(
            IranCity("ارومیه", "Urmia"),
            IranCity("خوی", "Khoy"),
            IranCity("مهاباد", "Mahabad"),
            IranCity("بوکان", "Bukan")
        )),
        IranProvince("خوزستان", "Khuzestan", listOf(
            IranCity("اهواز", "Ahvaz"),
            IranCity("آبادان", "Abadan"),
            IranCity("دزفول", "Dezful"),
            IranCity("خرمشهر", "Khorramshahr")
        )),
        IranProvince("مازندران", "Mazandaran", listOf(
            IranCity("ساری", "Sari"),
            IranCity("بابل", "Babol"),
            IranCity("آمل", "Amol"),
            IranCity("نوشهر", "Nowshahr"),
            IranCity("رامسر", "Ramsar")
        )),
        IranProvince("گیلان", "Gilan", listOf(
            IranCity("رشت", "Rasht"),
            IranCity("بندر انزلی", "Bandar-e Anzali"),
            IranCity("لاهیجان", "Lahijan"),
            IranCity("لنگرود", "Langarud")
        )),
        IranProvince("قم", "Qom", listOf(IranCity("قم", "Qom"))),
        IranProvince("یزد", "Yazd", listOf(IranCity("یزد", "Yazd"), IranCity("میبد", "Meybod"), IranCity("اردکان", "Ardakan"))),
        IranProvince("کرمان", "Kerman", listOf(IranCity("کرمان", "Kerman"), IranCity("رفسنجان", "Rafsanjan"), IranCity("سیرجان", "Sirjan"))),
        IranProvince("هرمزگان", "Hormozgan", listOf(IranCity("بندرعباس", "Bandar Abbas"), IranCity("قشم", "Qeshm"), IranCity("کیش", "Kish"))),
        IranProvince("همدان", "Hamadan", listOf(IranCity("همدان", "Hamadan"), IranCity("ملایر", "Malayer"))),
        IranProvince("کرمانشاه", "Kermanshah", listOf(IranCity("کرمانشاه", "Kermanshah"), IranCity("اسلام‌آباد غرب", "Eslamabad-e Gharb"))),
        IranProvince("قزوین", "Qazvin", listOf(IranCity("قزوین", "Qazvin"), IranCity("تاکستان", "Takestan"))),
        IranProvince("مرکزی", "Markazi", listOf(IranCity("اراک", "Arak"), IranCity("ساوه", "Saveh"))),
        IranProvince("گلستان", "Golestan", listOf(IranCity("گرگان", "Gorgan"), IranCity("گنبد کاووس", "Gonbad-e Kavus"))),
        IranProvince("اردبیل", "Ardabil", listOf(IranCity("اردبیل", "Ardabil"), IranCity("پارس‌آباد", "Parsabad"))),
        IranProvince("بوشهر", "Bushehr", listOf(IranCity("بوشهر", "Bushehr"), IranCity("برازجان", "Borazjan"))),
        IranProvince("سمنان", "Semnan", listOf(IranCity("سمنان", "Semnan"), IranCity("شاهرود", "Shahrud"))),
        IranProvince("زنجان", "Zanjan", listOf(IranCity("زنجان", "Zanjan"), IranCity("ابهر", "Abhar"))),
        IranProvince("لرستان", "Lorestan", listOf(IranCity("خرم‌آباد", "Khorramabad"), IranCity("بروجرد", "Borujerd"))),
        IranProvince("سیستان و بلوچستان", "Sistan & Baluchestan", listOf(IranCity("زاهدان", "Zahedan"), IranCity("چابهار", "Chabahar"))),
        IranProvince("کردستان", "Kurdistan", listOf(IranCity("سنندج", "Sanandaj"), IranCity("سقز", "Saqqez"))),
        IranProvince("چهارمحال و بختیاری", "Chaharmahal & Bakhtiari", listOf(IranCity("شهرکرد", "Shahr-e Kord"), IranCity("بروجن", "Borujen"))),
        IranProvince("خراسان شمالی", "North Khorasan", listOf(IranCity("بجنورد", "Bojnord"), IranCity("شیروان", "Shirvan"))),
        IranProvince("خراسان جنوبی", "South Khorasan", listOf(IranCity("بیرجند", "Birjand"), IranCity("قاین", "Qaen"))),
        IranProvince("ایلام", "Ilam", listOf(IranCity("ایلام", "Ilam"))),
        IranProvince("کهگیلویه و بویراحمد", "Kohgiluyeh & Boyer-Ahmad", listOf(IranCity("یاسوج", "Yasuj")))
    )
}
