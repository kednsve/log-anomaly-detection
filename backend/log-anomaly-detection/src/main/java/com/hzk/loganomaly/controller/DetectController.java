package com.hzk.loganomaly.controller;

import com.hzk.loganomaly.common.Result;
import com.hzk.loganomaly.common.exception.BusinessException;
import com.hzk.loganomaly.dto.DetectDTO;
import com.hzk.loganomaly.model.ModelDetectClient;
import com.hzk.loganomaly.service.DetectService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detect")
@RequiredArgsConstructor
public class DetectController {
    private final DetectService detectService;
    private final ModelDetectClient modelDetectClient;

    @GetMapping("/online")
    public Result online(){
        modelDetectClient.checkOnline();
        return Result.success();
    }

    @PostMapping
    public Result run(@RequestBody DetectDTO detectDTO) {
        Long taskId = detectDTO.getId();

        if (taskId == null) {
            throw new BusinessException(400, "任务ID不能为空");
        }
        if (detectDTO.getMode() == null) {
            throw new BusinessException(400, "无效的检测模式");
        }
        switch (detectDTO.getMode()) {
            case RULE :
                detectService.claimRuleDetect(taskId);
                detectService.runRuleAsync(taskId);
                break;
            case MODEL :
                detectService.claimModelDetect(taskId);
                detectService.runModelAsync(taskId);
                break;
            case BOTH :
                detectService.claimDetectAll(taskId);
                detectService.runAllAsync(taskId);
                break;
            default:
                throw new BusinessException(400, "无效的检测模式");
        }
        return Result.success("检测已提交，正在后台执行", taskId);
    }
}
