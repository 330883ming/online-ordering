package com.sky.controller.user;

import com.sky.dto.CommentDTO;
import com.sky.result.Result;
import com.sky.service.CommentService;
import com.sky.vo.CommentVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController("userCommentController")
@RequestMapping("/user/comment")
@Api(tags = "C端-评论接口")
@Slf4j
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/submit")
    @ApiOperation("发表评论")
    public Result submit(@RequestBody CommentDTO commentDTO) {
        log.info("用户发表评论：{}", commentDTO);
        commentService.submitComment(commentDTO);
        return Result.success();
    }

    @GetMapping("/order/{orderId}")
    @ApiOperation("查询订单评论")
    public Result<CommentVO> getByOrderId(@PathVariable Long orderId) {
        log.info("查询订单评论，orderId={}", orderId);
        CommentVO commentVO = commentService.getByOrderId(orderId);
        return Result.success(commentVO);
    }

    @GetMapping("/my")
    @ApiOperation("查询我的评论")
    public Result myComments(@RequestParam(defaultValue = "1") int page,
                              @RequestParam(defaultValue = "10") int pageSize) {
        log.info("查询我的评论");
        return Result.success(commentService.pageQueryByUserId(page, pageSize));
    }
}
