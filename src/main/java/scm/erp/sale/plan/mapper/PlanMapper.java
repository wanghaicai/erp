package scm.erp.sale.plan.mapper;


import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.repository.query.Param;
import scm.erp.sale.plan.domain.Plan;
import org.apache.ibatis.annotations.Mapper;
import scm.erp.sale.plan.enums.PlanStatus;
import java.util.List;

@Mapper
@MapperScan("scm.erp.sale.plan.mapper")

public interface PlanMapper {
    /**
     * 新增
     * @param entity
     * @return
     */
    int insert(Plan.Entity entity);

    /**
     * 全部查询
     * @param searchVo
     * @return
     */
    List<Plan.Entity> select(Plan.SearchVo searchVo);

    /**
     * 通过id查询
     * @param id
     * @return
     */
    Plan.Entity selectById(String id);

    /**
     * 更新
     * @param entity
     * @return
     */
    int update(Plan.Entity entity);

    /**
     * 移除
     * @param id
     * @return
     */
    int remove(String id);

    /**
     * 删除
     * @param id
     * @return
     */
    int delete(String id);

    /**
     * 批量移除
     * @param ids
     * @return
     */
    int removeByIds(List<String> ids);

    /**
     * 批量删除
     * @param ids
     * @return
     */
    int deleteByIds(List<String> ids);


    List<Plan.Entity> searchByCondition(
            @Param("searchVo") Plan.SearchVo searchVo  // 仅保留查询条件参数
    );

    int updatePlanStatus(@Param("ids") List<String> ids, @Param("status") PlanStatus status);
}

