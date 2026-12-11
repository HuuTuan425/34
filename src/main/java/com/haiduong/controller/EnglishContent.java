package com.haiduong.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Nội dung tiếng Anh cho các trang /en/...: 12 huyện (kèm lịch sử – văn hoá), nhân vật, các mốc lịch sử.
 * Dịch từ nội dung tiếng Việt của website; khi sửa nội dung tiếng Việt quan trọng, nên sửa cả ở đây.
 */
public final class EnglishContent {

    private EnglishContent() {
    }

    public record Section(String title, String body) {}

    public record DistrictEn(String slug, String name, String type, String summary, String history, List<Section> culture) {}

    public record PersonEn(String viName, String name, String years, String hometown, String title, String bio) {}

    public record EventEn(String period, String title, String text) {}

    private static Section s(String title, String body) {
        return new Section(title, body);
    }

    public static final List<DistrictEn> DISTRICTS = List.of(
            new DistrictEn("tp-hai-duong", "Hải Dương City", "City",
                    "The old “Thành Đông” (Eastern Citadel), the political, economic and cultural centre of the province, on the Thái Bình and Sặt rivers.",
                    "In 1804 the seat of Hải Dương was moved here from Mao Điền and a citadel was built, giving rise to the town known as Thành Đông. "
                            + "It became a provincial town under French rule, was the capital of Hải Hưng province from 1968 to 1996, "
                            + "became a city in 1997 and a first-class urban area in 2019.",
                    List.of(
                            s("Historical background", "The citadel built in 1804 on the Thái Bình river turned the area into the urban centre of the Eastern Land – “the citadel east” of the royal capital Thăng Long."),
                            s("Town and markets", "Lying where river routes and roads meet, Thành Đông soon became a busy trading town; old markets such as Chợ Con and Chợ Hội and the streets around the citadel recall that past."),
                            s("Sượt temple and communal house", "The Sượt temple and communal house in Thanh Bình ward honour Great King Vũ Hựu. Their festival (around the 10th–12th of the third lunar month), famous for the martial “tiger fight” game, was listed as National Intangible Cultural Heritage in 2020."),
                            s("Food", "Mung bean cake (bánh đậu xanh) is the souvenir most associated with the name Hải Dương."),
                            s("Cultural life", "As the provincial capital it has the provincial theatre, museum and library, and Thống Nhất Square where major celebrations take place."))),
            new DistrictEn("chi-linh", "Chí Linh City", "City",
                    "A “land of talented people” in the north of the province, home to the Côn Sơn – Kiếp Bạc – Phượng Sơn relic complex.",
                    "Chí Linh was the Vạn Kiếp base of the Trần dynasty, where Grand Prince Hưng Đạo trained his troops and was laid to rest. "
                            + "Côn Sơn is linked with the Trúc Lâm Zen school (Huyền Quang) and with Nguyễn Trãi; Phượng Hoàng mountain is where the teacher Chu Văn An lived in retirement. "
                            + "It became a town in 2010 and a city in 2019.",
                    List.of(
                            s("Historical background", "Vạn Kiếp was a key base of the Trần dynasty during the 13th-century wars against the Mongol–Yuan invasions; Trần Hưng Đạo gathered his forces here and spent his last years at Vạn Kiếp."),
                            s("Centre of Trúc Lâm Buddhism", "Côn Sơn and Thanh Mai pagodas were major centres of the Trúc Lâm Zen school. Huyền Quang, the school's third patriarch, led Côn Sơn pagoda and passed away there."),
                            s("Nguyễn Trãi and Côn Sơn", "Côn Sơn was the home of Nguyễn Trãi's maternal grandfather Trần Nguyên Đán. Nguyễn Trãi lived here in retirement and wrote the famous “Song of Côn Sơn”."),
                            s("Chu Văn An", "After his petition to execute seven corrupt officials was rejected, the teacher Chu Văn An resigned and taught on Phượng Hoàng mountain, where his temple now stands."),
                            s("World heritage", "In 2025 the Yên Tử – Vĩnh Nghiêm – Côn Sơn, Kiếp Bạc complex of monuments and landscapes was inscribed as a UNESCO World Heritage site."),
                            s("Festivals", "The Côn Sơn spring festival (first lunar month) and the Kiếp Bạc autumn festival (eighth lunar month, on Trần Hưng Đạo's death anniversary) draw visitors from all over the country."))),
            new DistrictEn("kinh-mon", "Kinh Môn Town", "Town",
                    "A limestone area in the north-east with caves, old temples and pagodas, and a long-established cement industry.",
                    "Kinh Môn has been the name of a prefecture and district since the Lê dynasty. From 1979 to 1996 it was merged with Kim Thành as Kim Môn district; "
                            + "it was re-established in 1996 and became a town in 2019 (effective 2020).",
                    List.of(
                            s("Historical background", "An ancient land on the Kinh Thầy, Kinh Môn and Đá Vách rivers – an important waterway linking the delta with the coast of Hải Phòng and Quảng Ninh."),
                            s("Kính Chủ cave", "In Dương Nham mountain, praised as the “sixth cave of the Southern sky”. Its walls bear many poems and inscriptions carved in stone, including verses by the scholar Phạm Sư Mạnh, a native of the area."),
                            s("Cao temple on An Phụ mountain", "The temple on the summit honours An Sinh Vương Trần Liễu, father of Trần Hưng Đạo. The main festival falls on the 1st day of the fourth lunar month."),
                            s("Nhẫm Dương pagoda", "An old pagoda in the limestone hills of Duy Tân, associated with the Tào Động Zen school; the caves around it contain many archaeological traces."),
                            s("Local produce", "The riverside fields are known for Kinh Môn shallots and garlic."))),
            new DistrictEn("binh-giang", "Bình Giang District", "District",
                    "A land of scholars, famous for Mộ Trạch “village of doctors” and the silversmith village of Châu Khê.",
                    "Formerly Đường An district, Bình Giang produced many laureates of the royal examinations. "
                            + "From 1979 to 1996 it was merged with Cẩm Giàng as Cẩm Bình district and re-established in 1996.",
                    List.of(
                            s("Land of scholars", "Mộ Trạch village produced dozens of doctoral laureates under the old examination system and is known as the “doctor factory of the Eastern Land”."),
                            s("Notable people", "Mathematician Vũ Hữu (Mộ Trạch) and scholar Phạm Đình Hổ, author of “Vũ trung tùy bút” (Đan Loan village)."),
                            s("Châu Khê silversmiths", "Châu Khê village is famous for casting and engraving silver and honours its founder Lưu Xuân Tín. Its craftsmen settled in Thăng Long and helped create today's Hàng Bạc (Silver) street in Hà Nội."),
                            s("Cậy pottery", "Cậy village (Long Xuyên) has a long folk-pottery tradition making household and worship ware."),
                            s("Old village", "Mộ Trạch still keeps brick lanes, village wells, clan halls and steles recording its laureates."))),
            new DistrictEn("cam-giang", "Cẩm Giàng District", "District",
                    "Home of Tuệ Tĩnh, founder of Vietnamese traditional medicine, the Mao Điền Temple of Literature and the Đông Giao wood-carving village.",
                    "Before 1804 the seat of Hải Dương was at Mao Điền in Cẩm Giàng, where the regional examinations were held. "
                            + "From 1979 to 1996 it was merged with Bình Giang as Cẩm Bình district and re-established in 1996.",
                    List.of(
                            s("Mao Điền Temple of Literature", "It honours Confucius, Chu Văn An and the scholars of the Eastern Land and is a special national relic. Students come here at the start of the year and before exams to pray and ask for calligraphy."),
                            s("Tuệ Tĩnh", "The 14th-century physician Tuệ Tĩnh, from Nghĩa Phú village, taught that “Southern medicines cure Southern people”. Đền Bia temple honours him."),
                            s("Đông Giao wood carving", "Đông Giao village (Lương Điền) is known for wood carving and fine furniture found in temples and buildings across the country."),
                            s("Local produce", "Cẩm Giàng carrots and Phú Lộc rice wine."))),
            new DistrictEn("gia-loc", "Gia Lộc District", "District",
                    "A vegetable-growing area, home of the Trần-dynasty general Yết Kiêu and the leader Lê Thanh Nghị.",
                    "One of the old districts of Hải Dương. From 1979 to 1996 it was merged with Tứ Kỳ as Tứ Lộc district; some northern communes later joined Hải Dương city.",
                    List.of(
                            s("Home of Yết Kiêu", "Yết Kiêu, a retainer of Trần Hưng Đạo famed for swimming under enemy boats and sinking them, came from Hạ Bì. Quát temple honours him with an autumn festival in the eighth lunar month."),
                            s("Woodblock carving", "Liễu Tràng and Hồng Lục villages were the cradle of woodblock carving for printing books; most block carvers of the old capital came from here."),
                            s("Relics", "Đươi temple is a national historical relic (1991); many village halls and pagodas keep fine traditional timber architecture."),
                            s("Vegetables and crafts", "Gia Lộc is known for vegetables and winter crops; Tam Lâm village makes leather shoes."))),
            new DistrictEn("kim-thanh", "Kim Thành District", "District",
                    "The eastern gateway bordering Hải Phòng, crossed by National Road 5 and home to several industrial parks.",
                    "From 1979 to 1996 Kim Thành was merged with Kinh Môn as Kim Môn district and re-established in 1996. "
                            + "Its location on the Hà Nội – Hải Phòng corridor has driven rapid growth in industry and services.",
                    List.of(
                            s("Riverside land", "Kim Thành lies between the Rạng, Kinh Môn and Lai Vu rivers, a fertile alluvial area in the east of the province."),
                            s("Relics", "National relics include Muống pagoda, the Dưỡng Thái communal house and pagoda with Cảnh Linh pagoda, Kiên Lao communal house, the Lương Xá communal-house cluster with lotus-pedestal towers, and Linh Quang pagoda."),
                            s("Village festivals", "Muống pagoda holds its festival in the third lunar month; Dưỡng Thái has a village festival with traditional processions; villages such as Kim Lộc hold spring festivals in the first lunar month."),
                            s("Local produce", "Besides rice, Kim Thành grows fruit and is known for early-season lychees."))),
            new DistrictEn("nam-sach", "Nam Sách District", "District",
                    "Home of Mạc Đĩnh Chi, “top laureate of two countries”, and of the famous Chu Đậu ceramics.",
                    "The name dates back to the Trần dynasty (Nam Sách circuit). From 1979 to 1996 it was merged with Thanh Hà as Nam Thanh district; some southern communes later joined Hải Dương city.",
                    List.of(
                            s("Top laureate of two countries", "Mạc Đĩnh Chi from Lũng Động village came first in the royal examination of 1304 and became famous for his wit on a mission to the Yuan court."),
                            s("Chu Đậu ceramics", "Chu Đậu village was a major producer of blue-and-white ceramics in the 14th–17th centuries. A vase in the Topkapı Palace Museum (Istanbul) bears the name of the potter Bùi Thị Hý and the year 1450; many Chu Đậu pieces were recovered from a shipwreck off Cù Lao Chàm. The craft was revived at the end of the 20th century."),
                            s("Village culture", "Many old communal houses and pagodas and spring village festivals are kept alive in the riverside communes."))),
            new DistrictEn("ninh-giang", "Ninh Giang District", "District",
                    "The southernmost district on the Luộc river, home of Khúc Thừa Dụ and of the famous bánh gai cake.",
                    "Part of ancient Hồng Châu, where the Khúc family rose to power. From 1979 to 1996 it was merged with Thanh Miện as Ninh Thanh district and re-established in 1996.",
                    List.of(
                            s("Home of the Khúc family", "Khúc Thừa Dụ took power in 905 as Tang China weakened, opening the period of Vietnamese self-rule. His temple is in Kiến Quốc commune."),
                            s("Tranh temple", "The temple on the Luộc river honours Lord Tuần Tranh and is one of the best-known temples of Mother Goddess worship in the northern delta. Its festival is listed as National Intangible Cultural Heritage."),
                            s("Trịnh Xuyên communal house", "Its traditional festival in the second lunar month is also listed as National Intangible Cultural Heritage."),
                            s("Hồng Phong water puppetry", "One of the traditional water-puppet troupes of Hải Dương, performing on the village pond during festivals."),
                            s("Bánh gai", "A cake made with ramie leaves and glutinous rice, filled with mung beans, coconut and pork fat – a favourite souvenir."))),
            new DistrictEn("thanh-ha", "Thanh Hà District", "District",
                    "A fertile riverside area, home of the nationally famous Thanh Hà lychee.",
                    "Thanh Hà has long been a fruit-growing area and is where lychee was first grown in northern Vietnam (the “ancestor lychee tree” in Thanh Sơn). "
                            + "From 1979 to 1996 it was merged with Nam Sách as Nam Thanh district and re-established in 1996.",
                    List.of(
                            s("Alluvial land", "Lying between the Thái Bình, Rạng and Văn Úc rivers, Thanh Hà's alluvial soil makes it a long-standing orchard area."),
                            s("The ancestor lychee tree", "The ancestor tree in Thanh Sơn is regarded as the first thiều lychee tree of the area, planted in the 19th century; Thanh Hà lychee now has a protected geographical indication."),
                            s("Thanh Hải water puppetry", "A long-standing folk water-puppet troupe that still performs traditional plays at festivals and Tết."),
                            s("Orchard tourism", "In lychee season (May–June) visitors come to tour the orchards and buy fruit straight from the trees."))),
            new DistrictEn("thanh-mien", "Thanh Miện District", "District",
                    "A rural area in the south-west, known for the Chi Lăng Nam stork island.",
                    "Thanh Miện is the home of Nguyễn Lương Bằng. From 1979 to 1996 it was merged with Ninh Giang as Ninh Thanh district and re-established in 1996.",
                    List.of(
                            s("Rural heartland", "A low-lying delta area bordering Hưng Yên and Thái Bình, with traditional rice farming and husbandry."),
                            s("Gia Cốc shrine and pagoda", "The relic in Tứ Cường commune honours Grand Tutor Lê Trung Hoa of the Lý dynasty as village guardian; it became a national relic in 1993. Its festival is held around the 10th of the third lunar month."),
                            s("Village halls and pagodas", "Ranked relics include Vô Hối and Phí Xá communal houses and pagodas; the Thủ Pháp festival features a palanquin procession for the mountain god Tản Viên."),
                            s("Craft villages", "Rice-paper making (Hội Yên, Đào Lâm, Tào Khê), bamboo weaving (Đan Giáp), embroidery and crochet (La Ngoại) and rope making (Nại Trì)."),
                            s("Nguyễn Lương Bằng", "The veteran revolutionary Nguyễn Lương Bằng (1904–1979), former Vice President, was born here."),
                            s("Chi Lăng Nam stork island", "An island in a lake that is home to tens of thousands of storks, herons and other water birds."))),
            new DistrictEn("tu-ky", "Tứ Kỳ District", "District",
                    "A riverside district on the Thái Bình river, famous for rươi (ragworm) and rươi omelette.",
                    "Tứ Kỳ dates from the Lê dynasty. From 1979 to 1996 it was merged with Gia Lộc as Tứ Lộc district; some northern communes later joined Hải Dương city.",
                    List.of(
                            s("Ancient riverside land", "Between the Thái Bình and Luộc rivers. The Hữu Chung bronze drum found in Hà Thanh commune, about 2,100–2,300 years old, shows how early people settled here."),
                            s("Rươi season", "Rươi appear with the tides around the ninth and tenth lunar months. Rươi omelette, braised rươi and rươi sauce are the district's specialities; organic rice is now farmed together with rươi and crabs."),
                            s("Clay firecracker festival", "The clay firecracker festival in Minh Đức takes place in the third lunar month with rituals praying for thunder and rain."),
                            s("Pagodas and communal houses", "Ranked relics include Sùng Khánh, Khánh Vân and An Quý pagodas and An Nhân, Thượng Sơn and Quan Lộc communal houses."),
                            s("Craft villages", "Eleven recognised craft villages, including Kiêm Tân blacksmiths and Xuân Nẻo embroidery, as well as sedge mats, rattan and bamboo weaving and carpentry."))));

    public static Optional<DistrictEn> district(String slug) {
        return DISTRICTS.stream().filter(d -> d.slug().equals(slug)).findFirst();
    }

    public static final List<PersonEn> PEOPLE = List.of(
            new PersonEn("Khúc Thừa Dụ", "Khúc Thừa Dụ", "? – 907", "Hồng Châu (Ninh Giang)", "Founder of self-rule",
                    "A local leader of Hồng Châu who in 905 took power as military governor, laying the foundation for ending a thousand years of Chinese rule."),
            new PersonEn("Hưng Đạo Đại Vương Trần Quốc Tuấn", "Grand Prince Hưng Đạo (Trần Quốc Tuấn)", "1228 – 1300", "Vạn Kiếp (Chí Linh)", "National hero",
                    "Led Đại Việt to victory three times against the Mongol–Yuan invasions. Vạn Kiếp was his estate and base and is where he rests; Kiếp Bạc temple honours him."),
            new PersonEn("Yết Kiêu", "Yết Kiêu", "13th century", "Hạ Bì (Gia Lộc)", "Trần-dynasty general",
                    "A retainer of Trần Hưng Đạo, famed for his swimming and for sinking enemy boats in the wars against the Mongol–Yuan."),
            new PersonEn("Mạc Đĩnh Chi", "Mạc Đĩnh Chi", "1272 – 1346", "Lũng Động (Nam Sách)", "Top laureate of two countries",
                    "First in the royal examination of 1304, famous for his quick wit as envoy to the Yuan court."),
            new PersonEn("Chu Văn An", "Chu Văn An", "1292 – 1370", "Phượng Hoàng mountain (Chí Linh)", "Teacher of all ages",
                    "The model teacher of the Trần dynasty. After his petition was rejected he retired to teach on Phượng Hoàng mountain. He is honoured at the Temple of Literature in Hà Nội."),
            new PersonEn("Tuệ Tĩnh", "Tuệ Tĩnh", "14th century", "Nghĩa Phú (Cẩm Giàng)", "Father of Vietnamese medicine",
                    "Physician who taught that “Southern medicines cure Southern people”; author of the medical works “Nam dược thần hiệu” and “Hồng Nghĩa giác tư y thư”."),
            new PersonEn("Nguyễn Trãi", "Nguyễn Trãi", "1380 – 1442", "Chi Ngại (Chí Linh)", "World cultural figure",
                    "Statesman, strategist and poet, author of the “Great Proclamation upon the Pacification of the Wu”. His youth and last years were tied to Côn Sơn."),
            new PersonEn("Vũ Hữu", "Vũ Hữu", "1437 – 1530", "Mộ Trạch (Bình Giang)", "Mathematician",
                    "Passed the doctoral examination in 1463; author of “Lập thành toán pháp”, regarded as a founder of Vietnamese mathematics."),
            new PersonEn("Nguyễn Thị Duệ", "Nguyễn Thị Duệ", "16th – 17th century", "Chí Linh", "Woman laureate",
                    "Disguised as a man to sit the examination and came first under the Mạc dynasty; regarded as the first woman doctoral laureate in Vietnamese history."),
            new PersonEn("Phạm Đình Hổ", "Phạm Đình Hổ", "1768 – 1839", "Đan Loan (Bình Giang)", "Writer and scholar",
                    "A learned scholar of the late Lê – early Nguyễn period, author of “Vũ trung tùy bút” and co-author of “Tang thương ngẫu lục”."),
            new PersonEn("Nguyễn Lương Bằng", "Nguyễn Lương Bằng", "1904 – 1979", "Thanh Tùng (Thanh Miện)", "Vice President",
                    "Veteran revolutionary and Vice President of the Democratic Republic of Vietnam."),
            new PersonEn("Lê Thanh Nghị", "Lê Thanh Nghị", "1911 – 1989", "Gia Lộc", "Leader",
                    "Revolutionary who served as Deputy Prime Minister and Vice Chairman of the Council of State."));

    public static final Map<String, PersonEn> PEOPLE_BY_VI_NAME = PEOPLE.stream()
            .collect(java.util.stream.Collectors.toMap(PersonEn::viName, p -> p));

    public static final List<EventEn> HISTORY = List.of(
            new EventEn("Hùng kings era", "Dương Tuyền", "Present-day Hải Dương belonged to Dương Tuyền, one of the 15 regions of the ancient kingdom of Văn Lang. Many Bronze Age sites have been found in the province."),
            new EventEn("Early 10th century", "Khúc Thừa Dụ establishes self-rule", "In 905 Khúc Thừa Dụ, a local leader from Hồng Châu (now Ninh Giang), took power, beginning the end of more than a thousand years of Chinese rule."),
            new EventEn("Lý – Trần dynasties", "Hồng Châu, Hải Đông and the Vạn Kiếp base", "Vạn Kiếp (Chí Linh) was the estate and base of Grand Prince Hưng Đạo in the three wars against the Mongol–Yuan in the 13th century. Côn Sơn became a centre of the Trúc Lâm Zen school."),
            new EventEn("1469", "The name Hải Dương appears", "King Lê Thánh Tông redrew the map of the country and created Hải Dương; later it became Hải Dương “trấn”, one of the four regions around Thăng Long, also called the Eastern Land (Xứ Đông)."),
            new EventEn("Lê – Mạc period", "Land of scholars", "Hải Dương produced more doctoral laureates than almost anywhere else, including Mạc Đĩnh Chi, Nguyễn Trãi, Vũ Hữu and Nguyễn Thị Duệ. Mao Điền Temple of Literature hosted the regional examinations."),
            new EventEn("1831", "Hải Dương province", "Under Emperor Minh Mạng's administrative reform, Hải Dương “trấn” became Hải Dương province."),
            new EventEn("French colonial period", "Division and resistance", "The French took the citadel in 1883. In the late 19th century part of the east was separated to form Hải Phòng and Kiến An. People joined the patriotic movements and the August Revolution of 1945."),
            new EventEn("1968", "Hải Hưng province", "Hải Dương merged with Hưng Yên to form Hải Hưng province, with its capital in Hải Dương town."),
            new EventEn("1 January 1997", "Hải Dương re-established", "Hải Hưng was divided again into Hải Dương and Hưng Yên. Hải Dương town became a city the same year."),
            new EventEn("2019 – 2020", "Urban growth", "Hải Dương city became a first-class urban area; Chí Linh became a city and Kinh Môn a town. The province had 12 district-level units."),
            new EventEn("1 July 2025", "Merged into Hải Phòng", "Under the National Assembly's resolution on provincial reorganisation, Hải Dương merged with Hải Phòng to form the new Hải Phòng city, and the district level was abolished."));
}
