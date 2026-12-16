package com.example.data

data class RomeikaGlossaryItem(
    val id: String,
    val romeika: String,
    val pronunciation: String,
    val turkish: String,
    val category: String,
    val valleyNote: String
)

data class VillageOldName(
    val oldName: String,
    val currentName: String,
    val valley: String,
    val shortNote: String
)

data class HistoryTopic(
    val id: String,
    val title: String,
    val subtitle: String,
    val prompt: String
)

data class FolkStoryItem(
    val id: String,
    val title: String,
    val tag: String,
    val location: String,
    val body: String
)

data class YaylaLocation(
    val id: String,
    val name: String,
    val historicName: String,
    val elevationMeters: Int,
    val distanceFromCaykaraKm: Int,
    val bestSeason: String,
    val mapX: Float, // Normalized 0f..1f across interactive valley map
    val mapY: Float, // Normalized 0f..1f across interactive valley map
    val history: String,
    val transport: String,
    val highlights: List<String>,
    val aiPrompt: String
)

object SolakliCulturalData {

    val curatedGlossary: List<RomeikaGlossaryItem> = listOf(
        RomeikaGlossaryItem(
            id = "ti_eyens",
            romeika = "Ti eyens? / Do efeyns?",
            pronunciation = "Ti e-yens / Do e-feyns",
            turkish = "Nasılsın? Ne yapıyorsun?",
            category = "Selamlaşma",
            valleyNote = "Çaykara ve Dernekpazarı köylerinde günlük karşılaşmada en sık kullanılan sıcak hal hatır sorusudur."
        ),
        RomeikaGlossaryItem(
            id = "kala_ime",
            romeika = "Kala ime, efharisto",
            pronunciation = "Ka-la i-me, ef-ha-ris-to",
            turkish = "İyiyim, teşekkür ederim",
            category = "Selamlaşma",
            valleyNote = "Samimi sohbetlerde kısaca 'Kala ime' veya 'Kala' şeklinde söylenir."
        ),
        RomeikaGlossaryItem(
            id = "kalimera",
            romeika = "Kalimera / Kalispera",
            pronunciation = "Ka-li-me-ra / Ka-lis-pe-ra",
            turkish = "Günaydın / İyi akşamlar",
            category = "Selamlaşma",
            valleyNote = "Vadide büyüklerle selamlaşırken saygı ve samimiyet göstergesi olarak yaşatılır."
        ),
        RomeikaGlossaryItem(
            id = "neron",
            romeika = "Neron",
            pronunciation = "Ne-ron",
            turkish = "Su",
            category = "Doğa & Sofra",
            valleyNote = "Solaklı ve Haldizen'in soğuk pınar suları için 'krion neron' (soğuk su) ifadesi de kullanılır."
        ),
        RomeikaGlossaryItem(
            id = "psomin",
            romeika = "Psomin",
            pronunciation = "Pso-min",
            turkish = "Ekmek",
            category = "Doğa & Sofra",
            valleyNote = "Yörede özellikle taş fırın veya sac mısır ekmeği için sofra dilinde sık geçer."
        ),
        RomeikaGlossaryItem(
            id = "manna",
            romeika = "Manna / Kiri",
            pronunciation = "Man-na / Ki-ri",
            turkish = "Anne / Baba",
            category = "Aile",
            valleyNote = "Kadahor ve Kondu köylerinde aile büyüklerine hitapta kuşaktan kuşağa aktarılmıştır."
        ),
        RomeikaGlossaryItem(
            id = "elan",
            romeika = "Ela / Elan da",
            pronunciation = "E-la / E-lan da",
            turkish = "Gel / Gelsene",
            category = "Günlük",
            valleyNote = "Karadeniz Türkçesindeki 'da' pekiştirmesiyle birleşip sıcak bir davet ifadesine dönüşür."
        ),
        RomeikaGlossaryItem(
            id = "pez_me",
            romeika = "Pez me",
            pronunciation = "Pez me",
            turkish = "Söyle bana",
            category = "Günlük",
            valleyNote = "Sohbet açarken veya birinden haber sorarken kullanılır."
        ),
        RomeikaGlossaryItem(
            id = "puli_mu",
            romeika = "Puli mu",
            pronunciation = "Pu-li mu",
            turkish = "Kuşum, canım, yavrum",
            category = "Takılma & Sevgi",
            valleyNote = "Annelerin ve ninelerin çocukları severken söylediği en zarif Romeika sevgi sözüdür."
        ),
        RomeikaGlossaryItem(
            id = "ayde_peda",
            romeika = "Ayde peda!",
            pronunciation = "Ay-de pe-da",
            turkish = "Haydi çocuklar / delikanlılar!",
            category = "Takılma & Sevgi",
            valleyNote = "Yayla yolunda, imecede veya horon halkasında coşku vermek için sıkça duyulur."
        )
    )

    val villageOldNames: List<VillageOldName> = listOf(
        VillageOldName("Kondu", "Dernekpazarı", "Solaklı Vadisi", "Solaklı kıyısında tarihi yerleşim ve pazar merkezi."),
        VillageOldName("Kadahor", "Çaykara", "Solaklı Vadisi", "Haldizen ve Solaklı kollarının buluştuğu vadi kalbi."),
        VillageOldName("Şerah", "Uzungöl", "Haldizen Vadisi", "Heyelan gölü ve asırlık yayla kültürüyle ünlü köy."),
        VillageOldName("Haldizen", "Demirkapı", "Haldizen Vadisi", "Yüksek alp gölleri ve kaşkar zirvelerine açılan geçit."),
        VillageOldName("Holaysa", "Yeşilalan / Baltacılı", "Solaklı Vadisi", "Kadim ilim ve hafızlık geleneğiyle tanınan yerleşim."),
        VillageOldName("Paçan", "Maraşlı", "Solaklı Vadisi", "Çaykara'nın köklü, dik yamaçlara kurulu tarihi köyü."),
        VillageOldName("Zeno", "Akköse", "Dernekpazarı", "Kondu üst yamaçlarında eski taş mimarisiyle bilinir."),
        VillageOldName("Çufaruksa", "Uğurlu", "Of / Solaklı", "Solaklı vadisinin denize yakın bereketli yerleşimi.")
    )

    val popularHistoryTopics: List<HistoryTopic> = listOf(
        HistoryTopic(
            id = "kondu",
            title = "Dernekpazarı (Kondu)",
            subtitle = "Tarihi pazar ve vadi geçmişi",
            prompt = "Dernekpazarı'nın (eski adıyla Kondu) tarihi geçmişini, adının kökenini, köylerini ve Solaklı vadisindeki kültürel önemini detaylıca anlat."
        ),
        HistoryTopic(
            id = "kadahor",
            title = "Çaykara (Kadahor)",
            subtitle = "Vadinin kalbi & köklü geçmiş",
            prompt = "Çaykara'nın (Kadahor) tarihini, Osmanlı ve Cumhuriyet dönemi gelişimini, eğitim ve gurbet kültürünü detaylıca anlat."
        ),
        HistoryTopic(
            id = "of_solakli",
            title = "Of (Ophis) & Solaklı",
            subtitle = "Denizden dağa uzanan medeniyet",
            prompt = "Of ilçesinin ve Solaklı Vadisi'nin tarihi yapısını, Solaklı Deresi boyunca şekillenen yaşamı ve medrese/ilim geleneğini anlat."
        ),
        HistoryTopic(
            id = "haldizen",
            title = "Haldizen & Şerah Yaylaları",
            subtitle = "Yüksek göller ve yayla kültürü",
            prompt = "Haldizen (Demirkapı), Şerah (Uzungöl) ve çevre yaylalarının tarihini, eski yayla göçü geleneklerini ve yazlık yaşam tarzını anlat."
        ),
        HistoryTopic(
            id = "eski_isimler",
            title = "Köylerin Eski İsimleri",
            subtitle = "Holaysa, Paçan, Zeno, Holo...",
            prompt = "Dernekpazarı, Çaykara ve Of'taki köylerin eski isimlerini (Kondu, Kadahor, Şerah, Haldizen, Holaysa, Paçan, Zeno, Holo, Ogene vb.) ve bunların kültürel hafızadaki yerini anlat."
        ),
        HistoryTopic(
            id = "yasam_tarzi",
            title = "Serender & Eski Yaşam",
            subtitle = "İmece, taş evler ve yaylacılık",
            prompt = "Solaklı ve Haldizen vadisinde eski günlük yaşam tarzını, serender mimarisini, mısır tarımını, hayvancılığı ve komşuluk/imece kültürünü anlat."
        )
    )

    val curatedStories: List<FolkStoryItem> = listOf(
        FolkStoryItem(
            id = "sis_yayla",
            title = "Haldizen Sisi ve Çıngırak Sesi",
            tag = "Yayla Anısı",
            location = "Haldizen Yaylası",
            body = "Eskiden Haldizen'e temmuz ortasında birden duman çöktüğünde göz gözü görmezmiş. Yaylaya yeni çıkan bir genç yolunu şaşırıp 'Eyvah kayboldum!' diye bağırırken yaşlı bir nene seslenmiş: 'Evladım telaş etme, kulağını çan sesine ver; bu dağlarda inekler yolu bizden iyi bilir!' Gerçekten de sürünün çıngırağını takip eden genç, on dakika sonra sobası tüten yayla obasına varmış."
        ),
        FolkStoryItem(
            id = "solakli_kopru",
            title = "Kondu Pazarında Pazarlık",
            tag = "Karadeniz Mizahı",
            location = "Dernekpazarı (Kondu)",
            body = "Pazar günü Kondu'da iki eski dost taze yayla tereyağı için pazarlığa tutuşmuş. Alıcı 'Uşağum bu yağ biraz pahalı değil mi?' deyince satıcı gülümsemiş: 'Hemşerim sen yağa değil, ineğin Haldizen yokuşunda yaktığı nefese para veriyorsun; düz ovada otlayan inekle bizim dağ ineği bir olur mu?' Pazarda herkes kahkahayı basmış, sonunda iki kilo yağ yanında bir tas ayran ikramıyla alınmış."
        ),
        FolkStoryItem(
            id = "kemençe_horon",
            title = "Yağmur Altında Durmayan Horon",
            tag = "Kültür Hikayesi",
            location = "Sultan Murat Şenliği",
            body = "Sultan Murat'ta Vartevor şenliği vakti gökyüzü aniden açılıp ince bir Karadeniz yağmuru başlamış. Şemsiyesini açmaya yeltenen misafire kemençeci göz kırpmış: 'Karadeniz'de yağmurdan kaçan horondan da kaçar, ıslanmayan yaylanın tadını bilemez!' O gün yağmur dinene kadar halka bir kez bile bozulmamış."
        )
    )

    val yaylaLocations: List<YaylaLocation> = listOf(
        YaylaLocation(
            id = "serah",
            name = "Şerah (Uzungöl)",
            historicName = "Şerah",
            elevationMeters = 1090,
            distanceFromCaykaraKm = 19,
            bestSeason = "Mayıs – Ekim",
            mapX = 0.44f,
            mapY = 0.44f,
            history = "Haldizen Deresi yatağına inen dev heyelanın vadiyi kapatmasıyla oluşan göl çevresinde kurulan Şerah, yüzyıllardır Haldizen ve çevre yaylalara açılan ana kapıdır. Eski ahşap evleri ve cami mimarisiyle vadinin simgesidir.",
            transport = "Of – Çaykara asfalt yolundan Solaklı Vadisi boyunca güneye ilerleyerek Çaykara merkezden 19 km (yaklaşık 25 dk) düz ve bakımlı asfalt yolla ulaşılır. Yıl boyu minibüs ve özel araçla erişim rahattır.",
            highlights = listOf("Heyelan gölü yürüyüş parkuru", "Tarihi Şerah yerleşimi", "Yayla rotalarının başlangıç noktası"),
            aiPrompt = "Şerah (Uzungöl) bölgesinin tarihi, eski köy yaşamı, ulaşım detayları ve görülmesi gereken yerleri hakkında kapsamlı bilgi ver."
        ),
        YaylaLocation(
            id = "haldizen",
            name = "Haldizen (Demirkapı)",
            historicName = "Haldizen",
            elevationMeters = 2250,
            distanceFromCaykaraKm = 35,
            bestSeason = "Haziran – Eylül",
            mapX = 0.72f,
            mapY = 0.25f,
            history = "Haldizen Vadisi'nin en yüksek yerleşimlerinden olan Demirkapı, Soğanlı Dağları eteklerinde asırlardır küçükbaş ve büyükbaş yaylacılığın kalbidir. Yukarısındaki Balıklıgöl, Aygır Gölü ve Yedigöller bölgenin buzul mirasıdır.",
            transport = "Uzungöl'den Haldizen Deresi'ni takip ederek yaklaşık 16 km (40–45 dk) yukarı çıkılır. Demirkapı köyüne kadar yol büyük ölçüde beton/asfalt olup, üst buzul göllerine doğru yüksek araç veya yürüyüş önerilir.",
            highlights = listOf("Balıklıgöl ve Aygır Buzul Gölü", "3.000m+ Soğanlı zirve manzarası", "Geleneksel taş-ahşap yayla evleri"),
            aiPrompt = "Haldizen (Demirkapı) Yaylası ve Yedigöller'in tarihi, doğal yapısı ve ulaşım koşulları hakkında detaylı bilgi ver."
        ),
        YaylaLocation(
            id = "sultan_murat",
            name = "Sultan Murat Yaylası",
            historicName = "Sultan Murat",
            elevationMeters = 2200,
            distanceFromCaykaraKm = 25,
            bestSeason = "Haziran – Eylül",
            mapX = 0.24f,
            mapY = 0.22f,
            history = "Adını 1635 yılında İran seferinden dönerken burada konaklayıp cuma namazı kılan IV. Murat'tan alır. Ayrıca 1916'da I. Dünya Savaşı Kafkas Cephesi'nde savunma yapan kahraman askerlerin şehitliğini barındırır. Her yaz Vartevor şenliklerine ev sahipliği yapar.",
            transport = "Çaykara merkezden Ataköy yönüne ayrılarak 25 km (yaklaşık 40 dk) tırmanan asfalt/beton yayla yolundan ulaşılır. Yaz aylarında Çaykara'dan düzenli ulaşım imkanı vardır.",
            highlights = listOf("1916 Şehitliği ve tarihi siperler", "Vartevor ve 20 Ağustos şenlikleri", "Geniş alp çayırları ve bulut denizi"),
            aiPrompt = "Sultan Murat Yaylası'nın IV. Murat dönemi, 1916 şehitliği, Vartevor şenlikleri ve ulaşım bilgilerini anlat."
        ),
        YaylaLocation(
            id = "garester",
            name = "Garester (Karaster)",
            historicName = "Garester",
            elevationMeters = 2300,
            distanceFromCaykaraKm = 29,
            bestSeason = "Haziran – Eylül",
            mapX = 0.56f,
            mapY = 0.62f,
            history = "Uzungöl'ü kuş bakışı gören en meşhur yüksek yaylalardan biridir. Yüzyıllardır Şerah ve çevre köylerin yaz aylarında hayvanlarını otlattığı, sade ve huzurlu yayla kültürünü koruyan bir obadır.",
            transport = "Uzungöl merkezden dik virajlı yayla yolundan yaklaşık 10–12 km (30–35 dk) çıkılarak ulaşılır. Yolun son kısımlarında yer yer stabilize bölümler bulunur; dikkatli sürüş önerilir.",
            highlights = listOf("Uzungöl'ü tepeden gören eşsiz panorama", "Bulut üstü gün doğumu", "Doğal yayla tereyağı ve süt ürünleri"),
            aiPrompt = "Garester (Karaster) Yaylası'nın tarihçesi, Uzungöl manzarası ve ulaşım detayları hakkında bilgi ver."
        ),
        YaylaLocation(
            id = "sekersu",
            name = "Şekersu (Sakarsu)",
            historicName = "Şekersu",
            elevationMeters = 2350,
            distanceFromCaykaraKm = 42,
            bestSeason = "Temmuz – Eylül",
            mapX = 0.80f,
            mapY = 0.54f,
            history = "Tarihi Bayburt – Trabzon kervan geçiş güzergahları üzerinde yer alan Şekersu, şifalı doğal maden suyu kaynağı ve yüksek dağ çayırlarıyla bölge halkının gözde yazlık yaylasıdır.",
            transport = "Uzungöl – Demirkapı (Haldizen) ayrımından devam ederek yaklaşık 23 km (50–60 dk) dağ yolundan ulaşılır. Yüksek rakım nedeniyle haziran başlarında kar kalıntılarına rastlanabilir.",
            highlights = listOf("Doğal şifalı maden suyu pınarı", "Eski kervan geçitleri", "Sakin ve bakir yüksek yayla atmosferi"),
            aiPrompt = "Şekersu (Sakarsu) Yaylası'nın tarihi, doğal maden suyu ve ulaşım güzergahı hakkında detaylı bilgi ver."
        ),
        YaylaLocation(
            id = "multat",
            name = "Multat (Yaylaönü)",
            historicName = "Multat",
            elevationMeters = 2150,
            distanceFromCaykaraKm = 32,
            bestSeason = "Haziran – Eylül",
            mapX = 0.62f,
            mapY = 0.38f,
            history = "Uzungöl ile Haldizen arasındaki yüksek sırtlarda kurulu Multat, geleneksel ahşap yayla evlerinin en güzel örneklerini ve komşuluk dayanışmasını yaşatan kadim bir yayladır.",
            transport = "Uzungöl üzerinden Haldizen yoluna girilip Multat ayrımından 13 km (35 dk) tırmanılarak ulaşılır. Yaz mevsiminde binek araçlarla çıkılabilir.",
            highlights = listOf("Geleneksel ahşap yayla mimarisi", "Haldizen vadisine panoramik bakış", "Komar ve yayla çiçekleri"),
            aiPrompt = "Multat (Yaylaönü) Yaylası'nın geleneksel yaşamı, tarihi ve ulaşım bilgileri hakkında bilgi ver."
        ),
        YaylaLocation(
            id = "limonsuyu",
            name = "Limonsuyu Yaylası",
            historicName = "Limonsuyu",
            elevationMeters = 2350,
            distanceFromCaykaraKm = 33,
            bestSeason = "Haziran – Eylül",
            mapX = 0.16f,
            mapY = 0.42f,
            history = "Sultan Murat Yaylası'nın hemen ötesinde, soğuk ve tatlı kaynak sularıyla ünlü Limonsuyu, Çaykara ve Dernekpazarı köylerinin ortak yayla hatıralarını taşıyan dingin bir yüksek düzlüktür.",
            transport = "Sultan Murat Yaylası'ndan batı yönüne 8 km (15–20 dk) devam ederek stabilize/beton karışımı yayla yolundan kolayca ulaşılır.",
            highlights = listOf("Buz gibi doğal kaynak suları", "Sultan Murat'tan yürüyüş rotası", "Endemik yüksek dağ florası"),
            aiPrompt = "Limonsuyu Yaylası'nın tarihi, doğası ve Sultan Murat üzerinden ulaşımı hakkında bilgi ver."
        )
    )
}
