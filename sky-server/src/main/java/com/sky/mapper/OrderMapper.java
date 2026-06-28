package com.sky.mapper;

import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    void insert(Orders orders);

    void updateStatusByNumber(@Param("orderNumber") String orderNumber, @Param("payStatus") Integer payStatus, @Param("status") Integer status);

    List<Orders> listByUserId(Long userId);

    Orders getById(Long id);

    Orders getByNumber(String orderNumber);

    void update(Orders orders);

    List<Orders> search(Map<String, Object> map);

    Integer countByStatus(Integer status);

    List<Orders> listByStatus(Integer status);

    List<Orders> pageQuery(Map<String, Object> map);

    Integer count(Map<String, Object> map);

    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);

    Double sumByMap(Map<String, Object> map);

    Integer countByMap(Map<String, Object> map);
}