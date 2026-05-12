package com.doureview.modules.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.doureview.common.api.PageVO;
import com.doureview.modules.admin.dto.OperationLogQueryDTO;
import com.doureview.modules.admin.entity.SysOperationLog;
import com.doureview.modules.admin.mapper.SysOperationLogMapper;
import com.doureview.modules.admin.service.AdminLogService;
import com.doureview.modules.admin.vo.OperationLogVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class AdminLogServiceImpl implements AdminLogService {

    private final SysOperationLogMapper sysOperationLogMapper;

    public AdminLogServiceImpl(SysOperationLogMapper sysOperationLogMapper) {
        this.sysOperationLogMapper = sysOperationLogMapper;
    }

    @Override
    public PageVO<OperationLogVO> queryOperationLogs(OperationLogQueryDTO dto) {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<SysOperationLog>()
                .eq(SysOperationLog::getIsDeleted, 0)
                .orderByDesc(SysOperationLog::getCreatedAt)
                .orderByDesc(SysOperationLog::getId);
        if (dto.getUserId() != null) {
            wrapper.eq(SysOperationLog::getUserId, dto.getUserId());
        }
        if (StringUtils.hasText(dto.getOperationType())) {
            wrapper.eq(SysOperationLog::getOperationType, dto.getOperationType().trim());
        }
        Page<SysOperationLog> page = sysOperationLogMapper.selectPage(new Page<>(safePageNo(dto.getPageNo()), safePageSize(dto.getPageSize())), wrapper);
        List<OperationLogVO> records = page.getRecords().stream()
                .map(log -> new OperationLogVO(
                        log.getId(),
                        log.getUserId(),
                        log.getOperationType(),
                        log.getRequestUri(),
                        log.getRequestMethod(),
                        log.getResponseCode(),
                        log.getTraceId(),
                        log.getCreatedAt()
                ))
                .toList();
        return new PageVO<>(page.getTotal(), records);
    }

    private long safePageNo(Integer pageNo) {
        return pageNo == null || pageNo < 1 ? 1 : pageNo;
    }

    private long safePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10;
        }
        return Math.min(pageSize, 100);
    }
}
