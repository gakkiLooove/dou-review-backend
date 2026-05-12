package com.doureview.modules.search.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.search.vo.SearchResultVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user/search")
public class SearchController {

    @GetMapping
    public Result<List<SearchResultVO>> search(@RequestParam String keyword) {
        return Result.success(List.of(
                new SearchResultVO("movie", 1L, keyword + " - movie"),
                new SearchResultVO("review", 1L, keyword + " - review")
        ));
    }
}
