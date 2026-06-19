package com.doureview.modules.content.service;

import com.doureview.modules.content.dto.TmdbTopRatedImportDTO;
import com.doureview.modules.content.vo.MovieImportResultVO;

public interface MovieImportService {

    MovieImportResultVO importTmdbTopRated(TmdbTopRatedImportDTO dto);
}
