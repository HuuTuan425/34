package com.haiduong.controller;

import com.haiduong.repository.CommuneRepository;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.service.CultureService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

/** sitemap.xml và robots.txt giúp Google tìm thấy các trang. */
@RestController
public class SitemapController {

    private final DistrictRepository districtRepository;
    private final CultureService cultureService;
    private final CommuneRepository communeRepository;

    public SitemapController(DistrictRepository districtRepository, CultureService cultureService,
                             CommuneRepository communeRepository) {
        this.communeRepository = communeRepository;
        this.districtRepository = districtRepository;
        this.cultureService = cultureService;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        List<String> paths = new ArrayList<>(List.of("/", "/tong-quan", "/dia-ly", "/lich-su", "/huyen",
                "/dac-san", "/du-lich", "/nhan-vat", "/truong-hoc",
                "/truong-hoc?level=THCS", "/truong-hoc?level=TIEU_HOC",
                "/le-hoi", "/thu-vien-anh", "/sap-nhap", "/gop-y", "/en",
                "/en/districts", "/en/people", "/en/history"));
        EnglishContent.DISTRICTS.forEach(d -> paths.add("/en/districts/" + d.slug()));
        communeRepository.findAll().forEach(c -> paths.add("/xa/" + c.getCode()));
        districtRepository.findAllByOrderBySortOrderAsc().forEach(d -> paths.add("/huyen/" + d.getSlug()));
        cultureService.getSpecialties().forEach(s -> paths.add("/dac-san/" + s.getId()));
        cultureService.getTouristSites().forEach(s -> paths.add("/du-lich/" + s.getId()));
        cultureService.getPeople().forEach(p -> paths.add("/nhan-vat/" + p.getId()));

        StringBuilder xml = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (String p : paths) {
            xml.append("  <url><loc>").append(base).append(p.replace("&", "&amp;")).append("</loc></url>\n");
        }
        return xml.append("</urlset>\n").toString();
    }

    @GetMapping(value = "/robots.txt", produces = MediaType.TEXT_PLAIN_VALUE)
    public String robots() {
        String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
        return "User-agent: *\nDisallow: /admin\nDisallow: /dang-nhap\nSitemap: " + base + "/sitemap.xml\n";
    }
}
