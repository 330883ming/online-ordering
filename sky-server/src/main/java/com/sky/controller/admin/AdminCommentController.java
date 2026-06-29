package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.CommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/comment")
@Api(tags = "A端-评论管理接口")
@Slf4j
public class AdminCommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("/list")
    @ApiOperation("分页查询所有评论")
    public Result list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int pageSize) {
        log.info("管理端查询评论列表，page={}, pageSize={}", page, pageSize);
        return Result.success(commentService.pageQueryAll(page, pageSize));
    }
}
