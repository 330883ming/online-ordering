package com.sky.vo;

import com.sky.entity.OrderDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminOrderVO {

    private Long id;
    private String number;
    private Integer status;
    private Long userId;
    private LocalDateTime orderTime;
    private BigDecimal amount;
    private String phone;
    private String consignee;
    private String address;
    private List<OrderDetail> orderDetailList;
    private String orderDishes;
    private Boolean canCancel;
    private Boolean canConfirm;
    private Boolean canReject;
    private Boolean canDelivery;
    private Boolean canComplete;
    private List<String> operations;
    private Boolean showCancel;
    private Boolean showConfirm;
    private Boolean showReject;
    private Boolean showDelivery;
    private Boolean showComplete;
    private Integer orderType;
    private String tableNumber;
    private List<ActionButton> actionButtons;
}