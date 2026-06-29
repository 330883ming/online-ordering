package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersPaymentDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.dto.OrdersSubmitDTO;
import com.sky.entity.AddressBook;
import com.sky.entity.OrderDetail;
import com.sky.entity.Orders;
import com.sky.entity.ShoppingCart;
import com.sky.exception.AddressBookBusinessException;
import com.sky.exception.OrderBusinessException;
import com.sky.exception.ShoppingCartBusinessException;
import com.sky.mapper.AddressBookMapper;
import com.sky.mapper.OrderDetailMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.result.PageResult;
import com.sky.service.orderservice;
import com.sky.websocket.WebSocketService;
import com.sky.vo.ActionButton;
import com.sky.vo.AdminOrderVO;
import com.sky.vo.OrderPaymentVO;
import com.sky.vo.OrderSubmitVO;
import com.sky.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class OrederServiceImpl implements orderservice {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderDetailMapper orderDetailMapper;
    @Autowired
    private AddressBookMapper addressBookMapper;
    @Autowired
    private ShoppingCartMapper shoppingCartMapper;
    @Autowired
    private WebSocketService webSocketService;

    @Transactional
    public OrderSubmitVO sunmitorder(OrdersSubmitDTO ordersSubmitDTO) {
        ShoppingCart shoppingCart = new ShoppingCart();

        Long userId = BaseContext.getCurrentId();
        log.info("用户下单，userId={}", userId);
        shoppingCart.setUserId(userId);
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(shoppingCart);
        if (shoppingCartList == null || shoppingCartList.size() == 0) {
            throw new ShoppingCartBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }
        Orders orders = new Orders();
        BeanUtils.copyProperties(ordersSubmitDTO,orders);
        orders.setOrderTime(LocalDateTime.now());
        orders.setPayStatus(Orders.UN_PAID);
        orders.setStatus(Orders.PENDING_PAYMENT);
        orders.setNumber(String.valueOf(System.currentTimeMillis()));
        orders.setUserId(userId);

        // 堂食订单：不需要地址，使用餐桌编号
        if (ordersSubmitDTO.getOrderType() != null && ordersSubmitDTO.getOrderType().equals(Orders.DINE_IN)) {
            if (ordersSubmitDTO.getTableNumber() == null || ordersSubmitDTO.getTableNumber().trim().isEmpty()) {
                throw new OrderBusinessException(MessageConstant.TABLE_NUMBER_IS_NULL);
            }
            orders.setOrderType(Orders.DINE_IN);
            orders.setTableNumber(ordersSubmitDTO.getTableNumber());
            orders.setPhone("");
            orders.setConsignee("");
            orders.setAddress("");
        } else {
            // 外卖订单：需要地址
            orders.setOrderType(Orders.DELIVERY);
            AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
            if (addressBook == null) {
                throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_IS_NULL);
            }
            orders.setPhone(addressBook.getPhone());
            orders.setConsignee(addressBook.getConsignee());
            orders.setAddress(addressBook.getCityName() + addressBook.getDistrictName() + addressBook.getDetail());
        }

        orderMapper.insert(orders);

        List<OrderDetail> orderDetailList = new ArrayList<>();
        for (ShoppingCart cart : shoppingCartList) {
            OrderDetail orderDetail = new OrderDetail();
            BeanUtils.copyProperties(cart,orderDetail);
            orderDetail.setOrderId(orders.getId());
            orderDetailList.add(orderDetail);
        }

        orderDetailMapper.insertBatch(orderDetailList);
        shoppingCartMapper.deleteByUserId(userId);

        OrderSubmitVO orderSubmitVO = OrderSubmitVO.builder()
        .id(orders.getId())
        .orderNumber(orders.getNumber())
        .orderTime(orders.getOrderTime())
        .orderAmount(orders.getAmount())
        .orderType(orders.getOrderType())
        .tableNumber(orders.getTableNumber())
        .build();
        return orderSubmitVO;
    }

    @Override
    public OrderPaymentVO payment(OrdersPaymentDTO ordersPaymentDTO) {
        String orderNumber = ordersPaymentDTO.getOrderNumber();
        orderMapper.updateStatusByNumber(orderNumber, Orders.PAID, Orders.TO_BE_CONFIRMED);

        try {
            Orders order = orderMapper.getByNumber(orderNumber);
            webSocketService.sendOrderMessage(order);
        } catch (Exception e) {
            log.error("发送来单提醒失败：{}", e.getMessage());
        }

        OrderPaymentVO orderPaymentVO = OrderPaymentVO.builder()
                .nonceStr("abc123")
                .paySign("success")
                .timeStamp(String.valueOf(System.currentTimeMillis() / 1000))
                .signType("RSA")
                .packageStr("prepay_id=simulated_payment_success")
                .build();
        
        return orderPaymentVO;
    }

    @Override
    public List<Orders> listHistoryOrders(Long userId) {
        log.info("查询历史订单，userId={}", userId);
        List<Orders> ordersList = orderMapper.listByUserId(userId);
        log.info("查询到订单数量：{}", ordersList != null ? ordersList.size() : 0);
        
        if (ordersList != null && !ordersList.isEmpty()) {
            for (Orders orders : ordersList) {
                List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orders.getId());
                orders.setOrderDetailList(orderDetailList);
            }
        }
        
        return ordersList;
    }

    @Override
    public List<OrderVO> listHistoryOrdersVO(Long userId) {
        log.info("查询历史订单VO，userId={}", userId);
        List<Orders> ordersList = orderMapper.listByUserId(userId);
        log.info("查询到订单数量：{}", ordersList != null ? ordersList.size() : 0);
        
        List<OrderVO> orderVOList = new ArrayList<>();
        
        if (ordersList != null && !ordersList.isEmpty()) {
            for (Orders orders : ordersList) {
                OrderVO orderVO = new OrderVO();
                BeanUtils.copyProperties(orders, orderVO);
                
                List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orders.getId());
                orderVO.setOrderDetailList(orderDetailList);
                
                StringBuilder orderDishes = new StringBuilder();
                for (int i = 0; i < orderDetailList.size(); i++) {
                    OrderDetail detail = orderDetailList.get(i);
                    if (i > 0) {
                        orderDishes.append("，");
                    }
                    orderDishes.append(detail.getName());
                    if (detail.getDishFlavor() != null && !detail.getDishFlavor().isEmpty()) {
                        orderDishes.append("(").append(detail.getDishFlavor()).append(")");
                    }
                    orderDishes.append("x").append(detail.getNumber());
                }
                orderVO.setOrderDishes(orderDishes.toString());
                
                orderVOList.add(orderVO);
            }
        }
        
        return orderVOList;
    }

    @Override
    public Orders getOrderDetail(Long orderId) {
        Orders orders = orderMapper.getById(orderId);
        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orderId);
        orders.setOrderDetailList(orderDetailList);
        return orders;
    }

    @Override
    public void cancelOrder(OrdersCancelDTO ordersCancelDTO) {
        Long orderId = ordersCancelDTO.getId();
        Orders orders = orderMapper.getById(orderId);
        
        if (orders.getStatus() == Orders.PAID) {
            orders.setPayStatus(Orders.REFUND);
        }
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());
        
        orderMapper.update(orders);
    }

    @Override
    public void repeatOrder(Long orderId) {
        Orders orders = orderMapper.getById(orderId);
        List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orderId);
        
        Long userId = orders.getUserId();
        BaseContext.setCurrentId(userId);
        
        for (OrderDetail orderDetail : orderDetailList) {
            ShoppingCart shoppingCart = new ShoppingCart();
            BeanUtils.copyProperties(orderDetail, shoppingCart);
            shoppingCart.setUserId(userId);
            shoppingCart.setId(null);
            
            ShoppingCart existingCart = shoppingCartMapper.getByDishIdAndUserId(orderDetail.getDishId(), userId);
            if (existingCart != null) {
                existingCart.setNumber(existingCart.getNumber() + orderDetail.getNumber());
                shoppingCartMapper.updateById(existingCart);
            } else {
                shoppingCartMapper.insert(shoppingCart);
            }
        }
    }

    @Override
    public List<Orders> searchOrders(OrdersPageQueryDTO ordersPageQueryDTO) {
        Map<String, Object> map = new HashMap<>();
        map.put("number", ordersPageQueryDTO.getNumber());
        map.put("phone", ordersPageQueryDTO.getPhone());
        map.put("consignee", ordersPageQueryDTO.getConsignee());
        map.put("status", ordersPageQueryDTO.getStatus());
        map.put("beginTime", ordersPageQueryDTO.getBeginTime());
        map.put("endTime", ordersPageQueryDTO.getEndTime());
        map.put("orderType", ordersPageQueryDTO.getOrderType());

        return orderMapper.search(map);
    }

    @Override
    public PageResult pageQuery(OrdersPageQueryDTO ordersPageQueryDTO) {
        Map<String, Object> map = new HashMap<>();
        map.put("number", ordersPageQueryDTO.getNumber());
        map.put("phone", ordersPageQueryDTO.getPhone());
        map.put("consignee", ordersPageQueryDTO.getConsignee());
        map.put("status", ordersPageQueryDTO.getStatus());
        map.put("beginTime", ordersPageQueryDTO.getBeginTime());
        map.put("endTime", ordersPageQueryDTO.getEndTime());
        map.put("orderType", ordersPageQueryDTO.getOrderType());

        int page = ordersPageQueryDTO.getPage();
        int pageSize = ordersPageQueryDTO.getPageSize();
        int start = (page - 1) * pageSize;
        map.put("start", start);
        map.put("pageSize", pageSize);

        List<Orders> records = orderMapper.pageQuery(map);
        Integer total = orderMapper.count(map);

        return new PageResult(total, records);
    }

    @Override
    public PageResult pageQueryAdmin(OrdersPageQueryDTO ordersPageQueryDTO) {
        Map<String, Object> map = new HashMap<>();
        map.put("number", ordersPageQueryDTO.getNumber());
        map.put("phone", ordersPageQueryDTO.getPhone());
        map.put("consignee", ordersPageQueryDTO.getConsignee());
        map.put("status", ordersPageQueryDTO.getStatus());
        map.put("beginTime", ordersPageQueryDTO.getBeginTime());
        map.put("endTime", ordersPageQueryDTO.getEndTime());
        map.put("orderType", ordersPageQueryDTO.getOrderType());

        int page = ordersPageQueryDTO.getPage();
        int pageSize = ordersPageQueryDTO.getPageSize();
        int start = (page - 1) * pageSize;
        map.put("start", start);
        map.put("pageSize", pageSize);

        List<Orders> ordersList = orderMapper.pageQuery(map);
        Integer total = orderMapper.count(map);

        List<AdminOrderVO> adminOrderVOList = new ArrayList<>();
        for (Orders orders : ordersList) {
            AdminOrderVO adminOrderVO = new AdminOrderVO();
            BeanUtils.copyProperties(orders, adminOrderVO);

            List<OrderDetail> orderDetailList = orderDetailMapper.listByOrderId(orders.getId());
            adminOrderVO.setOrderDetailList(orderDetailList);

            StringBuilder orderDishes = new StringBuilder();
            for (int i = 0; i < orderDetailList.size(); i++) {
                OrderDetail detail = orderDetailList.get(i);
                if (i > 0) {
                    orderDishes.append("，");
                }
                orderDishes.append(detail.getName());
                if (detail.getDishFlavor() != null && !detail.getDishFlavor().isEmpty()) {
                    orderDishes.append("(").append(detail.getDishFlavor()).append(")");
                }
                orderDishes.append("x").append(detail.getNumber());
            }
            adminOrderVO.setOrderDishes(orderDishes.toString());

            boolean isDineIn = orders.getOrderType() != null && orders.getOrderType().equals(Orders.DINE_IN);

            boolean cancelable = canCancel(orders.getStatus());
            boolean confirmable = canConfirm(orders.getStatus());
            boolean rejectable = canReject(orders.getStatus());
            // 外卖订单才显示派送按钮
            boolean deliverable = !isDineIn && canDelivery(orders.getStatus());
            // 外卖订单才显示完成按钮（堂食在接单时已直接完成）
            boolean completable = !isDineIn && canComplete(orders.getStatus());

            adminOrderVO.setCanCancel(cancelable);
            adminOrderVO.setCanConfirm(confirmable);
            adminOrderVO.setCanReject(rejectable);
            adminOrderVO.setCanDelivery(deliverable);
            adminOrderVO.setCanComplete(completable);

            adminOrderVO.setShowCancel(cancelable);
            adminOrderVO.setShowConfirm(confirmable);
            adminOrderVO.setShowReject(rejectable);
            adminOrderVO.setShowDelivery(deliverable);
            adminOrderVO.setShowComplete(completable);

            List<String> operations = new ArrayList<>();
            List<ActionButton> actionButtons = new ArrayList<>();

            if (cancelable) {
                operations.add("cancel");
                actionButtons.add(ActionButton.builder().text("取消").action("cancel").color("red").build());
            }
            if (confirmable) {
                operations.add("confirm");
                String confirmText = isDineIn ? "接单(堂食)" : "接单";
                actionButtons.add(ActionButton.builder().text(confirmText).action("confirm").color("green").build());
            }
            if (rejectable) {
                operations.add("reject");
                actionButtons.add(ActionButton.builder().text("拒单").action("reject").color("orange").build());
            }
            if (deliverable) {
                operations.add("delivery");
                actionButtons.add(ActionButton.builder().text("派送").action("delivery").color("blue").build());
            }
            if (completable) {
                operations.add("complete");
                actionButtons.add(ActionButton.builder().text("完成").action("complete").color("green").build());
            }

            adminOrderVO.setOperations(operations);
            adminOrderVO.setActionButtons(actionButtons);

            log.info("订单ID: {}, 状态: {}, 订单类型: {}, 可取消: {}, showCancel: {}, actionButtons: {}", orders.getId(), orders.getStatus(), orders.getOrderType(), cancelable, cancelable, actionButtons);

            adminOrderVOList.add(adminOrderVO);
        }

        return new PageResult(total, adminOrderVOList);
    }

    private boolean canCancel(Integer status) {
        return status == Orders.TO_BE_CONFIRMED || status == Orders.CONFIRMED;
    }

    private boolean canConfirm(Integer status) {
        return status == Orders.TO_BE_CONFIRMED;
    }

    private boolean canReject(Integer status) {
        return status == Orders.TO_BE_CONFIRMED;
    }

    private boolean canDelivery(Integer status) {
        return status == Orders.CONFIRMED;
    }

    private boolean canComplete(Integer status) {
        return status == Orders.DELIVERY_IN_PROGRESS;
    }

    @Override
    public Integer countByStatus(Integer status) {
        return orderMapper.countByStatus(status);
    }

    @Override
    public List<Orders> listOrdersByStatus(Integer status) {
        return orderMapper.listByStatus(status);
    }

    @Override
    public void confirmOrder(OrdersConfirmDTO ordersConfirmDTO) {
        // 先查询订单，判断是堂食还是外卖
        Orders existingOrder = orderMapper.getById(ordersConfirmDTO.getId());
        if (existingOrder == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        Orders orders;
        if (existingOrder.getOrderType() != null && existingOrder.getOrderType().equals(Orders.DINE_IN)) {
            // 堂食订单：接单后直接完成
            orders = Orders.builder()
                    .id(ordersConfirmDTO.getId())
                    .status(Orders.COMPLETED)
                    .checkoutTime(LocalDateTime.now())
                    .build();
        } else {
            // 外卖订单：接单后进入已接单状态
            orders = Orders.builder()
                    .id(ordersConfirmDTO.getId())
                    .status(Orders.CONFIRMED)
                    .build();
        }
        orderMapper.update(orders);
    }

    @Override
    public void rejectOrder(OrdersRejectionDTO ordersRejectionDTO) {
        Orders orders = orderMapper.getById(ordersRejectionDTO.getId());
        
        if (orders.getStatus() == Orders.DELIVERY_IN_PROGRESS) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        
        orders.setStatus(Orders.CANCELLED);
        orders.setRejectionReason(ordersRejectionDTO.getRejectionReason());
        
        if (orders.getPayStatus() == Orders.PAID) {
            orders.setPayStatus(Orders.REFUND);
        }
        
        orderMapper.update(orders);
    }

    @Override
    public void cancelOrderByAdmin(OrdersCancelDTO ordersCancelDTO) {
        Orders orders = orderMapper.getById(ordersCancelDTO.getId());
        
        if (orders.getStatus() == Orders.COMPLETED) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        
        orders.setStatus(Orders.CANCELLED);
        orders.setCancelReason(ordersCancelDTO.getCancelReason());
        orders.setCancelTime(LocalDateTime.now());
        
        if (orders.getPayStatus() == Orders.PAID) {
            orders.setPayStatus(Orders.REFUND);
        }
        
        orderMapper.update(orders);
    }

    @Override
    public void deliveryOrder(Long id) {
        Orders orders = Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .build();
        orderMapper.update(orders);
    }

    @Override
    public void completeOrder(Long id) {
        Orders orders = Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .checkoutTime(LocalDateTime.now())
                .build();
        orderMapper.update(orders);
    }

    @Override
    public void remindOrder(Long id) {
        Orders order = orderMapper.getById(id);
        if (order == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        
        try {
            webSocketService.sendRemindMessage(order.getId(), order.getNumber());
        } catch (Exception e) {
            log.error("发送催单提醒失败：{}", e.getMessage());
        }
    }
}