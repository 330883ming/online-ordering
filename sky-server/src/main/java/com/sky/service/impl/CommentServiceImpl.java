package com.sky.service.impl;

import com.sky.constant.MessageConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CommentDTO;
import com.sky.entity.Comment;
import com.sky.entity.Orders;
import com.sky.exception.OrderBusinessException;
import com.sky.mapper.CommentMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.result.PageResult;
import com.sky.service.CommentService;
import com.sky.vo.CommentVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public void submitComment(CommentDTO commentDTO) {
        Long userId = BaseContext.getCurrentId();
        log.info("用户发表评论，userId={}, orderId={}", userId, commentDTO.getOrderId());

        // 校验订单是否存在且属于当前用户
        Orders order = orderMapper.getById(commentDTO.getOrderId());
        if (order == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }
        if (!order.getUserId().equals(userId)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        // 只有已完成的订单才能评论
        if (!order.getStatus().equals(Orders.COMPLETED)) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }
        // 已评论过的订单不能重复评论
        Comment existing = commentMapper.getByOrderId(commentDTO.getOrderId());
        if (existing != null) {
            throw new OrderBusinessException("该订单已评论过");
        }

        Comment comment = Comment.builder()
                .orderId(commentDTO.getOrderId())
                .userId(userId)
                .rating(commentDTO.getRating())
                .content(commentDTO.getContent())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        commentMapper.insert(comment);
        log.info("评论发表成功，commentId={}", comment.getId());
    }

    @Override
    public CommentVO getByOrderId(Long orderId) {
        Comment comment = commentMapper.getByOrderId(orderId);
        if (comment == null) {
            return null;
        }
        CommentVO commentVO = new CommentVO();
        BeanUtils.copyProperties(comment, commentVO);
        // 设置用户名
        if (comment.getUserId() != null) {
            com.sky.entity.User user = userMapper.getById(comment.getUserId());
            if (user != null) {
                commentVO.setUserName(user.getName());
            }
        }
        return commentVO;
    }

    @Override
    public PageResult pageQueryByUserId(int page, int pageSize) {
        Long userId = BaseContext.getCurrentId();
        int start = (page - 1) * pageSize;
        List<Comment> comments = commentMapper.listByUserId(userId);
        List<CommentVO> commentVOList = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(comment, commentVO);
            commentVOList.add(commentVO);
        }
        return new PageResult((long) commentVOList.size(), commentVOList);
    }

    @Override
    public PageResult pageQueryAll(int page, int pageSize) {
        int start = (page - 1) * pageSize;
        List<Comment> comments = commentMapper.pageQuery(start, pageSize);
        Integer total = commentMapper.count();
        List<CommentVO> commentVOList = new ArrayList<>();
        for (Comment comment : comments) {
            CommentVO commentVO = new CommentVO();
            BeanUtils.copyProperties(comment, commentVO);
            // 设置用户名
            if (comment.getUserId() != null) {
                com.sky.entity.User user = userMapper.getById(comment.getUserId());
                if (user != null) {
                    commentVO.setUserName(user.getName());
                }
            }
            commentVOList.add(commentVO);
        }
        return new PageResult((long) total, commentVOList);
    }
}
