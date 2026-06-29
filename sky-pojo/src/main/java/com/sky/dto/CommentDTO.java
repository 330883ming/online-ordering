package com.sky.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class CommentDTO implements Serializable {

    //订单id
    private Long orderId;

    //评分 1-5
    private Integer rating;

    //评论内容
    private String content;
}
