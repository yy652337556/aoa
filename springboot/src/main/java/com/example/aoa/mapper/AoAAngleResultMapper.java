package com.example.aoa.mapper;

import com.example.aoa.entity.pojo.AoAAngleResult;
import org.apache.ibatis.annotations.Mapper;


public interface AoAAngleResultMapper {

    /**
     * 插入 AoA 计算结果
     */
    int insert(AoAAngleResult angleResult);
}