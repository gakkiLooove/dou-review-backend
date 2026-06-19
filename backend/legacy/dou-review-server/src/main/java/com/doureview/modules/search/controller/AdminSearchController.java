package com.doureview.modules.search.controller;

import com.doureview.common.api.Result;
import com.doureview.modules.search.service.SearchIndexService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/search")
public class AdminSearchController {

    private final SearchIndexService searchIndexService;

    public AdminSearchController(SearchIndexService searchIndexService) {
        this.searchIndexService = searchIndexService;
    }

    @PostMapping("/reindex")
    public Result<Void> reindex() {
        searchIndexService.rebuildAll();
        return Result.success(null);
    }
}
