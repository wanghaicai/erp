package scm.erp.customer.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;
import scm.erp.customer.domain.Customer;

import java.util.List;

/**
 * 客户数据访问层
 */
@Mapper
public interface CustomerMapper {
    /**
     * 新增客户
     * @param entity 客户实体
     * @return 影响行数
     */
    int insert(Customer.Entity entity);

    /**
     * 更新客户
     * @param entity 客户实体
     * @return 影响行数
     */
    int update(Customer.Entity entity);

    /**
     * 通过ID查询客户
     * @param id 客户ID
     * @return 客户实体
     */
    Customer.Entity selectById(String id);

    /**
     * 物理删除客户
     * @param id 客户ID
     * @return 影响行数
     */
    int delete(String id);

    /**
     * 批量物理删除客户
     * @param ids 客户ID列表
     * @return 影响行数
     */
    int deleteByIds(List<String> ids);

    /**
     * 条件查询客户列表
     * @param search 查询条件
     * @return 客户列表
     */
    List<Customer.Entity> searchByCondition(@Param("search") Customer.Search search);

    /**
     * 批量更新客户状态
     * @param ids 客户ID列表
     * @param status 状态码（对应CustomerEnums的code）
     * @return 影响行数
     */
    int updateStatus(@Param("ids") List<String> ids, @Param("status") Integer status);
}