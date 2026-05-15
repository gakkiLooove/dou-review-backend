package com.doureview.modules.moderation.service;

import com.doureview.common.api.PageVO;
import com.doureview.modules.moderation.dto.DecideReportDTO;
import com.doureview.modules.moderation.dto.ReportQueryDTO;
import com.doureview.modules.moderation.entity.SensitiveWord;
import com.doureview.modules.moderation.vo.ReportVO;

import java.util.List;

public interface ModerationService {

    PageVO<ReportVO> queryReports(ReportQueryDTO dto);

    void decideReport(Long reportId, DecideReportDTO dto);

    List<SensitiveWord> querySensitiveWords();
}
