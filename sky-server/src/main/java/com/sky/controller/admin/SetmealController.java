package com.sky.controller.admin;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.SetmealVO;
import com.sky.result.Result;
import com.sky.service.SetmealService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Update;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
* 套餐管理
* */
@RestController
@RequestMapping("/admin/setmeal")
@Api(tags = "套餐相关接口")
@Slf4j
public class SetmealController {
    @Autowired
    private SetmealService setmealService;
    /*
    * 新增套餐
    * @param setmealDTO
    * @return
    * */
    @PostMapping
    @ApiOperation("新增套餐")
    @CacheEvict(value = "setmealCache",key="#setmealDTO.categoryId")
    public Result save(@RequestBody SetmealDTO setmealDTO){
        log.info("新增套餐：{}",setmealDTO);
        setmealService.saveWithDish(setmealDTO);
        return Result.success();
    }
    /*
    * 套餐分页查询
    * @param page
    *
    * */
    @GetMapping("/page")
    @ApiOperation("套餐分页查询")
    public Result<PageResult>page(SetmealPageQueryDTO setmealPageQueryDTODTO){
        log.info("套餐分页查询：{}",setmealPageQueryDTODTO);
        PageResult pageResult = setmealService.pageQuery(setmealPageQueryDTODTO);
        return Result.success(pageResult);
    }
    /*
    * 删除套餐
    *
    * */
    @DeleteMapping
    @ApiOperation("删除套餐")
    @CacheEvict(value = "setmealCache",allEntries = true)
    public Result delete(@RequestParam List<Long> ids){
        log.info("删除套餐：{}",ids);
        setmealService.deleteBatch(ids);
        return Result.success();
    }
    @GetMapping("/{id}")
    @ApiOperation("根据id查询套餐")
    public Result<SetmealVO> getById(@PathVariable Long id) {
        log.info("根据id查询套餐：{}", id);
        SetmealVO setmealVO = setmealService.getByIdWithDish(id);
        return Result.success(setmealVO);
    }


    /*
    * 修改套餐
    * @param setmealDTO
    * @return
    * */
    @PutMapping
    @ApiOperation("修改套餐")
    @CacheEvict(value = "setmealCache",allEntries = true)

    public Result update(@RequestBody SetmealDTO setmealDTO){
        log.info("修改套餐：{}",setmealDTO);
        setmealService.updateWithDish(setmealDTO);
        return Result.success();
    }

    @PostMapping("/status/{status}")
    @ApiOperation("套餐启用/禁用")
    @CacheEvict(value = "setmealCache",allEntries = true)

    public Result startOrStop(@PathVariable("status") Integer status, Long id){
        log.info("套餐启用/禁用：status={}, id={}", status, id);
        setmealService.startOrStop(status, id);
        return Result.success();
    }
}