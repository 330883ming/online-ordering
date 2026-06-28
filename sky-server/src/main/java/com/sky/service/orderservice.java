package com.sky.service;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.vo.AdminOrderVO;
import com.sky.vo.OrderVO;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;

import java.util.List;
import java.util.Map;

public interface orderservice {

    OrderSubmitVO sunmitorder(OrdersSubmitDTO ordersSubmitDTO);

    OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO);

    List<Orders> listHistoryOrders(Long userId);

    List<OrderVO> listHistoryOrdersVO(Long userId);

    Orders getOrderDetail(Long orderId);

    void cancelOrder(OrdersCancelDTO ordersCancelDTO);

    void repeatOrder(Long orderId);

    List<Orders> searchOrders(OrdersPageQueryDTO ordersPageQueryDTO);

    PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    PageResult pageQueryAdmin(OrdersPageQueryDTO ordersPageQueryDTO);

    Integer countByStatus(Integer status);

    List<Orders> listOrdersByStatus(Integer status);

    void confirmOrder(OrdersConfirmDTO ordersConfirmDTO);

    void rejectOrder(OrdersRejectionDTO ordersRejectionDTO);

    void cancelOrderByAdmin(OrdersCancelDTO ordersCancelDTO);

    void deliveryOrder(Long id);

    void completeOrder(Long id);

    void remindOrder(Long id);
}