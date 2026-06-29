package com.sky.websocket;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.sky.entity.Orders;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class WebSocketService {

    public void sendOrderMessage(Orders order) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "NEW_ORDER");
        message.put("orderId", order.getId());
        message.put("orderNumber", order.getNumber());
        message.put("userId", order.getUserId());
        message.put("status", order.getStatus());
        message.put("orderType", order.getOrderType());
        message.put("tableNumber", order.getTableNumber());

        log.info("发送来单提醒，订单号: {}, 订单类型: {}", order.getNumber(), order.getOrderType());
        WebSocketServer.sendMessageToAll(message);
    }

    public void sendRemindMessage(Long orderId, String orderNumber) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", "REMIND");
        message.put("orderId", orderId);
        message.put("orderNumber", orderNumber);
        
        log.info("发送催单提醒，订单号: {}", orderNumber);
        WebSocketServer.sendMessageToAll(message);
    }
}