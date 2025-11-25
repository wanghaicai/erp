package scm.erp.sale.order.service;

import com.github.pagehelper.IPage;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import scm.erp.core.domain.Pg;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.order.mapper.OrderMapper;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {
    private final OrderMapper orderMapper;
    public OrderService(OrderMapper mapper) {this.orderMapper = mapper;}

    /**
     * 全部查询
     */
    public static List<Order.Entity> list(Order.SearchVo searchVo) {
        List<Order.Entity> entityList = this.orderMapper.select(searchVo);
        log.info("查询数量:{}", entityList.size());
        return entityList;
    }


    /**
     * 查询计划编码
     */
    public String searchOrderCode(Order.searchOrderCodeVo searchVo) {
        return searchVo.getOrderCode();
    }
    /**
     * 新增
     */
    public String insert(Order.Vo vo) {
        log.info("准备新增订单...");
        int ret = orderMapper.insert(vo);
        log.info("新增订单结果:{}", ret);
        return vo.getId();
    }

    /**
     * 更新
     */
    public Boolean update(Order.Vo vo) {
        log.info("准备更新订单...");
        int updateNum = orderMapper.update(vo);
        log.info("更新订单结果:{}", updateNum);
        return updateNum == 1;
    }

    public Order.Vo one(String id) {
        Order.Entity one = this.orderMapper.selectById(id);
        if (one == null) {
            log.warn("订单不存在!");
            return null;
        }
        return one.convert(Order.Vo.class);
    }

    /**
     * 批量删除
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void batchRemove(List<String> ids) {
        int idList = this.orderMapper
                .removeByIds(ids);
        if (idList  > 0) {
            log.info("删除订单结果:{}", idList);
        }
    }


    /**
     * remove
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void remove(String id) {
        int deleteNum = this.orderMapper.remove(id);
        log.info("删除订单结果:{}", deleteNum);
    }

    /**
     *逻辑删除
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void delete(String id) {
        int deleteNum = this.orderMapper.delete(id);  // 仅保留一次
        log.info("逻辑删除订单结果:{}", deleteNum);
    }
    /**
     * 批量删除订单
     * @param ids 订单ID列表（非空，且需为数据库中存在的有效ID）
     * @throws IllegalArgumentException 当ID列表为空或无效时抛出
     */
    @Transactional(rollbackFor = Exception.class) // 省略默认的propagation=REQUIRED
    public void deleteByIds(List<String> ids) {
        // 1. 前置校验：防止空列表或null，避免无效SQL执行
        if (CollectionUtils.isEmpty(ids)) {
            log.warn("批量删除订单失败：ID列表为空");
            throw new IllegalArgumentException("删除的订单ID列表不能为空");
        }

        // 2. 执行批量删除，变量命名改为deleteCount（明确含义）
        int deleteCount = orderMapper.deleteByIds(ids);

        // 3. 日志记录（成功/无数据删除都记录，便于排查）
        if (deleteCount > 0) {
            log.info("批量删除订单成功，删除数量：{}，删除的ID列表：{}", deleteCount, ids);
        } else {
            log.warn("批量删除订单无数据变更：未找到对应ID的订单，传入的ID列表：{}", ids);
            // 可选：如果“无数据删除”属于异常场景（如前端传了无效ID），可抛异常让Controller感知
            // throw new BusinessException("未找到待删除的订单记录");
        }
    }

    /**
     * 导出
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void export(Order.SearchVo vo, HttpServletResponse response) {
        List<Order.Entity> seriesList = this.orderMapper.select(vo);
    }

    /**
     * 批量新增
     */
    @Transactional(rollbackFor = Exception.class)
    public List<String> insertBatch(List<Order.Vo> insertVoList) {
        return insertVoList
                .stream()
                .map(this::insert)
                .collect(Collectors.toList());
    }

    /**
     * 更新订单状态（统一处理所有状态）
     * @param request 包含订单ID列表和目标状态的请求对象
     * @return 实际更新的记录数
     * @throws IllegalArgumentException 当ID列表为空或状态无效时抛出
     */
    @Transactional(rollbackFor = Exception.class) // 统一添加事务，确保更新原子性
    public int updateOrderStatus(Order.OrderStatusUpdateRequest request) {
        // 1. 参数校验
        List<String> ids = request.getIds();
        OrderStatus status = request.getOrderStatus();

        if (CollectionUtils.isEmpty(ids)) {
            log.error("更新订单状态失败：ID列表为空");
            throw new IllegalArgumentException("订单ID列表不能为空");
        }
        if (status == null) {
            log.error("更新订单状态失败：状态为null");
            throw new IllegalArgumentException("订单状态不能为空");
        }

        // 2. 调用Mapper层统一的状态更新方法（传入ID列表和状态枚举）
        int updateCount = orderMapper.updateOrderStatus(ids, status);

        // 3. 日志记录
        log.info("更新订单状态成功，状态类型：{}，更新数量：{}，涉及ID列表：{}",
                status, updateCount, ids);

        return updateCount;
    }
    public IPage<Order.SearchVo> search( @Validated @RequestBody Pg<Order.Entity, Order.SearchVo> pg) {
        // 初始化分页参数（页码从1开始）
        PageInfo<Order.Entity> pageInfo = pg
                .startPage()
                .selectPage(() -> OrderService.list(pg.getPageData()))
                .closePage()
                .getPageInfo();
//        Page<Order.Vo> page = PageHelper.startPage(pageNum, pageSize);
        return orderMapper.searchByCondition(pageInfo, SearchVo);
    }

}
