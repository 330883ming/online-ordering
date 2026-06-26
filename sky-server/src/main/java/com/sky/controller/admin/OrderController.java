package com.sky.controller.admin;

import com.sky.dto.OrdersCancelDTO;
import com.sky.dto.OrdersConfirmDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.dto.OrdersRejectionDTO;
import com.sky.entity.Orders;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.orderservice;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController("adminOrderController")
@RequestMapping("/admin/order")
@Api(tags = "A端-订单管理接口")
@Slf4j
public class OrderController {

    @Autowired
    private orderservice orderService;

    @GetMapping("/conditionSearch")
    @ApiOperation("订单搜索")
    public Result<PageResult> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO){
        log.info("订单搜索：{}",ordersPageQueryDTO);
        PageResult pageResult = orderService.pageQueryAdmin(ordersPageQueryDTO);
        return Result.success(pageResult);
    }

    @GetMapping("/statistics")
    @ApiOperation("各个状态的订单数量统计")
    public Result<Map<String, Integer>> statistics(){
        log.info("订单数量统计");
        Map<String, Integer> statisticsMap = new HashMap<>();
        
        statisticsMap.put("pendingPayment", orderService.countByStatus(Orders.PENDING_PAYMENT));
        statisticsMap.put("toBeConfirmed", orderService.countByStatus(Orders.TO_BE_CONFIRMED));
        statisticsMap.put("confirmed", orderService.countByStatus(Orders.CONFIRMED));
        statisticsMap.put("deliveryInProgress", orderService.countByStatus(Orders.DELIVERY_IN_PROGRESS));
        statisticsMap.put("completed", orderService.countByStatus(Orders.COMPLETED));
        statisticsMap.put("cancelled", orderService.countByStatus(Orders.CANCELLED));
        
        return Result.success(statisticsMap);
    }

    @GetMapping("/details/{id}")
    @ApiOperation("查询订单详情")
    public Result<Orders> details(@PathVariable Long id){
        log.info("查询订单详情：{}",id);
        Orders orders = orderService.getOrderDetail(id);
        return Result.success(orders);
    }

    @PutMapping("/confirm")
    @ApiOperation("接单")
    public Result confirm(@RequestBody OrdersConfirmDTO ordersConfirmDTO){
        log.info("接单：{}",ordersConfirmDTO);
        orderService.confirmOrder(ordersConfirmDTO);
        return Result.success();
    }

    @PutMapping("/rejection")
    @ApiOperation("拒单")
    public Result rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO){
        log.info("拒单：{}",ordersRejectionDTO);
        orderService.rejectOrder(ordersRejectionDTO);
        return Result.success();
    }

    @PutMapping("/cancel")
    @ApiOperation("取消订单")
    public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO){
        log.info("取消订单：{}",ordersCancelDTO);
        orderService.cancelOrderByAdmin(ordersCancelDTO);
        return Result.success();
    }

    @PutMapping("/delivery/{id}")
    @ApiOperation("派送订单")
    public Result delivery(@PathVariable Long id){
        log.info("派送订单：{}",id);
        orderService.deliveryOrder(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @ApiOperation("完成订单")
    public Result complete(@PathVariable Long id){
        log.info("完成订单：{}",id);
        orderService.completeOrder(id);
        return Result.success();
    }

    @GetMapping("/list")
    @ApiOperation("根据状态查询订单列表")
    public Result<List<Orders>> list(@RequestParam Integer status){
        log.info("根据状态查询订单列表：{}",status);
        List<Orders> ordersList = orderService.listOrdersByStatus(status);
        return Result.success(ordersList);
    }
}