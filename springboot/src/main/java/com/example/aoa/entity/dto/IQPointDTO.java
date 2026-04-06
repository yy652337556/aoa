package com.example.aoa.entity.dto;

import lombok.Data;

/**
 * 单个 IQ 采样点
 */
@Data
public class IQPointDTO {

    /**
     * 同相分量 I
     * 用于构造复数信号 I + jQ
     */
    private Double i;

    /**
     * 正交分量 Q
     * 与 I 一起用于计算相位
     * 相位公式：phi = atan2(Q, I)
     */
    private Double q;
}