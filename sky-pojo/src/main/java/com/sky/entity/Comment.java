package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户评论
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    //订单id
    private Long orderId;

    //用户id
    private Long userId;

    //评分 1-5
    private Integer rating;

    //评论内容
    private String content;

    //评论时间
    private LocalDateTime createTime;

    //更新时间
    private LocalDateTime updateTime;
}
