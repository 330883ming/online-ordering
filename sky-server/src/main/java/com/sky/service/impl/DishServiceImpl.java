package com.sky.service.impl;

import com.alibaba.druid.sql.ast.statement.SQLImportDatabaseStatement;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.BaseException;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.xmlbeans.impl.xb.xsdschema.Public;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.ArrayList;
import java.util.List;

import static com.sky.constant.StatusConstant.ENABLE;

@Service
@Slf4j
public class DishServiceImpl implements DishService {


    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private CategoryMapper categoryMapper;



    /*
    * 新增菜品和口味
    *
    * @param dishDTO
    * @return
    * */
@Transactional
    public void saveWithFlavor(DishDTO dishDTO) {
    Dish dish = new Dish();
    BeanUtils .copyProperties(dishDTO,dish);

    //向菜品表中插入数据
    dishMapper.insert(dish);
    //获取插入后的id
    Long dishId = dish.getId();
    //向口味表中插入数据
    List<DishFlavor> flavors = dishDTO.getFlavors();
    if (flavors != null && flavors.size() > 0) {
        for (DishFlavor flavor : flavors) {
            flavor.setDishId(dishId);
        }
        dishFlavorMapper.insertBatch( flavors);
        }




    }
    /*
     * 菜品分页查询
     *  @param dishPageQueryDTO
     * @return
     * */
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }
    /*
     * 菜品批量删除
     * @param ids
     * @return
     * */
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //判断菜品是否能够删除--菜品是否正在起售中
        for (Long id : ids) {
            Dish dish = dishMapper.getById(id);
            //空值检查
            if (dish == null) {
                throw new RuntimeException(MessageConstant.DISH_NOT_FOUND);
            }

            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
            //菜品是否关联了套餐
            List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
            if (setmealIds != null && setmealIds.size() > 0) {
                //当前菜品关联了套餐，不能删除
                throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
            }

            //删除菜品表中的数据
         /*   for (Long id : ids) {
                dishMapper.deleteById(id);

            //删除菜品关联的口味数据
                dishFlavorMapper.deleteByDishId(id);
        }*/
 dishMapper.deleteByIds(ids);
 dishFlavorMapper.deleteByDishIds(ids);

}
    /*
     * 根据id查询菜品和对应的口味
     * @param id
     * @return
     * */
    @Override
    public DishVO getByIdWithFlavor(Long id) {
        //根据 id查询菜品数据
        Dish dish = dishMapper.getById(id);
        //根据菜品id 查询口味数据
        List<DishFlavor> dishFlavors = dishFlavorMapper.getByDishId(id);
        //组装数据并返回
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    /*
     * 根据id修改菜品和口味数据
     * @param dishDTO
     * @return
     * */
    public void updateWithFlavor(DishDTO dishDTO) {
        //修改菜品表数据
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);
        //删除口味表数据
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        //插入口味表数据

        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            for (DishFlavor flavor : flavors) {
                flavor.setDishId(dishDTO.getId());
            }
            dishFlavorMapper.insertBatch( flavors);
        }
    }
    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        return dishMapper.list(dish);
    }

    @Override
    public void startOrStop(Integer status, Long id) {
        // 获取菜品信息
        Dish dish = dishMapper.getById(id);
        if (dish == null) {
            throw new RuntimeException(MessageConstant.DISH_NOT_FOUND);
        }

        // 如果是启售操作，检查所属分类是否启用
        if (status == StatusConstant.ENABLE) {
            Long categoryId = dish.getCategoryId();
            if (categoryId != null) {
                com.sky.entity.Category category = categoryMapper.getById(categoryId);
                if (category != null && category.getStatus() == StatusConstant.DISABLE) {
                    throw new BaseException(MessageConstant.CATEGORY_DISABLED);
                }
            }
        }

        // 更新菜品状态
        Dish updateDish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(updateDish);
    }

    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }
}