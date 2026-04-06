package com.example.aoa.service;

import com.example.aoa.entity.dto.AoARequestDTO;
import com.example.aoa.entity.vo.AoAResponseVO;

/**
 * AoA 业务接口
 */
public interface AoAService {

    /**
     * 计算 AoA 方向角
     *
     * @param request 输入的 IQ 数据及阵列参数
     * @return 方向估计结果
     */
    AoAResponseVO estimate(AoARequestDTO request);
}