package com.hzk.loganomaly.controller;

import com.hzk.loganomaly.common.Result;
import com.hzk.loganomaly.dto.AccessLogDTO;
import com.hzk.loganomaly.entity.AccessLog;
import com.hzk.loganomaly.service.AccessLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/access-log")
public class AccessLogController {
    private final AccessLogService accessLogService;

    @GetMapping
    public Result list(AccessLogDTO accessLogDTO) {
        return Result.success(accessLogService.query(accessLogDTO));
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id,@RequestBody AccessLog accessLog) {
        accessLog.setId(id);
        if(accessLogService.getById(accessLog.getId())==null){
            return Result.error(404,"该日志不存在");
        }
        return Result.success(accessLogService.updateById(accessLog));
    }

}
