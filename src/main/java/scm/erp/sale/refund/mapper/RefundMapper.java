package scm.erp.sale.refund.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.repository.query.Param;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.refund.domain.Refund;
import scm.erp.sale.refund.enums.RefundStatus;

import java.util.Date;
import java.util.List;

@Mapper
@MapperScan("scm.erp.sale.refund.mapper")
public interface RefundMapper {
    // 批量插入退款单（核心方法）
    int batchInsertRefund(@Param("list") List<  Refund.RefundBatchInsertParam> list);

    // 原订单查询方法（保留）
    Order.Entity selectId(@Param("id") String id);

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    Refund.Entity selectById(String id);

    /**
     * 分页查询
     * @param searchVo
     * @return
     */
    // Mapper 接口（强制指定参数别名为 "search"，与 XML 对齐）
    List<Refund.Entity> searchByCondition(
            @Param("searchVo") Refund.SearchVo searchVo  // 仅保留查询条件参数
    );

    /**
     * 批量修改状态
     * @param ids
     * @param status
     * @return
     */
    int updateRefundStatus(@Param("ids") List<String> ids, @Param("status") RefundStatus status);
}
