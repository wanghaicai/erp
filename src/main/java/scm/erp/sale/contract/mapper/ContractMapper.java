package scm.erp.sale.contract.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.data.repository.query.Param;
import scm.erp.sale.contract.domain.Contract;
import scm.erp.sale.order.enums.OrderStatus;

import java.util.List;

@Mapper
@MapperScan("scm.erp.sale.contract.mapper")
public interface ContractMapper {
    /**
     * 新增
     *
     * @param vo
     * @return
     */
    int insert(Contract.Vo vo);

    /**
     * 更新
     *
     * @param vo
     * @return
     */
    int update(Contract.Vo vo);

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    Contract.Entity selectById(String id);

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

    /**
     * 分页查询
     *
     * @param searchVo
     * @return
     */
    List<Contract.Entity> searchByCondition(
            @Param("searchVo") Contract.SearchVo searchVo  // 仅保留查询条件参数
    );


    /**
     * 批量更新合同状态（支持单独/组合更新合同状态、支付方式、交货方式）
     */
    int batchUpdateContractStatus(Contract.ContractBatchUpdateStatusParam param);

    /**
     * 校验ID列表是否存在且未删除（避免更新不存在/已删除数据）
     */
    int countValidContractByIds(@Param("ids") List<String> ids);
}
