package scm.erp.sale.order.mapper;

import com.github.pagehelper.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.domain.Page;
import org.springframework.data.repository.query.Param;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;

import java.util.List;

@Mapper
@MapperScan("scm.erp.sale.order.mapper")
public interface OrderMapper {
    /**
     * 新增
     *
     * @param vo
     * @return
     */
    int insert(Order.Vo vo);

    /**
     * 更新
     *
     * @param vo
     * @return
     */
    int update(Order.Vo vo);

    /**
     * 模糊查询
     *
     * @param searchVo
     * @return
     */
    List<Order.Entity> select(Order.SearchVo searchVo);

    /**
     *
     * @param searchVo
     * @return
     */
    List<Order.Entity> selectExport(Order.SearchVo searchVo);

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    Order.Entity selectById(String id);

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
    List<Order.Entity> searchByCondition(
            @Param("searchVo") Order.SearchVo searchVo  // 仅保留查询条件参数
    );

    Order.Entity selectByCode(String orderCode);

    int updateOrderStatus(@Param("ids") List<String> ids, @Param("status") OrderStatus status);

}
