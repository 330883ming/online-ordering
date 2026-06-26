package com.sky.service;

import com.sky.dto.OrdersSubmitDTO;
import com.sky.vo.OrderSubmitVO;

public interface orderservice {
    /*
    * 提交订单
    * @param ordersSubmitDTO
    * @return
    * */
     OrderSubmitVO sunmitorder(OrdersSubmitDTO ordersSubmitDTO);

}
