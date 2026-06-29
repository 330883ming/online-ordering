package com.sky.mapper;

import com.sky.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CommentMapper {

    void insert(Comment comment);

    Comment getByOrderId(Long orderId);

    List<Comment> listByUserId(Long userId);

    Comment getById(Long id);

    void update(Comment comment);

    List<Comment> pageQuery(@Param("start") Integer start, @Param("pageSize") Integer pageSize);

    Integer count();
}
