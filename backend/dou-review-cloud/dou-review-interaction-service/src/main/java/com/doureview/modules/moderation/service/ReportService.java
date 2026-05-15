package com.doureview.modules.moderation.service;

import com.doureview.modules.moderation.dto.CreateReportDTO;

public interface ReportService {

    Long createReport(CreateReportDTO dto);
}
