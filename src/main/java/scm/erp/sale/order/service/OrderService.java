package scm.erp.sale.order.service;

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
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.order.mapper.OrderMapper;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {
    private final OrderMapper orderMapper;
    public OrderService(OrderMapper mapper) {this.orderMapper = mapper;}

    /**
     * 全部查询
     */
    public List<Order.Entity> list(Order.SearchVo searchVo) {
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
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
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

//    public PageInfo<Order.Entity> search(Pg<Order.Entity, Order.SearchVo> pg) {
//        Order.SearchVo searchVo = getSearchVo(pg);
//        try {
//            pg.startPage()
//                    .selectPage(() -> (List<Order.Entity>) orderMapper.searchByCondition((Page<Order.Entity>) pg.getPage(), searchVo))
//                    .closePage();
//            return pg.getPageInfo();
//        } catch (BusinessException e) {
//            log.warn("订单查询业务异常：{}", e.getMessage());
//            throw e;
//        } catch (Exception e) {
//            log.error("订单分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
//            throw new BusinessException("订单查询失败，请联系管理员");
//        }
//    }
    public PageInfo<Order.Entity> search(Pg<Order.Entity, Order.SearchVo> pg) {
        Order.SearchVo searchVo = getSearchVo(pg);
        try {
            pg.startPage()
                    // 关键：调用 Page 的getContent() 获取 List，无需强转
                    .selectPage(() -> orderMapper.searchByCondition(null, searchVo).getContent())
                    .closePage();
            return pg.getPageInfo();
        } catch (BusinessException e) {
            log.warn("订单查询业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("订单分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("订单查询失败，请联系管理员");
        }
    }

    /**
     *
     * @param pg
     * @return
     */
    private Order.SearchVo getSearchVo(Pg<Order.Entity, Order.SearchVo> pg) {
        Order.SearchVo searchVo = pg.getPageData();

        // 1. 若查询条件为 null，返回空对象（避免 XML 解析空指针）
        if (searchVo == null) {
            return new Order.SearchVo();
        }

        // 2. 校验逻辑（仅抛异常，不修改字段，校验通过则返回该 searchVo）
        // 客户名称长度校验
        if (searchVo.getCustomerName() != null && searchVo.getCustomerName().length() > 50) {
            throw new BusinessException("客户名称长度不能超过50个字符");
        }

        // 订单状态合法性校验（注意：枚举类型需校验枚举实例，而非直接对比数字）
        if (searchVo.getOrderStatus() != null) {
            // 假设 OrderStatus 是枚举，枚举值包含 0/1/2/4/5/6/7/8（缺少 3？需确认业务）
            List<OrderStatus> validStatusList = List.of(
                    OrderStatus.DEFAULT,  // 对应 code=0
                    OrderStatus.SIGN,   // 对应 code=1（签到）
                    OrderStatus.ENTRANCE,    // 对应 code=2（入场）
                    OrderStatus.TARE, // 对应 code=4（称皮）
                    OrderStatus.SHIPPING,  // 对应 code=5（装货）
                    OrderStatus.ROUGH, // 对应 code=6（称毛）
                    OrderStatus.LEAVE,     // 对应 code=7（出厂）
                    OrderStatus.FINISH,// 对应 code=8（完成）
                    OrderStatus.CHECK
            );
            if (!validStatusList.contains(searchVo.getOrderStatus())) {
                throw new BusinessException("订单状态无效（仅支持：0-默认、1-签到、2-入场、4-称皮、5-装货、6-称毛、7-出厂、8-完成）");
            }
        }

        // 3. 校验通过，返回原始查询条件（非 null）
        return searchVo;
    }
}
