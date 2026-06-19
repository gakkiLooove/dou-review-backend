package com.doureview.modules.search.service;

import com.doureview.modules.search.dto.SearchQueryDTO;
import com.doureview.modules.search.vo.SearchResultVO;

import java.util.List;

public interface SearchService {

    List<SearchResultVO> search(SearchQueryDTO dto);
}
