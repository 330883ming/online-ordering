package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentVO implements Serializable {

    private Long id;

    private Long orderId;

    private Long userId;

    private Integer rating;

    private String content;

    private LocalDateTime createTime;

    //用户名
    private String userName;
}
