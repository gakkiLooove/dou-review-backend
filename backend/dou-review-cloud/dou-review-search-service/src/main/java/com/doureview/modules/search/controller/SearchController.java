package com.doureview.modules.search.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.search.dto.SearchQueryDTO;
import com.doureview.modules.search.service.SearchService;
import com.doureview.modules.search.vo.SearchResultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping
    public Result<List<SearchResultVO>> search(@ModelAttribute SearchQueryDTO dto) {
        return Result.success(searchService.search(dto));
    }
}
