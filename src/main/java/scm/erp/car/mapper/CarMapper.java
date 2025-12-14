package scm.erp.car.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.repository.query.Param;
import scm.erp.car.domain.Car;
import scm.erp.car.enums.CarCheckStatusEnum;
import scm.erp.car.enums.CarStatusEnum;

import java.util.List;

@Mapper
@MapperScan("scm.erp.car.mapper")
public interface CarMapper {
    /**
     * 新增
     *
     * @param vo
     * @return
     */
    int insert(Car.Vo vo);

    /**
     * 更新
     *
     * @param vo
     * @return
     */
    int update(Car.Vo vo);

    /**
     * 模糊查询
     *
     * @param searchVo
     * @return
     */
    List<Car.Entity> select(Car.SearchVo searchVo);

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    Car.Entity selectById(String id);

    /**
     * 移除
     *
     * @param id
     * @return
     */
    int remove(String id);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    int delete(String id);

    /**
     * 批量移除
     *
     * @param ids
     * @return
     */
    int removeByIds(List<String> ids);

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    int deleteByIds(List<String> ids);

    // Mapper 接口（强制指定参数别名为 "search"，与 XML 对齐）
    List<Car.Entity> searchByCondition(
            @Param("searchVo") Car.SearchVo searchVo  // 仅保留查询条件参数
    );

    /**
     * 批量修改启用/禁用状态（枚举参数）
     */
    int updateStatus(@Param("ids") List<String> ids, @Param("status") CarStatusEnum status);

    /**
     * 批量修改审核状态（枚举参数）
     */
    int updateCheckStatus(@Param("ids") List<String> ids, @Param("status") CarCheckStatusEnum status);
}


