package com.sky.service;

import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.result.PageResult;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;

import java.util.List;

public interface SetmealService {

    /*
    *
    * 新增套餐和对应的菜品数据
    * @param setmealDTO
    * @return
    * */
    public void saveWithDish(SetmealDTO setmealDTO);


    /*
    * 套餐分页查询
    * @param setmealPageQueryDTODTO
    * @return
    *
    * */
    PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTODTO);
/*
* 批量删除套餐
* @param ids
* @return
*
* */
    void deleteBatch(List<Long> ids);
/*
* 根据id查询套餐和对应的菜品数据
*
* */
    SetmealVO  getByIdWithDish(Long id);
/*
* 修改套餐
* @param setmealDTO
* @return
* */
    void updateWithDish(SetmealDTO setmealDTO);

    /**
     * 套餐启用/禁用
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 条件查询
     * @param setmeal
     * @return
     */
    List<Setmeal> list(Setmeal setmeal);

    /**
     * 根据id查询菜品选项
     * @param id
     * @return
     */
    List<DishItemVO> getDishItemById(Long id);
}