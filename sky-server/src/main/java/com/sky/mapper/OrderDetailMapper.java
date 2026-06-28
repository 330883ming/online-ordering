package com.sky.mapper;

import com.sky.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderDetailMapper {

    void insertBatch(List<OrderDetail> orderDetailList);

    List<OrderDetail> listByOrderId(Long orderId);

    List<Map<String, Object>> getTop10(Map<String, Object> map);
}