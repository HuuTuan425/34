package com.haiduong.controller;

import com.haiduong.service.SearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Tìm kiếm chung toàn trang. */
@Controller
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/tim-kiem")
    public String search(@RequestParam(required = false) String q, Model model) {
        var groups = searchService.search(q);
        model.addAttribute("q", q == null ? "" : q.trim());
        model.addAttribute("groups", groups);
        model.addAttribute("total", groups.stream().mapToInt(SearchService.Group::total).sum());
        return "search";
    }
}
