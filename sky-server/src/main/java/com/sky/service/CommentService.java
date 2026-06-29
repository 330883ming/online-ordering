package com.sky.service;

import com.sky.dto.CommentDTO;
import com.sky.result.PageResult;
import com.sky.vo.CommentVO;

public interface CommentService {

    /**
     * 用户发表评论
     */
    void submitComment(CommentDTO commentDTO);

    /**
     * 查询订单的评论
     */
    CommentVO getByOrderId(Long orderId);

    /**
     * 查询用户的评论列表
     */
    PageResult pageQueryByUserId(int page, int pageSize);

    /**
     * 管理端分页查询所有评论
     */
    PageResult pageQueryAll(int page, int pageSize);
}
