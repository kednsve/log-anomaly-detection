package com.hzk.loganomaly.controller;

import com.hzk.loganomaly.common.Result;
import com.hzk.loganomaly.dto.AlertDTO;
import com.hzk.loganomaly.entity.Alert;
import com.hzk.loganomaly.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/alert")
public class AlertController {
    private final AlertService alertService;

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id,@RequestBody Alert alert) {
        alert.setId(id);
        return Result.success(alertService.updateById(alert));
    }

    @GetMapping
    public Result list(AlertDTO alertDTO) {
        return Result.success(alertService.query(alertDTO));
    }
}
