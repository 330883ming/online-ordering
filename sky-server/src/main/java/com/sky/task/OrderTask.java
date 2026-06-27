package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.sql.Time;
import java.time.LocalDateTime;
import java.util.List;

/*
* 订单定时任务,1.定时检查订单状态，
* */
@Component
@Slf4j
public class OrderTask {
    @Autowired
    private OrderMapper orderMapper;
    /*
    处理下单的方法
   */
   //每15分钟执行一次
    @Scheduled(cron = "0 15 0/1 * * ? ")

    public void processTimeoutOrder(){
        log.info("处理下单超时订单：{}", LocalDateTime.now());

        //处理下单超时订单
        LocalDateTime Time = LocalDateTime.now().plusMinutes(-15);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.PENDING_PAYMENT, Time);
        if(ordersList != null && ordersList.size() > 0){
            for (Orders orders : ordersList) {
                //更新订单状态
                Orders orders1 = Orders.builder()
                        .id(orders.getId())
                        .status(Orders.CANCELLED)
                        .cancelReason("订单支付超时，取消订单")
                        .cancelTime(LocalDateTime.now())
                        .build();
                orderMapper.update(orders1);
            }
        }
    }
    /*
    * 处理派送订单
    *
    *
    * */

    @Scheduled(cron = "0 0 1 * * ? ")// 每凌晨1点执行一次
    public void processDeliveryOrder(){
        log.info("处理派送订单：{}", LocalDateTime.now());
        LocalDateTime Time = LocalDateTime.now().plusMinutes(-60);
        List<Orders> ordersList = orderMapper.getByStatusAndOrderTimeLT(Orders.DELIVERY_IN_PROGRESS, Time);
        if(ordersList != null && !ordersList.isEmpty()){
          for (Orders orders : ordersList) {
              //更新订单状态
              Orders orders1 = Orders.builder()
                      .id(orders.getId())
                      .status(Orders.COMPLETED)
                      .deliveryTime(LocalDateTime.now())
                      .build();
              orderMapper.update(orders1);
          }
      }
    }
}