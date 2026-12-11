package com.haiduong.config;

import com.haiduong.model.*;
import com.haiduong.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

/**
 * Nạp dữ liệu ban đầu khi CSDL còn trống.
 * Số liệu là của tỉnh Hải Dương trước khi sáp nhập vào TP Hải Phòng (01/7/2025).
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final DistrictRepository districtRepo;
    private final SchoolRepository schoolRepo;
    private final SpecialtyRepository specialtyRepo;
    private final TouristSiteRepository siteRepo;
    private final PersonRepository personRepo;
    private final HistoryEventRepository historyRepo;
    private final ProvinceFactRepository factRepo;
    private final GeographySectionRepository geoRepo;
    private final ThptSchoolSync thptSchoolSync;
    private final ThcsSchoolSync thcsSchoolSync;
    private final CommuneSync communeSync;
    private final CultureSync cultureSync;
    private final FestivalSync festivalSync;
    private final DistrictCultureSync districtCultureSync;
    private final CommuneInfoSync communeInfoSync;

    private final Map<String, District> d = new HashMap<>();

    public DataInitializer(DistrictRepository districtRepo, SchoolRepository schoolRepo,
                           SpecialtyRepository specialtyRepo, TouristSiteRepository siteRepo,
                           PersonRepository personRepo, HistoryEventRepository historyRepo,
                           ProvinceFactRepository factRepo, GeographySectionRepository geoRepo,
                           ThptSchoolSync thptSchoolSync, ThcsSchoolSync thcsSchoolSync,
                           CommuneSync communeSync, CultureSync cultureSync, FestivalSync festivalSync,
                           DistrictCultureSync districtCultureSync, CommuneInfoSync communeInfoSync) {
        this.districtRepo = districtRepo;
        this.schoolRepo = schoolRepo;
        this.specialtyRepo = specialtyRepo;
        this.siteRepo = siteRepo;
        this.personRepo = personRepo;
        this.historyRepo = historyRepo;
        this.factRepo = factRepo;
        this.geoRepo = geoRepo;
        this.thptSchoolSync = thptSchoolSync;
        this.thcsSchoolSync = thcsSchoolSync;
        this.communeSync = communeSync;
        this.cultureSync = cultureSync;
        this.festivalSync = festivalSync;
        this.districtCultureSync = districtCultureSync;
        this.communeInfoSync = communeInfoSync;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (districtRepo.count() == 0) {
            seedAll();
        }
        // Luôn đồng bộ xã/phường và danh sách THPT, THCS (thêm mới / cập nhật), kể cả khi CSDL đã có dữ liệu
        communeSync.sync();
        communeInfoSync.sync();
        cultureSync.sync();
        festivalSync.sync();
        districtCultureSync.sync();
        thptSchoolSync.sync();
        thcsSchoolSync.sync();
    }

    private void seedAll() {
        seedFacts();
        seedGeography();
        seedHistory();
        seedDistricts();
        seedSchools();
        seedSpecialties();
        seedTourism();
        seedPeople();
    }

    // ------------------------------------------------------------------ Tổng quan
    private void seedFacts() {
        int i = 0;
        fact("Diện tích", "≈ 1.668 km²", "Chiếm khoảng 0,5% diện tích cả nước", i++);
        fact("Dân số", "≈ 1,9 triệu người", "Tổng điều tra 2019: 1.892.254 người", i++);
        fact("Mật độ dân số", "≈ 1.130 người/km²", "Thuộc nhóm tỉnh đông dân cư của vùng đồng bằng sông Hồng", i++);
        fact("Đơn vị hành chính", "12", "2 thành phố, 1 thị xã, 9 huyện", i++);
        fact("Tỉnh lỵ", "TP Hải Dương", "Đô thị loại I (2019)", i++);
        fact("Biển số xe", "34", "Mã vùng điện thoại: 220", i++);
        fact("Tái lập tỉnh", "01/01/1997", "Tách ra từ tỉnh Hải Hưng", i++);
        fact("Sáp nhập", "01/7/2025", "Hợp nhất vào thành phố Hải Phòng", i++);
    }

    private void fact(String label, String value, String note, int order) {
        factRepo.save(new ProvinceFact(label, value, note, order));
    }

    // ------------------------------------------------------------------ Địa lý
    private void seedGeography() {
        int i = 0;
        geo("Vị trí địa lý", "🧭",
                "Hải Dương nằm ở trung tâm vùng đồng bằng sông Hồng, trong tam giác kinh tế Hà Nội – Hải Phòng – Quảng Ninh. "
                + "Phía bắc giáp Bắc Giang, phía đông bắc giáp Quảng Ninh, phía đông giáp Hải Phòng, phía nam giáp Thái Bình, "
                + "phía tây giáp Hưng Yên và phía tây bắc giáp Bắc Ninh. Trung tâm tỉnh cách Hà Nội khoảng 57 km và cách Hải Phòng khoảng 45 km.", i++);
        geo("Địa hình", "⛰️",
                "Địa hình chia thành hai vùng rõ rệt. Vùng đồi núi thấp ở phía bắc (Chí Linh, Kinh Môn) chiếm khoảng 11% diện tích, "
                + "có nhiều di tích và cảnh quan như Côn Sơn, Phượng Hoàng, núi Dương Nham. "
                + "Phần còn lại là đồng bằng phù sa màu mỡ, thấp dần từ tây bắc xuống đông nam, thuận lợi cho trồng lúa, rau màu và cây ăn quả.", i++);
        geo("Khí hậu", "🌦️",
                "Khí hậu nhiệt đới gió mùa, có mùa đông lạnh. Nhiệt độ trung bình năm khoảng 23°C, lượng mưa trung bình 1.300 – 1.700 mm/năm, "
                + "tập trung vào mùa hè (tháng 5 – 10). Độ ẩm không khí cao, khoảng 80 – 85%.", i++);
        geo("Sông ngòi", "🌊",
                "Mạng lưới sông dày đặc thuộc hệ thống sông Thái Bình: sông Thái Bình, Kinh Thầy, Kinh Môn, sông Rạng, sông Gùa, sông Mía… "
                + "Nơi hợp lưu tại Lục Đầu Giang (Chí Linh) gắn với căn cứ Vạn Kiếp thời Trần. Sông Luộc là ranh giới phía nam với Thái Bình. "
                + "Hệ thống thủy nông Bắc Hưng Hải (sông Sặt, sông Cửu An…) phục vụ tưới tiêu cho vùng phía tây.", i++);
        geo("Giao thông", "🛣️",
                "Có vị trí giao thông thuận lợi: Quốc lộ 5 và cao tốc Hà Nội – Hải Phòng chạy qua theo hướng đông – tây; "
                + "Quốc lộ 18 nối Hà Nội – Quảng Ninh qua Chí Linh; các quốc lộ 37, 38 cùng tuyến đường sắt Hà Nội – Hải Phòng. "
                + "Mạng lưới sông thuận tiện cho giao thông thủy.", i++);
        geo("Tài nguyên & kinh tế", "🏭",
                "Tài nguyên khoáng sản chủ yếu là đá vôi, đất sét, cao lanh ở Kinh Môn, Chí Linh – nguồn nguyên liệu cho ngành xi măng, vật liệu xây dựng. "
                + "Nhà máy Nhiệt điện Phả Lại là một trong những trung tâm nhiệt điện lớn của miền Bắc. "
                + "Nông nghiệp nổi tiếng với vải thiều Thanh Hà, cà rốt Cẩm Giàng, hành tỏi Kinh Môn; công nghiệp phát triển mạnh với nhiều khu công nghiệp dọc Quốc lộ 5.", i++);
    }

    private void geo(String title, String icon, String content, int order) {
        geoRepo.save(new GeographySection(title, content, icon, order));
    }

    // ------------------------------------------------------------------ Lịch sử
    private void seedHistory() {
        int i = 0;
        hist("Thời Hùng Vương", "Bộ Dương Tuyền",
                "Vùng đất Hải Dương ngày nay thuộc bộ Dương Tuyền – một trong 15 bộ của nước Văn Lang. "
                + "Nhiều di chỉ khảo cổ thời đại đồ đồng đã được tìm thấy trên địa bàn tỉnh.", i++);
        hist("Đầu thế kỷ X", "Khúc Thừa Dụ dựng quyền tự chủ",
                "Năm 905, Khúc Thừa Dụ – hào trưởng đất Hồng Châu (nay thuộc Ninh Giang) – nổi dậy giành quyền tự chủ, "
                + "mở đầu thời kỳ kết thúc hơn một nghìn năm Bắc thuộc.", i++);
        hist("Thời Lý – Trần", "Hồng Châu, Hải Đông và căn cứ Vạn Kiếp",
                "Vùng đất thuộc các lộ Hồng Châu, Hải Đông. Vạn Kiếp (Chí Linh) là thái ấp và căn cứ của Hưng Đạo Đại Vương Trần Quốc Tuấn "
                + "trong ba lần kháng chiến chống quân Nguyên – Mông (thế kỷ XIII). Côn Sơn trở thành trung tâm của Thiền phái Trúc Lâm.", i++);
        hist("1469", "Tên gọi Hải Dương ra đời",
                "Vua Lê Thánh Tông định bản đồ cả nước, đặt Hải Dương thừa tuyên. Đây là lần đầu tên gọi Hải Dương xuất hiện. "
                + "Sau đó đổi thành trấn Hải Dương, là một trong “tứ trấn” quanh kinh thành Thăng Long, còn gọi là Xứ Đông.", i++);
        hist("Thời Lê – Mạc", "Đất học Xứ Đông",
                "Hải Dương là một trong những vùng có nhiều người đỗ đại khoa nhất cả nước, với các danh nhân như Mạc Đĩnh Chi, Nguyễn Trãi, "
                + "Vũ Hữu, Nguyễn Thị Duệ… Văn Miếu Mao Điền là nơi tổ chức thi Hương của trấn Hải Dương.", i++);
        hist("1831", "Thành lập tỉnh Hải Dương",
                "Trong cuộc cải cách hành chính của vua Minh Mạng, trấn Hải Dương được đổi thành tỉnh Hải Dương.", i++);
        hist("Thời Pháp thuộc", "Chia tách và kháng chiến",
                "Thực dân Pháp chiếm thành Hải Dương (1883). Cuối thế kỷ XIX, một phần đất phía đông được tách ra lập Hải Phòng và Kiến An. "
                + "Nhân dân Hải Dương tích cực tham gia các phong trào yêu nước và Cách mạng tháng Tám năm 1945.", i++);
        hist("1968", "Hợp nhất thành tỉnh Hải Hưng",
                "Tỉnh Hải Dương hợp nhất với tỉnh Hưng Yên thành tỉnh Hải Hưng, tỉnh lỵ đặt tại thị xã Hải Dương.", i++);
        hist("01/01/1997", "Tái lập tỉnh Hải Dương",
                "Tỉnh Hải Hưng được chia lại thành hai tỉnh Hải Dương và Hưng Yên. Thị xã Hải Dương được nâng lên thành phố trong cùng năm.", i++);
        hist("2019 – 2020", "Phát triển đô thị",
                "TP Hải Dương được công nhận đô thị loại I; thị xã Chí Linh lên thành phố; huyện Kinh Môn lên thị xã. "
                + "Tỉnh có 12 đơn vị hành chính cấp huyện.", i++);
        hist("01/7/2025", "Sáp nhập vào thành phố Hải Phòng",
                "Theo nghị quyết sắp xếp đơn vị hành chính cấp tỉnh của Quốc hội, tỉnh Hải Dương hợp nhất với thành phố Hải Phòng "
                + "thành thành phố Hải Phòng mới; cấp huyện cũng chấm dứt hoạt động. Website giữ lại thông tin của tỉnh Hải Dương như một vùng đất văn hiến.", i++);
    }

    private void hist(String period, String title, String content, int order) {
        historyRepo.save(new HistoryEvent(period, title, content, order));
    }

    // ------------------------------------------------------------------ Huyện / thị / thành
    private void seedDistricts() {
        int i = 0;
        dist("tp-hai-duong", "Hải Dương", "Thành phố", "Trung tâm tỉnh",
                "Thành Đông xưa, trung tâm chính trị – kinh tế – văn hóa của tỉnh, nằm bên sông Thái Bình và sông Sặt.",
                "Tiền thân là thành Hải Dương được xây dựng thời Nguyễn (đầu thế kỷ XIX). Năm 1804 trấn lỵ Hải Dương chuyển về đây, "
                + "hình thành nên đô thị Thành Đông. Thời Pháp thuộc, Hải Dương trở thành thị xã. Giai đoạn 1968 – 1996 là tỉnh lỵ tỉnh Hải Hưng. "
                + "Năm 1997 nâng lên thành phố, năm 2019 được công nhận đô thị loại I. Địa giới được mở rộng nhiều lần, sáp nhập thêm các xã của Nam Sách, Gia Lộc, Tứ Kỳ, Cẩm Giàng.",
                "Hồ Bạch Đằng; Thành cổ Hải Dương; Bánh đậu xanh; Chợ Hội; Quảng trường Thống Nhất", i++);
        dist("chi-linh", "Chí Linh", "Thành phố", "Phường Sao Đỏ",
                "Vùng đất “địa linh nhân kiệt” ở phía bắc tỉnh với quần thể di tích Côn Sơn – Kiếp Bạc – Phượng Sơn.",
                "Chí Linh có lịch sử lâu đời, là căn cứ Vạn Kiếp thời Trần, nơi Hưng Đạo Đại Vương luyện quân và an nghỉ. "
                + "Côn Sơn gắn với Thiền phái Trúc Lâm (Huyền Quang) và Nguyễn Trãi; núi Phượng Hoàng là nơi thầy giáo Chu Văn An ở ẩn dạy học. "
                + "Huyện Chí Linh được nâng lên thị xã năm 2010 và lên thành phố năm 2019.",
                "Côn Sơn; Kiếp Bạc; Đền Chu Văn An; Chùa Thanh Mai; Nhiệt điện Phả Lại; Lục Đầu Giang", i++);
        dist("kinh-mon", "Kinh Môn", "Thị xã", "Phường An Lưu",
                "Vùng núi đá vôi phía đông bắc với hang động, đền chùa cổ và ngành công nghiệp xi măng phát triển.",
                "Kinh Môn là tên phủ, huyện có từ thời Lê. Giai đoạn 1979 – 1996, Kinh Môn hợp nhất với Kim Thành thành huyện Kim Môn; "
                + "năm 1996 tái lập. Năm 2019, huyện Kinh Môn được nâng lên thị xã (hiệu lực từ 2020).",
                "Động Kính Chủ; Đền Cao An Phụ; Chùa Nhẫm Dương; Hành tỏi Kinh Môn", i++);
        dist("binh-giang", "Bình Giang", "Huyện", "Thị trấn Kẻ Sặt",
                "Vùng đất khoa bảng nổi tiếng với làng tiến sĩ Mộ Trạch và nghề kim hoàn Châu Khê.",
                "Bình Giang xưa là huyện Đường An. Đây là quê hương của nhiều nhà khoa bảng: làng Mộ Trạch được mệnh danh “lò tiến sĩ xứ Đông”, "
                + "nhà toán học Vũ Hữu, học giả Phạm Đình Hổ. Giai đoạn 1979 – 1996 hợp nhất với Cẩm Giàng thành huyện Cẩm Bình; tái lập năm 1996.",
                "Làng cổ Mộ Trạch; Làng vàng bạc Châu Khê; Chùa Phú Khê", i++);
        dist("cam-giang", "Cẩm Giàng", "Huyện", "Thị trấn Lai Cách",
                "Quê hương Tuệ Tĩnh – ông tổ thuốc Nam, có Văn Miếu Mao Điền và làng nghề chạm khắc gỗ Đông Giao.",
                "Cẩm Giàng có từ thời Lê, là nơi đặt trường thi Hương của trấn Hải Dương (Văn Miếu Mao Điền). "
                + "Giai đoạn 1979 – 1996 hợp nhất với Bình Giang thành huyện Cẩm Bình; tái lập năm 1996.",
                "Văn Miếu Mao Điền; Đền Bia; Chùa Giám; Làng gỗ Đông Giao; Cà rốt Cẩm Giàng; Rượu Phú Lộc", i++);
        dist("gia-loc", "Gia Lộc", "Huyện", "Thị trấn Gia Lộc",
                "Vùng chuyên canh rau màu, quê hương danh tướng Yết Kiêu và nhà lãnh đạo Lê Thanh Nghị.",
                "Gia Lộc là huyện lâu đời của trấn Hải Dương. Giai đoạn 1979 – 1996 hợp nhất với Tứ Kỳ thành huyện Tứ Lộc; tái lập năm 1996. "
                + "Một số xã phía bắc huyện đã được sáp nhập vào TP Hải Dương.",
                "Đền Yết Kiêu (Hạ Bì); Vùng rau màu; Làng nghề da giày Tam Lâm", i++);
        dist("kim-thanh", "Kim Thành", "Huyện", "Thị trấn Phú Thái",
                "Cửa ngõ phía đông giáp Hải Phòng, có Quốc lộ 5 chạy qua và nhiều khu công nghiệp.",
                "Giai đoạn 1979 – 1996, Kim Thành hợp nhất với Kinh Môn thành huyện Kim Môn; tái lập năm 1996. "
                + "Nhờ vị trí trên trục Hà Nội – Hải Phòng, công nghiệp và dịch vụ của huyện phát triển nhanh.",
                "Khu công nghiệp Phú Thái; Vải sớm Kim Thành", i++);
        dist("nam-sach", "Nam Sách", "Huyện", "Thị trấn Nam Sách",
                "Quê hương “Lưỡng quốc Trạng nguyên” Mạc Đĩnh Chi và dòng gốm Chu Đậu nổi tiếng.",
                "Nam Sách có từ thời Trần (lộ Nam Sách). Giai đoạn 1979 – 1996 hợp nhất với Thanh Hà thành huyện Nam Thanh; tái lập năm 1996. "
                + "Một số xã phía nam đã được sáp nhập vào TP Hải Dương.",
                "Làng gốm Chu Đậu; Đền thờ Mạc Đĩnh Chi; Chùa Đỏ", i++);
        dist("ninh-giang", "Ninh Giang", "Huyện", "Thị trấn Ninh Giang",
                "Vùng đất cực nam bên sông Luộc, quê hương Khúc Thừa Dụ và bánh gai nổi tiếng.",
                "Thuộc đất Hồng Châu xưa – nơi khởi nghiệp của họ Khúc. Giai đoạn 1979 – 1996 hợp nhất với Thanh Miện thành huyện Ninh Thanh; tái lập năm 1996.",
                "Đền Tranh; Đền thờ Khúc Thừa Dụ; Bánh gai Ninh Giang", i++);
        dist("thanh-ha", "Thanh Hà", "Huyện", "Thị trấn Thanh Hà",
                "Vùng đất phù sa ven sông, quê hương của vải thiều Thanh Hà nổi tiếng cả nước.",
                "Thanh Hà là vùng cây ăn quả lâu đời, nơi trồng vải thiều đầu tiên ở miền Bắc (cây vải tổ ở Thanh Sơn). "
                + "Giai đoạn 1979 – 1996 hợp nhất với Nam Sách thành huyện Nam Thanh; tái lập năm 1996.",
                "Cây vải tổ; Vườn vải Thanh Hà; Du lịch miệt vườn", i++);
        dist("thanh-mien", "Thanh Miện", "Huyện", "Thị trấn Thanh Miện",
                "Vùng quê thuần nông phía tây nam, nổi tiếng với Đảo Cò Chi Lăng Nam.",
                "Thanh Miện là quê hương của đồng chí Nguyễn Lương Bằng. Giai đoạn 1979 – 1996 hợp nhất với Ninh Giang thành huyện Ninh Thanh; tái lập năm 1996.",
                "Đảo Cò Chi Lăng Nam; Khu lưu niệm Nguyễn Lương Bằng", i++);
        dist("tu-ky", "Tứ Kỳ", "Huyện", "Thị trấn Tứ Kỳ",
                "Vùng ven sông Thái Bình, nổi tiếng với đặc sản rươi và chả rươi.",
                "Tứ Kỳ có từ thời Lê. Giai đoạn 1979 – 1996 hợp nhất với Gia Lộc thành huyện Tứ Lộc; tái lập năm 1996. "
                + "Một số xã phía bắc huyện đã được sáp nhập vào TP Hải Dương.",
                "Rươi Tứ Kỳ; Đền Xưa; Vùng sinh thái ven sông", i++);
    }

    private void dist(String slug, String name, String type, String center, String summary,
                      String history, String highlights, int order) {
        d.put(slug, districtRepo.save(new District(slug, name, type, center, summary, history, highlights, order)));
    }

    // ------------------------------------------------------------------ Trường học
    private void seedSchools() {
        // Tiểu học – dữ liệu mẫu (trường tại trung tâm huyện). THPT và THCS được đồng bộ riêng
        // (ThptSchoolSync, ThcsSchoolSync). Bổ sung qua trang /truong-hoc/them.
        String note = "Dữ liệu mẫu – cần bổ sung, đối chiếu với Phòng GD&ĐT";

        th("tp-hai-duong", "Tiểu học Ngọc Châu", note);
        th("tp-hai-duong", "Tiểu học Hải Tân", note);
        th("tp-hai-duong", "Tiểu học Thanh Bình", note);
        th("chi-linh", "Tiểu học Sao Đỏ", note);
        th("chi-linh", "Tiểu học Phả Lại", note);
        th("kinh-mon", "Tiểu học An Lưu", note);
        th("kinh-mon", "Tiểu học Minh Tân", note);
        th("binh-giang", "Tiểu học Kẻ Sặt", note);
        th("cam-giang", "Tiểu học Lai Cách", note);
        th("cam-giang", "Tiểu học Cẩm Giang", note);
        th("gia-loc", "Tiểu học thị trấn Gia Lộc", note);
        th("kim-thanh", "Tiểu học Phú Thái", note);
        th("nam-sach", "Tiểu học thị trấn Nam Sách", note);
        th("ninh-giang", "Tiểu học thị trấn Ninh Giang", note);
        th("thanh-ha", "Tiểu học thị trấn Thanh Hà", note);
        th("thanh-mien", "Tiểu học thị trấn Thanh Miện", note);
        th("tu-ky", "Tiểu học thị trấn Tứ Kỳ", note);
    }

    private void th(String district, String name, String note) {
        schoolRepo.save(new School(name, SchoolLevel.TIEU_HOC, d.get(district), "Công lập", null, note));
    }

    // ------------------------------------------------------------------ Đặc sản
    private void seedSpecialties() {
        spec("Bánh đậu xanh", "TP Hải Dương", "🟨",
                "Món quà nổi tiếng nhất của Hải Dương, làm từ đậu xanh, đường kính và mỡ lợn, có vị ngọt thanh, béo bùi, tan ngay trong miệng. "
                + "Thường được thưởng thức cùng chén trà nóng.");
        spec("Vải thiều Thanh Hà", "Huyện Thanh Hà", "🍒",
                "Quả to, vỏ mỏng đỏ thẫm, cùi dày, trắng trong, hạt nhỏ, vị ngọt đậm và thơm. "
                + "Thanh Hà là nơi có cây vải tổ – khởi nguồn của giống vải thiều miền Bắc. Mùa vải chín rộ vào tháng 6.");
        spec("Bánh gai Ninh Giang", "Huyện Ninh Giang", "🟫",
                "Vỏ bánh làm từ lá gai, gạo nếp, nhân đậu xanh, dừa, mỡ, vừng; gói trong lá chuối khô. "
                + "Bánh dẻo, thơm, vị ngọt đậm đà – đặc sản gắn liền với các dịp lễ, cưới hỏi.");
        spec("Rươi và chả rươi Tứ Kỳ", "Huyện Tứ Kỳ", "🍳",
                "Rươi xuất hiện ở vùng nước lợ ven sông vào khoảng tháng 9 – 10 âm lịch. "
                + "Chả rươi rán vàng với trứng, thịt, vỏ quýt, lá thìa là là món ăn đặc trưng của Xứ Đông.");
        spec("Rượu Phú Lộc", "Huyện Cẩm Giàng", "🍶",
                "Rượu nếp truyền thống nấu từ gạo nếp cái hoa vàng và men lá, nồng độ vừa phải, hương thơm êm dịu.");
        spec("Hành tỏi Kinh Môn", "Thị xã Kinh Môn", "🧄",
                "Củ nhỏ, chắc, mùi thơm hăng đặc trưng, bảo quản được lâu – nông sản nổi tiếng được nhiều nơi ưa chuộng.");
        spec("Cà rốt Cẩm Giàng", "Huyện Cẩm Giàng", "🥕",
                "Vùng chuyên canh cà rốt lớn của miền Bắc, củ đều, màu cam đẹp, vị ngọt; được tiêu thụ trong nước và xuất khẩu.");
        spec("Gà đồi Chí Linh", "TP Chí Linh", "🐓",
                "Gà thả vườn trên vùng đồi, thịt chắc, da giòn, thơm ngon – đặc sản được du khách tìm mua khi đến Côn Sơn – Kiếp Bạc.");
    }

    private void spec(String name, String origin, String icon, String desc) {
        specialtyRepo.save(new Specialty(name, origin, desc, icon));
    }

    // ------------------------------------------------------------------ Du lịch
    private void seedTourism() {
        site("Khu di tích Côn Sơn – Kiếp Bạc", "TP Chí Linh", "Di tích quốc gia đặc biệt",
                "Côn Sơn gắn với Thiền phái Trúc Lâm và danh nhân Nguyễn Trãi; Kiếp Bạc là nơi thờ Hưng Đạo Đại Vương Trần Quốc Tuấn. "
                + "Năm 2025, quần thể Yên Tử – Vĩnh Nghiêm – Côn Sơn, Kiếp Bạc được UNESCO ghi danh là Di sản Thế giới. Lễ hội mùa xuân và mùa thu thu hút đông đảo du khách.");
        site("Đền thờ Chu Văn An (núi Phượng Hoàng)", "TP Chí Linh", "Di tích lịch sử",
                "Nơi thầy giáo Chu Văn An lui về ở ẩn, dạy học và viết sách. Khu đền nằm trên núi Phượng Hoàng giữa rừng thông, là điểm đến của học sinh trước các kỳ thi.");
        site("Văn Miếu Mao Điền", "Huyện Cẩm Giàng", "Di tích lịch sử",
                "Văn Miếu lớn thứ hai cả nước sau Văn Miếu – Quốc Tử Giám, từng là trường thi Hương của trấn Hải Dương, thờ Khổng Tử và các danh nho.");
        site("Động Kính Chủ", "Thị xã Kinh Môn", "Danh thắng",
                "Hang động trong núi Dương Nham, nổi tiếng với các bia đá, bút tích của nhiều danh nhân các triều đại, được ví như “Nam thiên đệ lục động”.");
        site("Đền Cao An Phụ", "Thị xã Kinh Môn", "Tâm linh",
                "Quần thể đền trên núi An Phụ thờ An Sinh Vương Trần Liễu – thân phụ Hưng Đạo Đại Vương. Từ đỉnh núi có thể ngắm toàn cảnh vùng sông nước Kinh Môn.");
        site("Chùa Thanh Mai", "TP Chí Linh", "Tâm linh",
                "Ngôi chùa cổ của Thiền phái Trúc Lâm, nơi lưu giữ tháp Viên Thông của Thiền sư Pháp Loa – Đệ nhị Tổ Trúc Lâm.");
        site("Đền Bia – Tuệ Tĩnh", "Huyện Cẩm Giàng", "Di tích lịch sử",
                "Nơi thờ Đại danh y Tuệ Tĩnh – ông tổ ngành thuốc Nam, người để lại câu nói nổi tiếng “Nam dược trị Nam nhân”.");
        site("Đảo Cò Chi Lăng Nam", "Huyện Thanh Miện", "Sinh thái",
                "Hòn đảo nhỏ giữa hồ là nơi trú ngụ của hàng nghìn con cò, vạc. Cảnh tượng đàn cò bay về tổ lúc hoàng hôn rất ấn tượng.");
        site("Làng gốm Chu Đậu", "Huyện Nam Sách", "Làng nghề",
                "Dòng gốm hoa lam nổi tiếng thế kỷ XIV – XVI, từng xuất khẩu đi nhiều nước. Nghề gốm đã được phục hồi, du khách có thể tham quan và trải nghiệm.");
        site("Làng cổ Mộ Trạch", "Huyện Bình Giang", "Làng cổ",
                "“Làng tiến sĩ” của Xứ Đông với hàng chục vị đỗ đại khoa, còn giữ được nhiều nhà cổ, giếng cổ, đường gạch nghiêng.");
        site("Làng nghề chạm khắc gỗ Đông Giao", "Huyện Cẩm Giàng", "Làng nghề",
                "Làng nghề truyền thống với các sản phẩm đồ gỗ mỹ nghệ, tượng, bàn ghế được chạm khắc tinh xảo.");
        site("Hồ Bạch Đằng", "TP Hải Dương", "Đô thị",
                "Hồ nước trung tâm thành phố, khu vui chơi giải trí và đi dạo của người dân, gắn với công viên và các lễ hội văn hóa.");
    }

    private void site(String name, String location, String category, String desc) {
        siteRepo.save(new TouristSite(name, location, category, desc));
    }

    // ------------------------------------------------------------------ Nhân vật
    private void seedPeople() {
        int i = 0;
        person("Khúc Thừa Dụ", "? – 907", "Hồng Châu (Ninh Giang)", "Người mở đầu nền tự chủ",
                "Hào trưởng đất Hồng Châu, năm 905 giành quyền tự chủ, xưng Tiết độ sứ, đặt nền móng chấm dứt thời kỳ Bắc thuộc.", i++);
        person("Hưng Đạo Đại Vương Trần Quốc Tuấn", "1228 – 1300", "Gắn bó với Vạn Kiếp (Chí Linh)", "Anh hùng dân tộc",
                "Ba lần lãnh đạo quân dân Đại Việt đánh thắng quân Nguyên – Mông. Vạn Kiếp là thái ấp, căn cứ và nơi Ngài an nghỉ; Đền Kiếp Bạc thờ Ngài.", i++);
        person("Yết Kiêu", "Thế kỷ XIII", "Hạ Bì (Gia Lộc)", "Danh tướng thời Trần",
                "Gia tướng của Trần Hưng Đạo, giỏi bơi lặn, lập nhiều chiến công đục thuyền giặc trong kháng chiến chống Nguyên – Mông.", i++);
        person("Mạc Đĩnh Chi", "1272 – 1346", "Lũng Động (Nam Sách)", "Lưỡng quốc Trạng nguyên",
                "Đỗ Trạng nguyên năm 1304, nổi tiếng tài ứng đối khi đi sứ nhà Nguyên, được tôn là “Lưỡng quốc Trạng nguyên”.", i++);
        person("Chu Văn An", "1292 – 1370", "Ở ẩn dạy học tại Phượng Hoàng (Chí Linh)", "Người thầy của muôn đời",
                "Nhà giáo tiêu biểu thời Trần, dâng “Thất trảm sớ” rồi về núi Phượng Hoàng dạy học. Được thờ tại Văn Miếu – Quốc Tử Giám.", i++);
        person("Tuệ Tĩnh", "Thế kỷ XIV", "Nghĩa Phú (Cẩm Giàng)", "Ông tổ thuốc Nam",
                "Đại danh y với tư tưởng “Nam dược trị Nam nhân”, tác giả các bộ sách y học “Nam dược thần hiệu”, “Hồng Nghĩa giác tư y thư”.", i++);
        person("Nguyễn Trãi", "1380 – 1442", "Chi Ngại (Chí Linh)", "Danh nhân văn hóa thế giới",
                "Nhà chính trị, quân sự, văn hóa lỗi lạc; tác giả “Bình Ngô đại cáo”. Thời niên thiếu và những năm cuối đời gắn bó với Côn Sơn.", i++);
        person("Vũ Hữu", "1437 – 1530", "Mộ Trạch (Bình Giang)", "Nhà toán học",
                "Đỗ Hoàng giáp năm 1463, tác giả sách “Lập thành toán pháp”, được coi là ông tổ ngành toán học Việt Nam.", i++);
        person("Nguyễn Thị Duệ", "Thế kỷ XVI – XVII", "Chí Linh", "Nữ tiến sĩ",
                "Cải trang nam giới đi thi, đỗ đầu thời nhà Mạc; được xem là nữ tiến sĩ đầu tiên trong lịch sử khoa cử Việt Nam.", i++);
        person("Phạm Đình Hổ", "1768 – 1839", "Đan Loan (Bình Giang)", "Nhà văn, học giả",
                "Học giả uyên bác thời Lê mạt – Nguyễn sơ, tác giả “Vũ trung tùy bút”, “Tang thương ngẫu lục” (viết cùng Nguyễn Án).", i++);
        person("Nguyễn Lương Bằng", "1904 – 1979", "Thanh Tùng (Thanh Miện)", "Phó Chủ tịch nước",
                "Nhà cách mạng lão thành, từng giữ chức Phó Chủ tịch nước Việt Nam Dân chủ Cộng hòa.", i++);
        person("Lê Thanh Nghị", "1911 – 1989", "Gia Lộc", "Nhà lãnh đạo",
                "Nhà cách mạng, từng giữ chức Phó Thủ tướng và Phó Chủ tịch Hội đồng Nhà nước.", i++);
    }

    private void person(String name, String lifespan, String hometown, String title, String bio, int order) {
        personRepo.save(new Person(name, lifespan, hometown, title, bio, order));
    }
}
