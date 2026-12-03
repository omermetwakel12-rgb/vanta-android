package com.vanta.studio.data

import androidx.compose.runtime.Immutable
import com.vanta.studio.core.PlatePalette
import com.vanta.studio.core.PlatePalettes
import com.vanta.studio.core.Terrain

/** Bilingual copy. English is the source; Arabic is written as a parallel original, not a transliteration. */
@Immutable
data class Localized(val en: String, val ar: String) {
  fun of(language: String): String = if (language == "ar") ar else en
}

fun l(en: String, ar: String) = Localized(en, ar)

/** Wraps an LTR run (coordinates, plate numbers) in Unicode isolates so bidi text keeps its order. */
fun String.ltrIsolated(): String = "\u2066" + this + "\u2069"

@Immutable
data class Note(val title: Localized, val body: Localized)

enum class Effort { GENTLE, MODERATE, DEMANDING }

enum class Season { SPRING, SUMMER, AUTUMN, WINTER }

enum class Region(val label: Localized) {
  PATAGONIA(l("Patagonia", "باتاغونيا")),
  NORDIC(l("Nordic", "الشمال الأوروبي")),
  ARABIA(l("Arabia", "الجزيرة العربية")),
  ANDES(l("Andes", "الأنديز")),
  PACIFIC(l("Pacific", "المحيط الهادئ")),
  AFRICA(l("Africa", "إفريقيا")),
  EURASIA(l("Eurasia", "أوراسيا")),
  MEDITERRANEAN(l("Mediterranean", "المتوسط")),
  ANTARCTIC(l("Antarctic", "القارة القطبية الجنوبية")),
}

fun regionLabel(region: Region, language: String): String = region.label.of(language)

fun terrainLabel(terrain: Terrain, language: String): String = when (terrain) {
  Terrain.PEAKS -> if (language == "ar") "قمم" else "Peaks"
  Terrain.DUNES -> if (language == "ar") "كثبان" else "Dunes"
  Terrain.COAST -> if (language == "ar") "سواحل" else "Coasts"
  Terrain.FOREST -> if (language == "ar") "غابات" else "Forests"
  Terrain.ICE -> if (language == "ar") "جليد" else "Ice"
  Terrain.SALT -> if (language == "ar") "ملح" else "Salt"
  Terrain.RUINS -> if (language == "ar") "أطلال" else "Ruins"
}

fun effortLabel(effort: Effort, language: String): String = when (effort) {
  Effort.GENTLE -> if (language == "ar") "هادئ" else "Gentle"
  Effort.MODERATE -> if (language == "ar") "متوسط" else "Moderate"
  Effort.DEMANDING -> if (language == "ar") "شاقّ" else "Demanding"
}

fun seasonLabel(season: Season, language: String): String = when (season) {
  Season.SPRING -> if (language == "ar") "الربيع" else "Spring"
  Season.SUMMER -> if (language == "ar") "الصيف" else "Summer"
  Season.AUTUMN -> if (language == "ar") "الخريف" else "Autumn"
  Season.WINTER -> if (language == "ar") "الشتاء" else "Winter"
}

@Immutable
data class Discovery(
  val id: String,
  val plate: String,
  val title: Localized,
  val place: Localized,
  val country: Localized,
  val region: Region,
  val terrain: Terrain,
  val palette: PlatePalette,
  val seed: Int,
  val elevationM: Int,
  val durationDays: Int,
  val effort: Effort,
  val season: Season,
  val lat: Double,
  val lon: Double,
  val curator: String,
  val year: Int,
  val summary: Localized,
  val story: List<Localized>,
  val notes: List<Note>,
  val tags: List<String>,
  val tagsAr: List<String>,
  val featured: Boolean = false,
) {
  fun coordinateLabel(): String {
    val latHem = if (lat >= 0) "N" else "S"
    val lonHem = if (lon >= 0) "E" else "W"
    return "%.2f°%s  %.2f°%s".format(kotlin.math.abs(lat), latHem, kotlin.math.abs(lon), lonHem)
  }
}

@Immutable
data class Chapter(
  val id: String,
  val title: Localized,
  val subtitle: Localized,
  val terrains: List<Terrain>,
  val palette: PlatePalette,
  val seed: Int,
)

@Immutable
data class Filters(
  val terrains: Set<Terrain> = emptySet(),
  val regions: Set<Region> = emptySet(),
  val efforts: Set<Effort> = emptySet(),
  val seasons: Set<Season> = emptySet(),
) {
  val activeCount: Int get() = terrains.size + regions.size + efforts.size + seasons.size
  val isEmpty: Boolean get() = activeCount == 0
}

enum class SortKey { CURATED, AZ, ELEVATION, NEWEST }

object Atlas {

  val all: List<Discovery> = listOf(
    Discovery(
      id = "quiet-ice", plate = "01",
      title = l("The Quiet Ice", "الجليد الصامت"),
      place = l("Grey Glacier", "نهر غراي الجليدي"),
      country = l("Chile", "تشيلي"),
      region = Region.PATAGONIA, terrain = Terrain.ICE,
      palette = PlatePalettes.Glacier, seed = 1101,
      elevationM = 180, durationDays = 4, effort = Effort.MODERATE, season = Season.AUTUMN,
      lat = -50.95, lon = -73.18, curator = "M. Arriaga", year = 2024, featured = true,
      summary = l(
        "Four days beside a glacier that groans, folds, and lets go in colours the eye has no name for.",
        "أربعة أيام بمحاذاة نهر جليدي يئنّ وينثني ويطلق ألوانًا لا اسم لها.",
      ),
      story = listOf(
        l(
          "Grey is a misnomer. By nine the ice has already turned three shades of blue, and by dusk it holds a light that looks borrowed from another planet. You hear it before you see it: a low crack, then a long settle, like a room shifting in its sleep.",
          "الاسم «رمادي» مضلّل. في التاسعة صار الجليد ثلاث درجات من الأزرق، وعند الغسق يحمل ضوءًا كأنه مستعار من كوكب آخر. تسمعه قبل أن تراه: طقطقة خفيضة، ثم استقرار طويل، كغرفة تتقلّب في نومها.",
        ),
        l(
          "There is no trail in the usual sense. You follow the moraine, then the sound of meltwater, then a guide who reads ice the way sailors read clouds. Camp is a patch of black gravel; dinner is whatever survives the wind.",
          "لا درب هنا بالمعنى المألوف. تتبع الركام الجليدي، ثم صوت الماء الذائب، ثم دليلًا يقرأ الجليد كما يقرأ البحّارة الغيوم. المخيّم رقعة من حصى أسود، والعشاء ما ينجو من الريح.",
        ),
      ),
      notes = listOf(
        Note(
          l("On silence", "عن الصمت"),
          l("The glacier is loud and the valley is not. Leave the music at home for the first day.", "الجليد صاخب والوادي صامت. اترك الموسيقى في اليوم الأول."),
        ),
        Note(
          l("The blue hour", "الساعة الزرقاء"),
          l("Between 21:10 and 21:40 the ice turns cobalt. Guides call it dinner.", "بين ٢١:١٠ و٢١:٤٠ يتحوّل الجليد إلى الأزرق الكوبالت. يسمّيه الدليل وقت العشاء."),
        ),
        Note(
          l("What to carry", "ما تحمله"),
          l("Four layers, two pairs of gloves, one book. The wind does not negotiate.", "أربع طبقات وقفّازان وكتاب. الريح لا تفاوض."),
        ),
      ),
      tags = listOf("ice", "glacier", "blue", "patagonia", "silence", "cold"),
      tagsAr = listOf("جليد", "نهر جليدي", "أزرق", "باتاغونيا", "صمت", "برد"),
    ),
    Discovery(
      id = "wadi", plate = "02",
      title = l("Wadi of Silence", "وادي الصمت"),
      place = l("Wadi Rum", "وادي رم"),
      country = l("Jordan", "الأردن"),
      region = Region.ARABIA, terrain = Terrain.DUNES,
      palette = PlatePalettes.Ember, seed = 2202,
      elevationM = 900, durationDays = 3, effort = Effort.GENTLE, season = Season.AUTUMN,
      lat = 29.58, lon = 35.42, curator = "L. Haddad", year = 2023,
      summary = l(
        "A sandstone valley where the quiet is so complete you can hear the blood in your ears.",
        "وادٍ من الحجر الرملي يبلغ فيه الصمت حدًّا تسمع فيه دمك.",
      ),
      story = listOf(
        l(
          "The Bedouin name for this valley is longer than the map allows; it means something like the high place of the quiet. By noon the cliffs are the colour of a struck match, by four they are tea. Nothing grows tall enough to make a shadow you can hide in, so you learn to read the rock instead.",
          "اسم الوادي عند البدو أطول ممّا تسمح به الخريطة، ومعناه يقترب من «المكان العالي للصمت». عند الظهيرة لون الجرف كلون عود ثقاب مشتعل، وعند الرابعة لون الشاي. لا شيء ينمو بما يكفي ليصنع ظلًّا تختبئ فيه، فتتعلّم قراءة الحجر.",
        ),
        l(
          "You move between the walls as through a city: turning corners, finding shade, hearing a voice two hundred metres away and never seeing the speaker. At night the sand keeps the day's heat and the sky is unreasonable.",
          "تتحرّك بين الجدران كما في مدينة: تنعطف، تجد الظل، تسمع صوتًا على بعد مئتي متر ولا ترى صاحبه. في الليل يحتفظ الرمل بحرارة النهار، والسماء مبالغ فيها.",
        ),
      ),
      notes = listOf(
        Note(l("Shade map", "خريطة الظل"), l("There are eleven reliable shadows in the valley. Ask a guide; do not guess.", "في الوادي أحد عشر ظلًّا موثوقًا. اسأل دليلًا ولا تخمّن.")),
        Note(l("Tea at the arch", "الشاي عند القوس"), l("The small arch on the western side is where the tea is, and where the wind stops.", "القوس الصغير غربًا مكان الشاي، وهو أيضًا حيث تتوقف الريح.")),
        Note(l("The stars", "النجوم"), l("No moon this week. The Milky Way casts a shadow of its own.", "لا قمر هذا الأسبوع. لدرب التبّانة ظلّ.")),
      ),
      tags = listOf("desert", "sand", "jordan", "arabia", "stars", "quiet"),
      tagsAr = listOf("صحراء", "رمل", "الأردن", "العربية", "نجوم", "هدوء"),
    ),
    Discovery(
      id = "salt-mirror", plate = "03",
      title = l("Salt Mirror", "مرآة الملح"),
      place = l("Salar de Uyuni", "سالار دي أويوني"),
      country = l("Bolivia", "بوليفيا"),
      region = Region.ANDES, terrain = Terrain.SALT,
      palette = PlatePalettes.Salt, seed = 3303,
      elevationM = 3656, durationDays = 2, effort = Effort.GENTLE, season = Season.WINTER,
      lat = -20.13, lon = -67.49, curator = "R. Quispe", year = 2023,
      summary = l(
        "At dawn the sky lies down on the salt, and for an hour you walk on the seam between two worlds.",
        "عند الفجر تستلقي السماء على الملح، ولساعة تمشي على خط التماس بين عالمين.",
      ),
      story = listOf(
        l(
          "The Salar is a lake with the water removed: twelve thousand square kilometres of salt, flat to within a metre across its whole width. When a thin film of rain sits on top, the horizon disappears and so does the ground.",
          "السالار بحيرة أُزيل ماؤها: اثنا عشر ألف كيلومتر مربع من الملح، مستوية حتى حدود متر على امتدادها. وحين يستقرّ غشاء رقيق من المطر فوقها، يختفي الأفق وتختفي الأرض.",
        ),
        l(
          "People come for the mirror and leave remembering the silence. Sound does not travel here as it should; a shout is swallowed at thirty paces. Bring sunglasses, water, and nothing you mind losing to salt.",
          "يأتي الناس من أجل المرآة ويغادرون وهم يتذكّرون الصمت. الصوت لا ينتقل هنا كما ينبغي؛ تبتلع الصحراء الصرخة على بعد ثلاثين خطوة. خذ نظارة وشاءً ولا تأخذ شيئًا تخشى عليه من الملح.",
        ),
      ),
      notes = listOf(
        Note(l("The seam", "خط التماس"), l("Walk east at first light. The sun rises behind you and the mirror opens ahead.", "امشِ شرقًا مع أول الضوء. تشرق الشمس خلفك وتنفتح المرآة أمامك.")),
        Note(l("Salt on everything", "الملح في كل شيء"), l("Cameras survive. Boots do not. Rinse them the same night.", "الكاميرات تنجو. الأحذية لا. اغسلها في الليلة نفسها.")),
        Note(l("Altitude", "الارتفاع"), l("3,656 m. Arrive a day early and drink more than you think.", "٣٦٥٦ مترًا. اصل قبل يوم واشرب أكثر ممّا تظن.")),
      ),
      tags = listOf("salt", "mirror", "bolivia", "andes", "reflection", "white"),
      tagsAr = listOf("ملح", "مرآة", "بوليفيا", "الأنديز", "انعكاس", "أبيض"),
    ),
    Discovery(
      id = "long-light", plate = "04",
      title = l("The Long Light", "الضوء الطويل"),
      place = l("Lofoten", "لوفوتن"),
      country = l("Norway", "النرويج"),
      region = Region.NORDIC, terrain = Terrain.COAST,
      palette = PlatePalettes.MoonCoast, seed = 4404,
      elevationM = 20, durationDays = 5, effort = Effort.MODERATE, season = Season.WINTER,
      lat = 68.15, lon = 13.61, curator = "E. Solberg", year = 2024,
      summary = l(
        "Five days in an archipelago where, in winter, the sun never quite commits to rising.",
        "خمسة أيام في أرخبيل لا تجرؤ فيه الشمس، شتاءً، على الشروق تمامًا.",
      ),
      story = listOf(
        l(
          "The light here is not a colour but a duration. For three hours the sky holds a blue that makes the white fishing huts look lit from inside. Then it is dark, and the dark is not empty.",
          "الضوء هنا ليس لونًا بل مدة. ثلاث ساعات تحمل فيها السماء زرقة تجعل أكواخ الصيادين البيضاء تبدو مضاءة من الداخل. ثم يحلّ العتم، والعتم ليس فارغًا.",
        ),
        l(
          "You drive one road, stop when something insists, and walk to the water. Cod hangs on wooden racks like a notation. At the end of the day the sea is pewter and the mountains are cut paper.",
          "تسير على طريق واحد، تتوقف حين يلحّ شيء ما، ثم تمشي إلى الماء. سمك القدّ معلّق على حوامل خشبية كأنه تدوين موسيقي. في آخر النهار البحر بلون الرصاص والماء، والجبال ورق مقصوص.",
        ),
      ),
      notes = listOf(
        Note(l("The window", "النافذة"), l("Civil twilight runs 09:40 to 13:20. Plan the long walk inside it.", "الشفق المدني من ٩:٤٠ إلى ١٣:٢٠. خطّط للمشي الطويل داخله.")),
        Note(l("Roads", "الطرق"), l("One lane, passing places, no hurry. Headlights on all day.", "مسار واحد وأماكن تجاوز ولا عجلة. الأنوار مضاءة طوال النهار.")),
        Note(l("Warmth", "الدفء"), l("Wool, then windproof, then wool again. The wind is the only thing in a rush.", "صوف، ثم درع للريح، ثم صوف مرة أخرى. الريح هي الشيء الوحيد المستعجل هنا.")),
      ),
      tags = listOf("coast", "norway", "arctic", "blue", "fishing", "winter"),
      tagsAr = listOf("ساحل", "النرويج", "قطبي", "أزرق", "صيد", "شتاء"),
    ),
    Discovery(
      id = "stone-library", plate = "05",
      title = l("Stone Library", "مكتبة الحجر"),
      place = l("Petra", "البتراء"),
      country = l("Jordan", "الأردن"),
      region = Region.ARABIA, terrain = Terrain.RUINS,
      palette = PlatePalettes.Terra, seed = 5505,
      elevationM = 810, durationDays = 2, effort = Effort.MODERATE, season = Season.SPRING,
      lat = 30.33, lon = 35.44, curator = "L. Haddad", year = 2022,
      summary = l(
        "A city carved downward into rose-coloured rock, entered through a crack in a cliff.",
        "مدينة منقورة في الصخر الوردي، يدخلها الزائر من شقّ في جرف.",
      ),
      story = listOf(
        l(
          "You come through the Siq, a corridor eight metres wide and a hundred high, and the treasury appears as a cut in the stone rather than a building on it. The Nabataeans did not build upward here; they removed.",
          "تعبر السيق، ممرًّا عرضه ثمانية أمتار وارتفاعه مئة، فيظهر الخزنة كشقّ في الحجر لا كبناء عليه. لم يبنِ الأنباط إلى الأعلى هنا؛ بل أزالوا.",
        ),
        l(
          "Beyond the postcard the site empties out. Climb the eight hundred steps to the monastery at four in the afternoon and you may have it alone. The rock turns the colour of a peach, then of ash.",
          "خلف الصورة التذكارية يفرغ الموقع. اصعد ثمانمئة درجة إلى الدير عند الرابعة وقد يكون لك وحدك. يتحوّل الصخر إلى لون الخوخ، ثم إلى لون الرماد.",
        ),
      ),
      notes = listOf(
        Note(l("Early or late", "مبكرًا أو متأخرًا"), l("Between 11:00 and 14:00 the site belongs to the coaches. Go at opening or after three.", "بين ١١:٠٠ و١٤:٠٠ الموقع للحافلات. اذهب عند الافتتاح أو بعد الثالثة.")),
        Note(l("The steps", "الدرجات"), l("Eight hundred of them, uneven, no shade. Two litres of water minimum.", "ثمانمئة درجة غير مستوية بلا ظل. لتران من الماء على الأقل.")),
        Note(l("Rose, then grey", "وردي ثم رمادي"), l("The best light is not the famous one. Stay until the rock goes cold.", "أفضل ضوء ليس الشهير. ابقَ حتى يبرد الصخر.")),
      ),
      tags = listOf("ruins", "stone", "jordan", "nabataean", "desert", "rose"),
      tagsAr = listOf("أطلال", "حجر", "الأردن", "نبطي", "صحراء", "وردي"),
    ),
    Discovery(
      id = "cloud-cathedral", plate = "06",
      title = l("Cloud Cathedral", "كاتدرائية الغيم"),
      place = l("Monteverde", "مونتيفيردي"),
      country = l("Costa Rica", "كوستاريكا"),
      region = Region.PACIFIC, terrain = Terrain.FOREST,
      palette = PlatePalettes.Pine, seed = 6606,
      elevationM = 1450, durationDays = 3, effort = Effort.MODERATE, season = Season.SUMMER,
      lat = 10.30, lon = -84.82, curator = "A. Rojas", year = 2023,
      summary = l(
        "A forest that lives inside a cloud: moss, orchids, and a green so saturated it seems edited.",
        "غابة تعيش داخل غيمة: طحالب وأزهار بريّة وخضرة مشبعة كأنها مُحرَّرة.",
      ),
      story = listOf(
        l(
          "At 1,450 metres the cloud sits inside the trees. Water does not fall; it arrives. Everything is furred with moss, and the paths are held together by roots.",
          "على ارتفاع ١٤٥٠ مترًا تجلس الغيمة داخل الأشجار. الماء لا يسقط؛ بل يصل. كل شيء مكسوّ بالطحلب، والدروب متماسكة بجذورها.",
        ),
        l(
          "The reserve is small and quietly strict: timed entries, no drones, no playback of bird calls. You walk slowly because you must, and after an hour you notice you have stopped checking the time.",
          "المحمية صغيرة وصارمة بهدوء: دخول بمواعيد، لا طائرات مسيّرة، ولا تشغيل لأصوات الطيور. تمشي ببطء لأنك مضطر، وبعد ساعة تدرك أنك توقفت عن النظر إلى الساعة.",
        ),
      ),
      notes = listOf(
        Note(l("Timed entry", "دخول بموعد"), l("Book the 06:00 slot. The cloud is thickest before nine.", "احجز موعد السادسة. الغيمة أكثف قبل التاسعة.")),
        Note(l("Boots", "الأحذية"), l("The trail is mud with opinions. Rent rubber boots at the gate.", "الدرب وحل له رأي. استأجر أحذية مطاطية عند البوابة.")),
        Note(l("The quetzal", "الكيتزال"), l("Listen for a two-note whistle, then look up and wait. It is not a performance.", "استمع لصفير من نغمتين، ثم ارفع نظرك وانتظر. الأمر ليس عرضًا.")),
      ),
      tags = listOf("forest", "cloud", "moss", "costa rica", "green", "birds"),
      tagsAr = listOf("غابة", "غيم", "طحلب", "كوستاريكا", "أخضر", "طيور"),
    ),
    Discovery(
      id = "black-sand", plate = "07",
      title = l("Black Sand", "الرمل الأسود"),
      place = l("Reynisfjara", "رينيسفيارا"),
      country = l("Iceland", "آيسلندا"),
      region = Region.NORDIC, terrain = Terrain.COAST,
      palette = PlatePalettes.Steel, seed = 7707,
      elevationM = 5, durationDays = 1, effort = Effort.GENTLE, season = Season.WINTER,
      lat = 63.40, lon = -19.04, curator = "E. Solberg", year = 2024,
      summary = l(
        "Black pebbles, basalt columns like a church organ, and a sea that does not forgive.",
        "حصى أسود وأعمدة بازلتية كأنبوب أورغ، وبحر لا يغفر.",
      ),
      story = listOf(
        l(
          "The sand is not sand but pebbles, and the sea sorts them by size as it pleases. Behind the beach the cliff is a wall of hexagonal columns: cooled lava that cracked into geometry.",
          "الرمل ليس رملًا بل حصى، والبحر يرتّبها حسب حجمها كما يشاء. خلف الشاطئ جرف من أعمدة سداسية: حمم باردة تشقّقت إلى هندسة.",
        ),
        l(
          "The waves here are called sneaker waves for a reason: a calm minute, then a wall of water. Stay well back. The beauty is not worth the arithmetic.",
          "تسمّى الأمواج هنا «الخفيّة» لسبب: دقيقة هادئة، ثم جدار من الماء. ابقَ بعيدًا. الجمال لا يستحقّ الحساب.",
        ),
      ),
      notes = listOf(
        Note(l("Distance", "المسافة"), l("Never turn your back on the water. The safe line is the dry pebbles.", "لا تُدر ظهرك للماء أبدًا. الخط الآمن هو الحصى الجاف.")),
        Note(l("Columns", "الأعمدة"), l("The cave is at the eastern end. Check the tide, not the crowd.", "الكهف عند الطرف الشرقي. راقب المدّ لا الحشد.")),
        Note(l("Light", "الضوء"), l("Overcast is better. Black sand in direct sun is a photograph of nothing.", "الغيم أفضل. الرمل الأسود تحت الشمس المباشرة صورة للا شيء.")),
      ),
      tags = listOf("coast", "iceland", "basalt", "black", "ocean", "nordic"),
      tagsAr = listOf("ساحل", "آيسلندا", "بازلت", "أسود", "محيط", "شمال"),
    ),
    Discovery(
      id = "the-roof", plate = "08",
      title = l("The Roof", "السقف"),
      place = l("Toubkal", "توبقال"),
      country = l("Morocco", "المغرب"),
      region = Region.AFRICA, terrain = Terrain.PEAKS,
      palette = PlatePalettes.Obsidian, seed = 8808,
      elevationM = 4167, durationDays = 3, effort = Effort.DEMANDING, season = Season.SUMMER,
      lat = 31.06, lon = -7.92, curator = "Y. Benali", year = 2022,
      summary = l(
        "Three days up the highest mountain in North Africa, to a summit that looks like another planet.",
        "ثلاثة أيام إلى أعلى قمّة في شمال إفريقيا، إلى قمّة تشبه كوكبًا آخر.",
      ),
      story = listOf(
        l(
          "You start in walnut groves and end in scree, and somewhere between the two the world loses its colours. The refuge at 3,207 m serves soup at seven and lights out at eight-thirty, and nobody argues.",
          "تبدأ بين أشجار الجوز وتنتهي في الحصى، وفي مكان بينهما يفقد العالم ألوانه. الملجأ على ٣٢٠٧ أمتار يقدّم الحساء في السابعة ويطفئ الأنوار في الثامنة والنصف، ولا أحد يعترض.",
        ),
        l(
          "The last five hundred metres are loose and slow. At the top there is a metal tripod and a view that includes the Sahara on a clear day. You will not stay long; the wind decides.",
          "الخمسمئة متر الأخيرة هشّة وبطيئة. في القمّة ثلاثي قوائم معدني ومنظر يضمّ الصحراء الكبرى في يوم صافٍ. لن تبقى طويلًا؛ الريح تقرّر.",
        ),
      ),
      notes = listOf(
        Note(l("Acclimatise", "التأقلم"), l("Two nights in Imlil before the refuge. Not technical, but high.", "ليلتان في إمليل قبل الملجأ. ليست تقنية لكنها عالية.")),
        Note(l("Water", "الماء"), l("There is none above the refuge. Carry three litres for summit day.", "لا ماء فوق الملجأ. احمل ثلاثة لترات ليوم القمّة.")),
        Note(l("The descent", "الهبوط"), l("Knees, not pride. Poles help more than you think.", "رُكّب لا كبرياء. العصي تساعد أكثر ممّا تظن.")),
      ),
      tags = listOf("peaks", "mountain", "morocco", "atlas", "summit", "high"),
      tagsAr = listOf("قمم", "جبل", "المغرب", "أطلس", "قمّة", "مرتفع"),
    ),
    Discovery(
      id = "dune-45", plate = "09",
      title = l("Dune 45", "الكثيب ٤٥"),
      place = l("Sossusvlei", "سوسوسفلي"),
      country = l("Namibia", "ناميبيا"),
      region = Region.AFRICA, terrain = Terrain.DUNES,
      palette = PlatePalettes.Sand, seed = 9909,
      elevationM = 170, durationDays = 2, effort = Effort.MODERATE, season = Season.WINTER,
      lat = -24.72, lon = 15.29, curator = "K. Nangolo", year = 2023,
      summary = l(
        "A single dune at the edge of a dead pan, forty-five minutes from the gate, and worth every one.",
        "كثيب واحد عند حدّ بحيرة ميتة، على بعد خمس وأربعين دقيقة من البوابة، ويستحقّ كل دقيقة.",
      ),
      story = listOf(
        l(
          "Dune 45 is neither the tallest nor the widest. It is the one you can climb before sunrise and stand on alone, with the valley still blue below and the crest already gold.",
          "الكثيب ٤٥ ليس الأطول ولا الأعرض. لكنه الكثيب الذي تصعده قبل الشروق وتقف عليه وحدك، والوادي ما زال أزرق تحتك والقمة ذهبية.",
        ),
        l(
          "The sand is five million years old and it moves. The ridge you climb this year will be a metre east next year. Walk on the crest; the leeward face is soft and will take you down faster than you planned.",
          "الرمل عمره خمسة ملايين سنة وهو يتحرّك. الحرف الذي تصعده هذا العام سيكون بعد متر شرقًا العام القادم. امشِ على الحرف؛ الوجه المهبّب طريّ وسينزلك أسرع ممّا خطّطت.",
        ),
      ),
      notes = listOf(
        Note(l("Start at 05:15", "ابدأ ٠٥:١٥"), l("The gate opens before dawn. You want the crest before the light.", "تفتح البوابة قبل الفجر. تريد الحرف قبل الضوء.")),
        Note(l("Barefoot", "حافيًا"), l("Shoes fill. Feet do not. The sand is cold until the sun clears the ridge.", "الحذاء يمتلئ. القدم لا. الرمل بارد حتى تتجاوز الشمس الحرف.")),
        Note(l("Down", "الهبوط"), l("Run the leeward face. It is the only descent faster than the climb.", "انزل على الوجه المهبّب. الهبوط الوحيد الأسرع من الصعود.")),
      ),
      tags = listOf("desert", "dune", "namibia", "africa", "sunrise", "sand"),
      tagsAr = listOf("صحراء", "كثيب", "ناميبيا", "إفريقيا", "شروق", "رمل"),
    ),
    Discovery(
      id = "blue-hour", plate = "10",
      title = l("The Blue Hour", "الساعة الزرقاء"),
      place = l("Zhangjiajie", "تشانغجياjie"),
      country = l("China", "الصين"),
      region = Region.EURASIA, terrain = Terrain.PEAKS,
      palette = PlatePalettes.Violet, seed = 1010,
      elevationM = 1100, durationDays = 3, effort = Effort.MODERATE, season = Season.AUTUMN,
      lat = 29.32, lon = 110.43, curator = "W. Lin", year = 2024,
      summary = l(
        "Three thousand sandstone pillars in mist, a landscape that looks like a held breath.",
        "ثلاثة آلاف عمود من الحجر الرملي في الضباب، منظر كأنه نَفَس محبوس.",
      ),
      story = listOf(
        l(
          "The pillars are quartz sandstone, eroded into columns a hundred metres high. In the morning the cloud sits between them at eye level, and the peaks appear and disappear like a slow argument.",
          "الأعمدة من الحجر الرملي الكوارتزي، نحتتها الريح إلى أعمدة بارتفاع مئة متر. في الصباح تجلس الغيمة بينها على مستوى العين، فتظهر القمم وتغيب كجدال بطيء.",
        ),
        l(
          "The park is large and the crowds are concentrated in two places. Walk twenty minutes past either of them and the mountain is yours. Bring a light jacket; the mist is cold.",
          "الحديقة واسعة والحشود تتجمّع في مكانين. امشِ عشرين دقيقة بعد أيّهما وستصبح الجبال لك. خذ سترة خفيفة؛ الضباب بارد.",
        ),
      ),
      notes = listOf(
        Note(l("Mist", "الضباب"), l("April and October. Arrive before seven; by ten the cloud has lifted.", "نيسان وتشرين الأول. اصل قبل السابعة؛ عند العاشرة يرتفع الغيم.")),
        Note(l("The stairs", "الدرجات"), l("There are more than you think. Count them once, then stop counting.", "أكثر ممّا تظن. عُدّها مرة ثم توقف.")),
        Note(l("Quiet", "الهدوء"), l("The side valleys are empty. Follow the water.", "الأودية الجانبية فارغة. اتبع الماء.")),
      ),
      tags = listOf("peaks", "mist", "china", "pillars", "violet", "forest"),
      tagsAr = listOf("قمم", "ضباب", "الصين", "أعمدة", "بنفسجي", "غابة"),
    ),
    Discovery(
      id = "glass-water", plate = "11",
      title = l("Glass Water", "ماء زجاجي"),
      place = l("Calanque d’En-Vau", "كالاتك دوفو"),
      country = l("France", "فرنسا"),
      region = Region.MEDITERRANEAN, terrain = Terrain.COAST,
      palette = PlatePalettes.IceBlue, seed = 1111,
      elevationM = 40, durationDays = 1, effort = Effort.MODERATE, season = Season.SUMMER,
      lat = 43.20, lon = 5.51, curator = "C. Aubert", year = 2023,
      summary = l(
        "A limestone inlet where the water is so clear the boats look like they are floating on air.",
        "خليج من الحجر الجيري ماؤه صافٍ حتى تبدو القوارب طافية على الهواء.",
      ),
      story = listOf(
        l(
          "The calanque is a narrow fjord in the limestone coast, reached by a path that goes down for forty minutes. The water at the head is fresh enough to drink and cold enough to remember.",
          "الكالانك مضيق ضيّق في ساحل جيري، يصله درب يهبط أربعين دقيقة. الماء عند الرأس عذب بما يكفي للشرب وبارد بما يكفي للتذكّر.",
        ),
        l(
          "Swim early, before the boats arrive. At nine the light penetrates six metres and the rocks on the bottom look close enough to touch. Then the day fills up and the spell breaks, politely.",
          "اسبح مبكرًا قبل وصول القوارب. في التاسعة ينفذ الضوء ستة أمتار وتبدو صخور القاع قريبة للمس. ثم يمتلئ النهار وينكسر السحر بلطف.",
        ),
      ),
      notes = listOf(
        Note(l("Descent", "الهبوط"), l("The path is rough. Shoes with grip, not sandals.", "الدرب وعر. حذاء بنعل ماسك لا صندل.")),
        Note(l("Water", "الماء"), l("Cold, even in August. Enter slowly and stay in.", "بارد حتى في آب. ادخل ببطء وابقَ.")),
        Note(l("Boats", "القوارب"), l("Before ten the inlet is quiet. After that, a postcard with a queue.", "قبل العاشرة الخليج هادئ. بعدها بطاقة بريدية مع طابور.")),
      ),
      tags = listOf("coast", "france", "mediterranean", "swim", "limestone", "clear"),
      tagsAr = listOf("ساحل", "فرنسا", "المتوسط", "سباحة", "جيري", "صافٍ"),
    ),
    Discovery(
      id = "green-desert", plate = "12",
      title = l("The Green Desert", "الصحراء الخضراء"),
      place = l("Socotra", "سقطرى"),
      country = l("Yemen", "اليمن"),
      region = Region.ARABIA, terrain = Terrain.FOREST,
      palette = PlatePalettes.DuskRose, seed = 1212,
      elevationM = 500, durationDays = 4, effort = Effort.DEMANDING, season = Season.SPRING,
      lat = 12.50, lon = 54.00, curator = "N. Al-Saqri", year = 2022,
      summary = l(
        "An island in the Arabian Sea where trees look like umbrellas and a third of the plants exist nowhere else.",
        "جزيرة في بحر العرب تبدو أشجارها كمظلات، وثلث نباتاتها لا يوجد في مكان آخر.",
      ),
      story = listOf(
        l(
          "Socotra is dry, and the trees have solved it: the dragon's blood tree spreads a dense crown that shades its own roots. Standing under one is like standing under an idea.",
          "سقطرى جافة، والأشجار حلّت المسألة: شجرة دم الأخوين تنشر تاجًا كثيفًا يظلّل جذورها. الوقوف تحتها كالوقوف تحت فكرة.",
        ),
        l(
          "The island is large and the roads are few. You travel with a driver, a permit, and a willingness to sleep on sand. The wind is constant and the light is the colour of weak tea.",
          "الجزيرة كبيرة والطرق قليلة. تسافر مع سائق وتصريح واستعداد للنوم على الرمل. الريح دائمة والضوء بلون شاي خفيف.",
        ),
      ),
      notes = listOf(
        Note(l("Permits", "التصاريح"), l("Arrange before arrival. The island is not casual.", "رتّبها قبل الوصول. الجزيرة ليست عابرة.")),
        Note(l("The trees", "الأشجار"), l("Dixam plateau at sunrise. Do not step on the seedlings.", "هضبة ديكسام عند الشروق. لا تدس الشتلات.")),
        Note(l("Water", "الماء"), l("Carry more than the drive suggests. Nothing between villages.", "احمل أكثر ممّا يوحي الطريق. لا شيء بين القرى.")),
      ),
      tags = listOf("forest", "island", "yemen", "dragon tree", "rare", "arabia"),
      tagsAr = listOf("غابة", "جزيرة", "اليمن", "دم الأخوين", "نادر", "العربية"),
    ),
    Discovery(
      id = "white-silence", plate = "13",
      title = l("White Silence", "الصمت الأبيض"),
      place = l("Antarctic Peninsula", "شبه الجزيرة القطبية"),
      country = l("Antarctica", "القارة القطبية الجنوبية"),
      region = Region.ANTARCTIC, terrain = Terrain.ICE,
      palette = PlatePalettes.IceBlue, seed = 1313,
      elevationM = 30, durationDays = 7, effort = Effort.DEMANDING, season = Season.SUMMER,
      lat = -64.30, lon = -61.00, curator = "S. Lindqvist", year = 2025,
      summary = l(
        "Seven days on a ship, four landings, and a white that has more shades than any colour you know.",
        "سبعة أيام على سفينة، وأربع عمليات إنزال، وبياض له درجات أكثر من أي لون تعرفه.",
      ),
      story = listOf(
        l(
          "Antarctica is not empty; it is very full of one thing. The icebergs are blue where they are dense and green where they are old, and the sea is a black that reflects nothing.",
          "أنتاركتيكا ليست فارغة؛ إنها ممتلئة بشيء واحد. الجبال الجليدية زرقاء حيث تكثّفت وخضراء حيث قدمت، والبحر سواد لا يعكس شيئًا.",
        ),
        l(
          "Landings are timed, sterilised, and silent. You are a guest at a scale that does not notice you. The guides are strict because the place is fragile, and the strictness is part of the beauty.",
          "الإنزال بمواعيد وتعقيم وصمت. أنت ضيف على مقياس لا يلاحظك. الدليل صارم لأن المكان هشّ، والصرامة جزء من الجمال.",
        ),
      ),
      notes = listOf(
        Note(l("The crossing", "العبور"), l("Two days of Drake Passage. Bring what helps; it is not a failure.", "يومان في ممر دريك. خذ ما يساعد؛ ليس فشلًا.")),
        Note(l("Landings", "الإنزال"), l("Five per trip is generous. Boots are scrubbed between every one.", "خمس مرات في الرحلة كريمة. تُغسل الأحذية بين كل مرة.")),
        Note(l("Light", "الضوء"), l("At midnight in December the sun is still up. Sleep is a decision.", "في منتصف ليل كانون الأول الشمس ما زالت طالعة. النوم قرار.")),
      ),
      tags = listOf("ice", "antarctica", "ship", "white", "polar", "silence"),
      tagsAr = listOf("جليد", "أنتاركتيكا", "سفينة", "أبيض", "قطبي", "صمت"),
    ),
    Discovery(
      id = "ember-fields", plate = "14",
      title = l("Ember Fields", "حقول الجمر"),
      place = l("Cappadocia", "كابادوكيا"),
      country = l("Türkiye", "تركيا"),
      region = Region.EURASIA, terrain = Terrain.RUINS,
      palette = PlatePalettes.Ember, seed = 1414,
      elevationM = 1100, durationDays = 2, effort = Effort.GENTLE, season = Season.SPRING,
      lat = 38.64, lon = 34.83, curator = "D. Yılmaz", year = 2023,
      summary = l(
        "A valley of soft volcanic rock, hollowed into churches, dovecotes and cities you can enter.",
        "وادٍ من صخر بركاني طريّ، منقور إلى كنائس وأبراج حمام ومدن يمكن دخولها.",
      ),
      story = listOf(
        l(
          "The rock is tuff, compressed ash, soft enough to cut with a spoon and strong enough to hold a ceiling for a thousand years. People did not build here so much as subtract.",
          "الصخر رماد بركاني مضغوط، طريّ بما يكفي لقطعه بملعقة وصلب بما يكفي لحمل سقف ألف سنة. لم يبنِ الناس هنا بقدر ما أزالوا.",
        ),
        l(
          "At dawn the balloons rise and the valleys fill with a low roar. An hour later they are gone, the place is quiet again, and you can walk into a cave church with frescoes the colour of weak coffee.",
          "عند الفجر ترتفع المناطيد وتمتلئ الأودية بزئير خفيض. بعد ساعة تختفي، يعود المكان هادئًا، ويمكنك دخول كنيسة كهفية بجداريات بلون قهوة خفيفة.",
        ),
      ),
      notes = listOf(
        Note(l("Balloons", "المناطيد"), l("They launch at first light, weather permitting. Watch from the ridge; it is free.", "تنطلق مع أول الضوء إن سمح الطقس. شاهد من الحرف؛ مجانًا.")),
        Note(l("Caves", "الكهوف"), l("Bring a torch. The best churches are unmarked.", "خذ مصباحًا. أفضل الكنائس بلا لافتات.")),
        Note(l("Sunset", "الغروب"), l("Rose Valley, from the east ridge. Arrive early and stay late.", "وادي الورود من الحرف الشرقي. اصل مبكرًا وابقَ متأخرًا.")),
      ),
      tags = listOf("ruins", "cappadocia", "turkey", "caves", "balloons", "rock"),
      tagsAr = listOf("أطلال", "كابادوكيا", "تركيا", "كهوف", "مناطيد", "صخر"),
    ),
  )

  val byId: Map<String, Discovery> = all.associateBy { it.id }

  val featured: Discovery = all.first { it.featured }

  val chapters: List<Chapter> = listOf(
    Chapter(
      id = "cold-light",
      title = l("Cold Light", "الضوء البارد"),
      subtitle = l("Ice, altitude, and the blue hour", "جليد وارتفاع والساعة الزرقاء"),
      terrains = listOf(Terrain.ICE, Terrain.PEAKS),
      palette = PlatePalettes.Glacier, seed = 3101,
    ),
    Chapter(
      id = "sand-stone",
      title = l("Sand & Stone", "رمل وحجر"),
      subtitle = l("Deserts, salt and cities cut from rock", "صحارٍ وملح ومدن منقورة في الصخر"),
      terrains = listOf(Terrain.DUNES, Terrain.RUINS, Terrain.SALT),
      palette = PlatePalettes.Ember, seed = 3202,
    ),
    Chapter(
      id = "green-silence",
      title = l("Green Silence", "الصمت الأخضر"),
      subtitle = l("Cloud forest and cold coasts", "غابات الغيم والسواحل الباردة"),
      terrains = listOf(Terrain.FOREST, Terrain.COAST),
      palette = PlatePalettes.Pine, seed = 3303,
    ),
  )

  fun byChapter(chapter: Chapter): List<Discovery> = all.filter { it.terrain in chapter.terrains }

  fun related(discovery: Discovery, limit: Int = 6): List<Discovery> =
    all.filter { it.id != discovery.id }
      .sortedWith(
        compareByDescending<Discovery> { it.terrain == discovery.terrain }
          .thenByDescending { it.region == discovery.region }
          .thenBy { it.plate }
      )
      .take(limit)

  fun search(query: String, filters: Filters, sort: SortKey, language: String): List<Discovery> {
    val q = query.trim().lowercase()
    val filtered = all.filter { d ->
      (filters.terrains.isEmpty() || d.terrain in filters.terrains) &&
        (filters.regions.isEmpty() || d.region in filters.regions) &&
        (filters.efforts.isEmpty() || d.effort in filters.efforts) &&
        (filters.seasons.isEmpty() || d.season in filters.seasons) &&
        (q.isEmpty() || matches(d, q))
    }
    return when (sort) {
      SortKey.CURATED -> filtered.sortedBy { it.plate }
      SortKey.AZ -> filtered.sortedBy { it.title.of(language).lowercase() }
      SortKey.ELEVATION -> filtered.sortedByDescending { it.elevationM }
      SortKey.NEWEST -> filtered.sortedByDescending { it.year }
    }
  }

  private fun matches(d: Discovery, q: String): Boolean {
    val haystack = buildString {
      append(d.title.en).append(' ').append(d.title.ar).append(' ')
      append(d.place.en).append(' ').append(d.place.ar).append(' ')
      append(d.country.en).append(' ').append(d.country.ar).append(' ')
      append(d.summary.en).append(' ').append(d.summary.ar).append(' ')
      append(d.tags.joinToString(" ")).append(' ')
      append(d.tagsAr.joinToString(" "))
    }.lowercase()
    return q.split(" ").filter { it.isNotBlank() }.all { haystack.contains(it) }
  }

  fun suggestions(language: String): List<String> = if (language == "ar") {
    listOf("جليد", "صحراء", "ساحل", "غابة", "قمم", "ملح", "صمت")
  } else {
    listOf("ice", "desert", "coast", "forest", "peaks", "salt", "silence")
  }

  /** Three editorial notes for the home page, paired with their discovery. */
  fun fieldNotes(): List<Pair<Discovery, Note>> = listOfNotNull(
    byId["salt-mirror"]?.let { it to it.notes[0] },
    byId["quiet-ice"]?.let { it to it.notes[1] },
    byId["wadi"]?.let { it to it.notes[2] },
  )
}
