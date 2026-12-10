package com.haiduong.controller;

import com.haiduong.model.Commune;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.CommuneRepository;
import com.haiduong.service.MergerService;
import com.haiduong.service.SchoolService;
import com.haiduong.service.SearchService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

/** Trang đối chiếu sáp nhập 2025 và trang chi tiết từng xã/phường/thị trấn (cũ). */
@Controller
public class MergerController {

    private final MergerService mergerService;
    private final CommuneRepository communeRepository;
    private final SchoolService schoolService;

    public MergerController(MergerService mergerService, CommuneRepository communeRepository,
                            SchoolService schoolService) {
        this.mergerService = mergerService;
        this.communeRepository = communeRepository;
        this.schoolService = schoolService;
    }

    @GetMapping("/sap-nhap")
    public String merger(Model model) {
        var groups = mergerService.getGroups();
        model.addAttribute("active", "huyen");
        model.addAttribute("groups", groups);
        model.addAttribute("oldTotal", communeRepository.count());
        model.addAttribute("wardCount", groups.stream().filter(g -> "Phường".equals(g.unit().type())).count());
        model.addAttribute("communeCount", groups.stream().filter(g -> "Xã".equals(g.unit().type())).count());
        model.addAttribute("pageDescription",
                "Bảng đối chiếu xã, phường, thị trấn của tỉnh Hải Dương (cũ) với xã, phường mới thuộc thành phố Hải Phòng từ ngày 01/7/2025.");
        return "merger";
    }

    @GetMapping("/xa/{code}")
    public String commune(@PathVariable String code, Model model) {
        Commune commune = communeRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var links = mergerService.linksOf(commune);
        model.addAttribute("active", "huyen");
        model.addAttribute("commune", commune);
        model.addAttribute("links", links);
        model.addAttribute("siblings", links.stream()
                .map(l -> new Sibling(l.unit(), l.partial(), mergerService.partsOf(l.unit().code(), commune))).toList());
        model.addAttribute("schools", schoolsNamedAfter(commune));
        model.addAttribute("neighbours", communeRepository.findByDistrictOrderBySortOrderAsc(commune.getDistrict())
                .stream().filter(c -> !c.getId().equals(commune.getId())).toList());
        model.addAttribute("pageDescription", commune.getFullName() + ", " + commune.getDistrict().getFullName()
                + ", tỉnh Hải Dương (cũ)" + (links.isEmpty() ? "." : " – từ 01/7/2025 thuộc "
                + links.get(0).unit().getFullName() + ", thành phố Hải Phòng."));
        return "commune-detail";
    }

    /** Đơn vị mới và các xã cũ khác cùng nhập vào. */
    public record Sibling(MergerService.NewUnit unit, boolean partial, List<MergerService.Link> others) {
    }

    /** Trường trong cùng huyện mang tên xã (VD: "THCS Cẩm Thượng" ở phường Cẩm Thượng). */
    private List<School> schoolsNamedAfter(Commune commune) {
        String name = SearchService.normalize(commune.getName());
        List<School> result = new ArrayList<>();
        for (SchoolLevel level : SchoolLevel.values()) {
            for (School s : schoolService.findByDistrictAndLevel(commune.getDistrict(), level)) {
                String n = SearchService.normalize(s.getName());
                if (n.endsWith(" " + name) || n.contains(" " + name + " ")) {
                    result.add(s);
                }
            }
        }
        return result;
    }
}
