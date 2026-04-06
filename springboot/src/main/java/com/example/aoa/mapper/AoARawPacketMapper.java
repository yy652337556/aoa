package com.example.aoa.mapper;

import com.example.aoa.entity.pojo.AoARawPacket;
import org.apache.ibatis.annotations.Mapper;


public interface AoARawPacketMapper {

    /**
     * 插入原始请求数据
     */
    int insert(AoARawPacket rawPacket);
}