package com.haiduong.config;

import com.haiduong.repository.DistrictRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Nạp phần "Lịch sử – văn hoá" cho từng huyện, thị xã, thành phố (theo slug).
 * Chỉ ghi những thông tin phổ biến, đã được nhiều nguồn báo chí, sách địa chí nhắc đến.
 * Mỗi mục một dòng: "Tiêu đề :: nội dung". Quản trị viên sửa tiếp tại /admin/huyen.
 */
@Component
public class DistrictCultureSync {

    static final Map<String, String> CULTURE = Map.ofEntries(
            Map.entry("tp-hai-duong", """
                    Dấu ấn lịch sử :: Năm 1804, trấn lỵ Hải Dương được dời từ Mao Điền (Cẩm Giàng) về đất Hàn Giang bên sông Thái Bình; thành Hải Dương được xây dựng, từ đó hình thành đô thị mà người dân quen gọi là Thành Đông – “thành phía đông” của kinh thành Thăng Long.
                    Đô thị và chợ búa :: Nằm ở nơi giao nhau của đường thuỷ (sông Thái Bình, sông Sặt) và đường bộ, Thành Đông sớm trở thành nơi buôn bán sầm uất của xứ Đông; chợ Con, chợ Hội cùng các dãy phố cũ quanh thành là chứng tích của đô thị thương mại này.
                    Di tích tiêu biểu :: Dấu tích thành cổ Hải Dương (thời Nguyễn), khu vực hồ Bạch Đằng – công viên trung tâm cùng hệ thống đình, chùa trong các phường cũ và các xã mới sáp nhập từ Nam Sách, Gia Lộc, Tứ Kỳ, Cẩm Giàng.
                    Đền – đình Sượt :: Di tích ở phường Thanh Bình thờ Đức Đại vương Vũ Hựu. Lễ hội đền – đình Sượt (khoảng mùng 10 – 12 tháng Ba âm lịch), với trò đánh Bệt (đánh hổ) mang tinh thần thượng võ, được ghi danh Di sản văn hoá phi vật thể quốc gia năm 2020.
                    Ẩm thực :: Bánh đậu xanh là món quà gắn liền với tên gọi Hải Dương; bên cạnh đó là bánh gai, bánh đa, các món ăn đường phố của một đô thị trung tâm tỉnh.
                    Đời sống văn hoá :: Là trung tâm văn hoá của tỉnh, nơi đặt nhà hát, bảo tàng, thư viện tỉnh và quảng trường Thống Nhất – nơi diễn ra các lễ kỷ niệm, hoạt động nghệ thuật lớn.
                    """),
            Map.entry("chi-linh", """
                    Dấu ấn lịch sử :: Vạn Kiếp – Chí Linh là căn cứ quan trọng của nhà Trần trong các cuộc kháng chiến chống quân Nguyên Mông thế kỷ XIII; Hưng Đạo Đại Vương Trần Quốc Tuấn luyện quân, tập kết thuỷ binh tại đây và về cuối đời sống ở Vạn Kiếp.
                    Trung tâm Phật giáo Trúc Lâm :: Chùa Côn Sơn và chùa Thanh Mai là những trung tâm lớn của Thiền phái Trúc Lâm. Côn Sơn là nơi Đệ Tam Tổ Huyền Quang trụ trì và viên tịch.
                    Nguyễn Trãi và Côn Sơn :: Côn Sơn là quê ngoại của Nguyễn Trãi (ông ngoại là Tư đồ Trần Nguyên Đán). Nguyễn Trãi từng sống ở ẩn tại đây và để lại “Côn Sơn ca” nổi tiếng.
                    Chu Văn An :: Thầy giáo Chu Văn An, sau khi dâng “Thất trảm sớ” không được chấp nhận, đã từ quan về núi Phượng Hoàng (Chí Linh) dạy học và mất tại đây; đền thờ ông nằm trên sườn núi.
                    Di sản thế giới :: Năm 2025, quần thể di tích và danh thắng Yên Tử – Vĩnh Nghiêm – Côn Sơn, Kiếp Bạc được UNESCO ghi danh là Di sản văn hoá thế giới.
                    Lễ hội :: Lễ hội mùa xuân Côn Sơn (tháng Giêng) và lễ hội mùa thu Kiếp Bạc (tháng Tám âm lịch, gắn với ngày giỗ Đức Thánh Trần 20/8) thu hút đông đảo du khách thập phương.
                    """),
            Map.entry("kinh-mon", """
                    Dấu ấn lịch sử :: Kinh Môn là vùng đất cổ ở đông bắc xứ Đông, nằm bên các con sông Kinh Thầy, Kinh Môn, Đá Vách – tuyến đường thuỷ quan trọng nối đồng bằng với vùng biển Hải Phòng, Quảng Ninh.
                    Động Kính Chủ :: Động nằm trong núi Dương Nham, được người xưa xưng tụng là “Nam thiên đệ lục động”. Trên vách đá còn nhiều bài thơ, văn bia khắc đá, trong đó có thơ của danh nho Phạm Sư Mạnh – người làng Hiệp Thạch (Kính Chủ).
                    Đền Cao An Phụ :: Đền trên đỉnh núi An Phụ thờ An Sinh Vương Trần Liễu – thân phụ của Hưng Đạo Đại Vương. Từ đỉnh núi có thể nhìn bao quát đồng bằng xứ Đông.
                    Chùa Nhẫm Dương :: Ngôi chùa cổ trong vùng núi đá Duy Tân, gắn với Thiền phái Tào Động; các hang động quanh chùa còn lưu nhiều dấu tích khảo cổ.
                    Sản vật :: Vùng đất bãi ven sông nổi tiếng với hành, tỏi Kinh Môn; vùng núi đá vôi tạo nên ngành công nghiệp xi măng lâu đời của tỉnh.
                    """),
            Map.entry("binh-giang", """
                    Đất khoa bảng :: Bình Giang (xưa là huyện Đường An) là một trong những vùng có nhiều người đỗ đạt bậc nhất xứ Đông. Làng Mộ Trạch có hàng chục người đỗ đại khoa thời phong kiến, được mệnh danh là “lò tiến sĩ xứ Đông”.
                    Danh nhân :: Nhà toán học Vũ Hữu (Mộ Trạch), học giả Phạm Đình Hổ – tác giả “Vũ trung tuỳ bút” (làng Đan Loan), cùng nhiều dòng họ khoa bảng như họ Vũ Mộ Trạch.
                    Làng nghề Châu Khê :: Làng Châu Khê nổi tiếng nghề kim hoàn (đúc, chạm bạc), thờ tổ nghề Lưu Xuân Tín. Thợ Châu Khê lên kinh thành Thăng Long lập nghiệp, góp phần hình thành phố Hàng Bạc ngày nay.
                    Gốm Cậy :: Làng gốm Cậy (Long Xuyên) là một dòng gốm dân gian lâu đời của xứ Đông, chuyên đồ gốm gia dụng, đồ thờ.
                    Làng cổ :: Mộ Trạch vẫn còn nhiều ngõ gạch, giếng làng, nhà thờ họ và văn bia ghi danh người đỗ đạt – không gian tiêu biểu của một làng khoa bảng Bắc Bộ.
                    """),
            Map.entry("cam-giang", """
                    Trung tâm của trấn Hải Dương xưa :: Trước năm 1804, lỵ sở trấn Hải Dương đặt ở Mao Điền (Cẩm Giàng). Văn Miếu Mao Điền là nơi thờ Khổng Tử, tôn vinh các bậc hiền tài và là trường thi Hương của trấn Hải Dương.
                    Văn Miếu Mao Điền :: Ngày nay Văn Miếu thờ Khổng Tử, Chu Văn An và các danh nho xứ Đông, là di tích quốc gia đặc biệt; mỗi dịp đầu xuân, trước mùa thi, học sinh đến dâng hương, xin chữ.
                    Tuệ Tĩnh – ông tổ thuốc Nam :: Danh y Tuệ Tĩnh (thế kỷ XIV) quê làng Nghĩa Phú, Cẩm Giàng, với tư tưởng “Nam dược trị Nam nhân”. Đền Bia (Cẩm Văn) thờ ông; chùa Giám (Nghiêm Quang tự) cũng gắn với tên tuổi danh y.
                    Làng nghề Đông Giao :: Làng Đông Giao (Lương Điền) nổi tiếng nghề chạm khắc gỗ, đồ gỗ mỹ nghệ; sản phẩm có mặt ở nhiều đình, chùa và công trình trong cả nước.
                    Sản vật :: Cà rốt Cẩm Giàng và rượu Phú Lộc là những sản phẩm gắn với tên huyện.
                    """),
            Map.entry("gia-loc", """
                    Quê hương Yết Kiêu :: Gia Lộc là quê của Yết Kiêu – gia tướng của Hưng Đạo Đại Vương, nổi tiếng tài bơi lặn, đục thuyền giặc trong kháng chiến chống Nguyên Mông. Đền thờ ông (đền Quát) ở xã Yết Kiêu là nơi tưởng niệm danh tướng.
                    Nghề khắc ván in :: Làng Liễu Tràng, Hồng Lục (Gia Lộc) là cái nôi của nghề khắc ván in sách cổ, thờ tổ nghề Lương Như Hộc. Thợ khắc chữ của kinh kỳ xưa phần lớn có quê gốc ở đây.
                    Di tích :: Đền Đươi được xếp hạng di tích lịch sử cấp quốc gia (1991); nhiều đình, chùa, miếu làng còn lưu giữ nghệ thuật kiến trúc gỗ truyền thống.
                    Danh nhân thời hiện đại :: Gia Lộc là quê hương của đồng chí Lê Thanh Nghị, nguyên Phó Thủ tướng Chính phủ.
                    Vùng rau màu :: Gia Lộc nổi tiếng với nghề trồng rau màu, cây vụ đông; làng da giày Tam Lâm cũng là nghề phụ quen thuộc của huyện.
                    """),
            Map.entry("kim-thanh", """
                    Vùng đất ven sông :: Kim Thành nằm giữa các con sông Rạng, Kinh Môn, Lai Vu – vùng phù sa màu mỡ ở phía đông tỉnh, giáp thành phố Hải Phòng. Từ năm 1979 đến 1996, Kim Thành cùng Kinh Môn hợp thành huyện Kim Môn.
                    Di tích tiêu biểu :: Huyện có nhiều công trình kiến trúc tôn giáo được xếp hạng di tích quốc gia như chùa Muống, quần thể đình – chùa Dưỡng Thái và chùa Cảnh Linh (chùa Cả), đình Kiên Lao, cụm di tích đình Lương Xá với các tháp đài sen, chùa Linh Quang.
                    Lễ hội làng :: Lễ hội chùa Muống diễn ra vào tháng Ba âm lịch; quần thể Dưỡng Thái có hội làng với lễ rước truyền thống; nhiều làng như Kim Lộc (Kim Anh) mở hội đầu xuân từ tháng Giêng.
                    Cửa ngõ giao thương :: Quốc lộ 5 và tuyến đường sắt Hà Nội – Hải Phòng chạy qua huyện; nhờ vị trí trên trục Hà Nội – Hải Phòng, thị trấn Phú Thái sớm trở thành nơi buôn bán, trung chuyển hàng hoá.
                    Sản vật :: Bên cạnh lúa, Kim Thành có nghề trồng cây ăn quả, nổi tiếng với vải sớm.
                    """),
            Map.entry("nam-sach", """
                    Dấu ấn lịch sử :: Nam Sách là tên vùng đất có từ thời Trần (lộ Nam Sách), từng là trung tâm của cả một vùng rộng lớn phía bắc xứ Đông, nằm bên các con sông Thái Bình, Kinh Thầy.
                    Lưỡng quốc Trạng nguyên :: Mạc Đĩnh Chi (làng Lũng Động, xã Nam Tân) đỗ Trạng nguyên năm 1304 đời Trần Anh Tông, nổi tiếng với tài ứng đối khi đi sứ phương Bắc. Đền thờ Mạc Đĩnh Chi ở quê hương ông.
                    Gốm Chu Đậu :: Làng Chu Đậu (Thái Tân) là trung tâm sản xuất gốm men lam nổi tiếng thế kỷ XIV – XVII. Chiếc bình gốm lưu tại bảo tàng Topkapi (Thổ Nhĩ Kỳ) có dòng chữ ghi người thợ Bùi Thị Hý, năm Thái Hoà thứ 8 (1450); nhiều đồ gốm Chu Đậu được trục vớt từ con tàu đắm ở Cù Lao Chàm. Nghề gốm được khôi phục từ cuối thế kỷ XX.
                    Văn hoá làng :: Nhiều đình, chùa cổ cùng các lễ hội làng đầu xuân vẫn được duy trì ở các xã ven sông.
                    """),
            Map.entry("ninh-giang", """
                    Quê hương họ Khúc :: Ninh Giang thuộc đất Hồng Châu xưa, quê của Khúc Thừa Dụ – người năm 905 nhân lúc nhà Đường suy yếu đã giành quyền tự chủ, mở đầu cho thời kỳ tự chủ của dân tộc. Đền thờ Khúc Thừa Dụ ở xã Kiến Quốc.
                    Đền Tranh :: Đền bên sông Luộc thờ Quan lớn Tuần Tranh, là một trong những ngôi đền nổi tiếng của tín ngưỡng thờ Mẫu vùng đồng bằng Bắc Bộ. Lễ hội đền Tranh được ghi danh Di sản văn hoá phi vật thể quốc gia.
                    Đình Trịnh Xuyên :: Lễ hội truyền thống đình Trịnh Xuyên cũng được ghi danh Di sản văn hoá phi vật thể quốc gia, là một trong những lễ hội làng tiêu biểu của huyện.
                    Múa rối nước Hồng Phong :: Phường rối nước Hồng Phong là một trong những phường rối nước truyền thống của Hải Dương, biểu diễn trên ao làng trong các dịp lễ hội.
                    Bánh gai Ninh Giang :: Bánh gai làm từ lá gai, gạo nếp, nhân đậu xanh, dừa, thịt mỡ – món quà nổi tiếng được nhiều du khách tìm mua khi qua Ninh Giang.
                    """),
            Map.entry("thanh-ha", """
                    Vùng đất phù sa :: Thanh Hà nằm giữa các con sông Thái Bình, Rạng, Văn Úc, đất phù sa và nước lợ pha ngọt tạo nên một vùng cây ăn quả lâu đời của Bắc Bộ.
                    Cây vải tổ :: Cây vải tổ ở xã Thanh Sơn được coi là cây vải thiều đầu tiên của vùng, được đưa về trồng từ thế kỷ XIX; từ đây giống vải lan khắp Thanh Hà và các tỉnh miền Bắc. Vải thiều Thanh Hà đã được bảo hộ chỉ dẫn địa lý.
                    Múa rối nước Thanh Hải :: Phường rối nước Thanh Hải là một phường rối nước dân gian lâu đời, vẫn duy trì biểu diễn các tích trò truyền thống trong các dịp lễ, tết.
                    Văn hoá miệt vườn :: Mùa vải (tháng 5 – 6) là thời điểm du khách về Thanh Hà tham quan vườn, thưởng thức và mua vải tại gốc; nhiều xã phát triển du lịch sinh thái miệt vườn.
                    """),
            Map.entry("thanh-mien", """
                    Vùng quê thuần nông :: Thanh Miện nằm ở phía tây nam tỉnh, giáp Hưng Yên và Thái Bình, là vùng đồng bằng chiêm trũng với nghề trồng lúa, chăn nuôi truyền thống.
                    Nghè – chùa Gia Cốc :: Cụm di tích ở xã Tứ Cường thờ Thái sư Lê Trung Hoa thời Lý, được nhân dân tôn làm Thành hoàng làng; được xếp hạng di tích quốc gia năm 1993. Lễ hội diễn ra khoảng mùng 10 tháng Ba âm lịch với lễ tế, lễ rước và các trò chơi dân gian.
                    Đình, chùa làng :: Nhiều đình, chùa đã được xếp hạng như đình – chùa Vô Hối, đình – chùa Phí Xá; hội đình Thủ Pháp có lễ rước kiệu Tản Viên Sơn Thánh.
                    Làng nghề :: Huyện có các nghề truyền thống như bánh đa (Hội Yên – Chi Lăng Nam, Đào Lâm – Đoàn Tùng, Tào Khê – Chi Lăng Bắc), đan lát Đan Giáp, thêu tranh và móc sợi La Ngoại, quấn thừng Nại Trì.
                    Nguyễn Lương Bằng :: Thanh Miện là quê hương của đồng chí Nguyễn Lương Bằng (1904 – 1979), nhà hoạt động cách mạng lão thành, nguyên Phó Chủ tịch nước.
                    Đảo Cò Chi Lăng Nam :: Khu sinh thái đảo cò giữa hồ là nơi cư trú của hàng chục nghìn con cò, vạc và chim nước – danh thắng tự nhiên độc đáo của tỉnh.
                    """),
            Map.entry("tu-ky", """
                    Vùng đất cổ ven sông :: Tứ Kỳ nằm giữa sông Thái Bình và sông Luộc. Trống đồng Hữu Chung tìm thấy ở xã Hà Thanh, có niên đại khoảng 2.100 – 2.300 năm, cho thấy người Việt cổ đã sinh sống ở đây từ rất sớm.
                    Mùa rươi :: Rươi Tứ Kỳ xuất hiện theo con nước khoảng tháng Chín, tháng Mười âm lịch (“tháng Chín đôi mươi, tháng Mười mồng năm”). Chả rươi, rươi kho, mắm rươi là những món đặc sản gắn với tên huyện; huyện còn phát triển mô hình lúa hữu cơ kết hợp khai thác rươi, cáy.
                    Hội pháo đất :: Lễ hội pháo đất ở Minh Đức diễn ra vào tháng Ba âm lịch với nghi thức cầu sấm, cầu mưa – nét sinh hoạt văn hoá của cư dân nông nghiệp lúa nước.
                    Đình, chùa :: Nhiều đình, chùa đã được xếp hạng di tích như chùa Sùng Khánh (Ngọc Kỳ), chùa Khánh Vân (An Thanh), chùa An Quý (Nguyên Giáp), đình An Nhân, đình Thượng Sơn, đình – chùa Quan Lộc.
                    Làng nghề :: Huyện có 11 làng nghề được tỉnh công nhận như rèn Kiêm Tân, thêu Xuân Nẻo cùng các nghề chiếu cói, đan mây tre, mộc.
                    """));

    /** Nội dung các phiên bản trước: nếu dữ liệu còn đúng như cũ (chưa ai sửa) thì cập nhật lên bản mới. */
    public static final Map<String, String> PREVIOUS = Map.of(
            "kim-thanh", """
                    Vùng đất ven sông :: Kim Thành nằm giữa các con sông Rạng, Kinh Môn, Lai Vu – vùng phù sa màu mỡ ở phía đông tỉnh, giáp thành phố Hải Phòng. Từ năm 1979 đến 1996, Kim Thành cùng Kinh Môn hợp thành huyện Kim Môn.
                    Cửa ngõ giao thương :: Quốc lộ 5 và tuyến đường sắt Hà Nội – Hải Phòng chạy qua huyện; nhờ vị trí trên trục Hà Nội – Hải Phòng, thị trấn Phú Thái sớm trở thành nơi buôn bán, trung chuyển hàng hoá.
                    Văn hoá làng :: Hệ thống đình, chùa, miếu làng gắn với tín ngưỡng thờ Thành hoàng và các vị tướng thời Trần – nét chung của vùng đất xứ Đông từng là hậu phương trong các cuộc kháng chiến chống Nguyên Mông.
                    Sản vật :: Bên cạnh lúa, Kim Thành có nghề trồng cây ăn quả, nổi tiếng với vải sớm.
                    """,
            "thanh-mien", """
                    Vùng quê thuần nông :: Thanh Miện nằm ở phía tây nam tỉnh, giáp Hưng Yên và Thái Bình, là vùng đồng bằng chiêm trũng với nghề trồng lúa, chăn nuôi truyền thống.
                    Nguyễn Lương Bằng :: Thanh Miện là quê hương của đồng chí Nguyễn Lương Bằng (1904 – 1979), nhà hoạt động cách mạng lão thành, nguyên Phó Chủ tịch nước. Khu lưu niệm và các hoạt động tưởng niệm ông được tổ chức tại quê nhà.
                    Đảo Cò Chi Lăng Nam :: Khu sinh thái đảo cò rộng khoảng 31 ha giữa hồ, là nơi cư trú của hàng chục nghìn con cò, vạc và chim nước – danh thắng tự nhiên độc đáo của tỉnh.
                    Văn hoá làng :: Các làng quê Thanh Miện còn lưu giữ nhiều đình, chùa, miếu, nghề thủ công phụ và những lễ hội làng đầu xuân.
                    """,
            "tu-ky", """
                    Vùng đất ven sông :: Tứ Kỳ nằm giữa sông Thái Bình và sông Luộc, có vùng đất bãi, ruộng ven sông nước lợ – môi trường để con rươi sinh sống.
                    Mùa rươi :: Rươi Tứ Kỳ xuất hiện theo con nước khoảng tháng Chín, tháng Mười âm lịch (“tháng Chín đôi mươi, tháng Mười mồng năm”). Chả rươi, rươi kho, mắm rươi là những món đặc sản gắn với tên huyện; huyện còn phát triển mô hình lúa hữu cơ kết hợp rươi.
                    Làng nghề :: Huyện có nhiều làng nghề được công nhận như rèn Kiêm Tân, thêu Xuân Nẻo cùng các nghề chiếu cói, đan mây tre, mộc.
                    Văn hoá làng :: Hệ thống đình, đền, chùa làng và các lễ hội đầu xuân vẫn là nơi sinh hoạt cộng đồng của người dân ven sông.
                    """,
            "tp-hai-duong", """
                    Dấu ấn lịch sử :: Năm 1804, trấn lỵ Hải Dương được dời từ Mao Điền (Cẩm Giàng) về đất Hàn Giang bên sông Thái Bình; thành Hải Dương được xây dựng, từ đó hình thành đô thị mà người dân quen gọi là Thành Đông – “thành phía đông” của kinh thành Thăng Long.
                    Đô thị và chợ búa :: Nằm ở nơi giao nhau của đường thuỷ (sông Thái Bình, sông Sặt) và đường bộ, Thành Đông sớm trở thành nơi buôn bán sầm uất của xứ Đông; chợ Con, chợ Hội cùng các dãy phố cũ quanh thành là chứng tích của đô thị thương mại này.
                    Di tích tiêu biểu :: Dấu tích thành cổ Hải Dương (thời Nguyễn), khu vực hồ Bạch Đằng – công viên trung tâm cùng hệ thống đình, chùa trong các phường cũ và các xã mới sáp nhập từ Nam Sách, Gia Lộc, Tứ Kỳ, Cẩm Giàng.
                    Ẩm thực :: Bánh đậu xanh là món quà gắn liền với tên gọi Hải Dương; bên cạnh đó là bánh gai, bánh đa, các món ăn đường phố của một đô thị trung tâm tỉnh.
                    Đời sống văn hoá :: Là trung tâm văn hoá của tỉnh, nơi đặt nhà hát, bảo tàng, thư viện tỉnh và quảng trường Thống Nhất – nơi diễn ra các lễ kỷ niệm, hoạt động nghệ thuật lớn.
                    """);

    private final DistrictRepository districtRepository;

    public DistrictCultureSync(DistrictRepository districtRepository) {
        this.districtRepository = districtRepository;
    }

    @Transactional
    public void sync() {
        districtRepository.findAll().forEach(d -> {
            String text = CULTURE.get(d.getSlug());
            // Chỉ điền khi còn trống – không ghi đè nội dung quản trị viên đã sửa
            String old = PREVIOUS.get(d.getSlug());
            boolean untouched = d.getCulture() == null || d.getCulture().isBlank()
                    || (old != null && old.strip().equals(d.getCulture().strip()));
            if (text != null && untouched) {
                d.setCulture(text.strip());
            }
        });
    }
}
