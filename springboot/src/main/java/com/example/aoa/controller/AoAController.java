package com.example.aoa.controller;

import com.example.aoa.commom.Result;
import com.example.aoa.entity.dto.AoARequestDTO;
import com.example.aoa.entity.vo.AoAResponseVO;
import com.example.aoa.service.AoAService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * AoA 控制器
 */
@CrossOrigin
@RestController
@RequestMapping("/api/aoa")
@RequiredArgsConstructor
public class AoAController {

    private final AoAService aoaService;

    /**
     * 测试接口
     */
    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("AoA backend start success");
    }

    /**
     * AoA 方向估计接口
     * 当前由用户手动输入 IQ 数据
     * 后续设备接收完成后，只需要替换输入来源即可
     */
    @PostMapping("/estimate")
    public Result<AoAResponseVO> estimate(@RequestBody AoARequestDTO request) {
        AoAResponseVO response = aoaService.estimate(request);
        return Result.success(response);
    }
}