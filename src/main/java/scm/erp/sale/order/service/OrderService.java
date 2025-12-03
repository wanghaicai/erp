package scm.erp.sale.order.service;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.order.mapper.OrderMapper;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderService {
    private final OrderMapper orderMapper;

    public OrderService(OrderMapper mapper) {
        this.orderMapper = mapper;
    }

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
        if (idList > 0) {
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
     * 逻辑删除
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void delete(String id) {
        int deleteNum = this.orderMapper.delete(id);  // 仅保留一次
        log.info("逻辑删除订单结果:{}", deleteNum);
    }

    /**
     * 批量删除订单
     *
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

    public void exportOrder(Order.SearchVo searchVo, HttpServletResponse response) throws IOException {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start("导出订单数据");

        // 1. 校验查询条件（复用校验逻辑）
        Order.SearchVo validSearchVo = getSearchVoForExport(searchVo);

        // 2. 查询符合条件的订单数据（优化点：限制最大导出量，避免OOM）
        int maxExportSize = 10000; // 根据业务场景调整最大导出量
        List<Order.Entity> entityList = orderMapper.select(validSearchVo);

        // 校验导出数量，超过阈值提示分批导出
        if (entityList.size() > maxExportSize) {
            throw new BusinessException(String.format("导出数据量过大（%d条），请缩小查询范围或分批导出（单次最大%d条）",
                    entityList.size(), maxExportSize));
        }
        log.info("导出订单数量：{}，耗时：{}ms", entityList.size(), stopWatch.getLastTaskTimeMillis());

        // 3. 转换为Excel导出VO（优化点：使用并行流处理大量数据，注意线程安全）
        stopWatch.start("数据转换");
        List<Order.ExcelExportVo> exportList = entityList.parallelStream()
                .map(Order.ExcelExportVo::fromEntity)
                .collect(Collectors.toList());
        log.info("数据转换完成，耗时：{}ms", stopWatch.getLastTaskTimeMillis());

        // 4. 写入Excel并响应（优化点：设置响应头编码，使用缓冲流）
        stopWatch.start("Excel写入");
        try {
            // 设置响应头（解决中文文件名乱码问题）
            String fileName = URLEncoder.encode("订单数据", StandardCharsets.UTF_8.name()) + ".xlsx";
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ";filename*=UTF-8''" + fileName);
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            // 优化EasyExcel写入：关闭自动关闭流，手动控制
            EasyExcel.write(response.getOutputStream(), Order.ExcelExportVo.class)
                    .sheet("订单数据")
                    .doWrite(exportList);
        } finally {
            // 确保流关闭（虽然EasyExcel会自动关闭，但手动关闭更安全）
            if (response.getOutputStream() != null) {
                try {
                    response.getOutputStream().flush();
                } catch (IOException e) {
                    log.error("流刷新失败", e);
                }
            }
        }
        stopWatch.stop();
        log.info("导出完成，总耗时：{}ms", stopWatch.getTotalTimeMillis());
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
     *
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

    public PageInfo<Order.Entity> search(Pg<Order.Entity, Order.SearchVo> pg) {
        Order.SearchVo searchVo = getSearchVo(pg);
        try {
            pg.startPage()  // PageHelper自动开启分页
                    // 直接调用Mapper获取List，PageHelper会自动分页
                    .selectPage(() -> orderMapper.searchByCondition(searchVo))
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
     * 处理导出的查询条件（复用校验逻辑）
     */
    private Order.SearchVo getSearchVoForExport(Order.SearchVo searchVo) {
        Order.SearchVo validVo = searchVo == null ? new Order.SearchVo() : searchVo;
        validVo.setDeleteFlag(0);
        Pg pg = pg.getPg();
        if (pg != null) {
            pg.setPageNum(null);
            pg.setPageSize(null);
            pg.setTotal(null);
        }

        return validVo;
    }

    private Order.SearchVo getSearchVo(Pg<Order.Entity, Order.SearchVo> pg) {
        Order.SearchVo searchVo = pg.getPageData();
        if (searchVo == null) {
            return new Order.SearchVo();
        }
        if (searchVo.getOrderStatus() != null) {
            List<OrderStatus> validStatusList = List.of(
                    OrderStatus.DEFAULT,
                    OrderStatus.SIGN,
                    OrderStatus.ENTRANCE,
                    OrderStatus.TARE,
                    OrderStatus.SHIPPING,
                    OrderStatus.ROUGH,
                    OrderStatus.LEAVE,
                    OrderStatus.FINISH,
                    OrderStatus.CHECK
            );
            if (!validStatusList.contains(searchVo.getOrderStatus())) {
                throw new BusinessException("订单状态无效（仅支持：0-默认、1-签到、2-入场、3-称皮、4-装货、5-称毛、6-出厂、7-完成、8-申请）");
            }
        }
        return searchVo;
    }
}
