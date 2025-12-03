package scm.erp.sale.order.service;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StopWatch;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.order.mapper.OrderMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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

    /**
     * 分页查询订单
     */
    public PageInfo<Order.Entity> search(Pg<Order.Entity, Order.SearchVo> pg) {
        // 1. 空校验：避免传入null导致空指针
        if (pg == null) {
            log.warn("订单分页查询：分页参数pg不能为空");
            throw new BusinessException("查询参数异常，请刷新重试");
        }

        // 2. 复用统一的查询条件处理（包含校验、默认值设置）
        Order.SearchVo searchVo = getValidSearchVo(pg.getCondition());

        try {
            // 3. PageHelper简化用法：startPage后直接查询，自动分页（无需手动closePage）
            PageHelper.startPage(pg.getPageNum(), pg.getPageSize());
            return new PageInfo<>(orderMapper.searchByCondition(searchVo));
        } catch (BusinessException e) {
            log.warn("订单查询业务异常：{}，查询条件={}", e.getMessage(), searchVo);
            throw e; // 抛出业务异常，由上层统一处理
        } catch (Exception e) {
            log.error("订单分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("订单查询失败，请联系管理员");
        }
    }

    /**
     *
     * @param searchVo
     * @param filePath
     */
    // 导出订单到 Excel
    public void exportToExcel(Order.SearchVo searchVo, String filePath) {
        // 统一处理查询条件
        Order.SearchVo validVo = getValidSearchVo(searchVo);

        // 查询数据
        List<Order.Entity> orders = orderMapper.selectExport(validVo);

        // 创建 Excel 文件
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("订单数据");

            // 设置列标题
            Row headerRow = sheet.createRow(0);
            String[] headers = {"订单编号", "客户名称", "车牌号","挂牌号","货物名称","单价","销售金额","数量", "订单状态", "退款状态", "站点", "操作人","创建时间"};
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            // 填充数据
            int rowIndex = 1;
            for (Order.Entity order : orders) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(order.getOrderCode());
                row.createCell(1).setCellValue(order.getCustomerName());
                row.createCell(2).setCellValue(order.getCarNumber());
                row.createCell(3).setCellValue(order.getTrailerNumber());
                row.createCell(4).setCellValue(order.getFreightName());
                BigDecimal freightPrice = order.getFreightPrice(); // 假设这是一个 BigDecimal 字段
                if (freightPrice != null) {
                    row.createCell(5).setCellValue(freightPrice.doubleValue()); // 使用 doubleValue()
                }
                BigDecimal amount = order.getAmount(); // 假设这是一个 BigDecimal 字段
                if (amount != null) {
                    row.createCell(6).setCellValue(amount.doubleValue()); // 使用 doubleValue()
                }
                row.createCell(7).setCellValue(order.getNumber());
                row.createCell(8).setCellValue(order.getOrderStatus()); // 假设 orderStatus 是枚举类型
                row.createCell(9).setCellValue(order.getRefundStatus()); // 假设 refundStatus 是枚举类型
                row.createCell(10).setCellValue(order.getSite());
                row.createCell(11).setCellValue(order.getCreateUser());
                // 1. 定义目标日期格式（按需修改，例如 "yyyy-MM-dd HH:mm:ss" 或 "yyyy年MM月dd日 HH:mm"）
                DataFormat dataFormat = workbook.createDataFormat();
                Short formatCode = dataFormat.getFormat("yyyy-MM-dd HH:mm:ss");

// 2. 创建单元格样式并绑定格式
                CellStyle dateStyle = workbook.createCellStyle();
                dateStyle.setDataFormat(formatCode); // 关键：绑定日期格式，避免显示为数字

// 3. 赋值并应用样式（直接传入 LocalDateTime）
                Cell cell = row.createCell(12); // 第13列（索引从0开始）
                LocalDateTime createTime = order.getCreateTime();
                if (createTime != null) {
                    cell.setCellValue(createTime); // POI 4.x+ 直接支持 LocalDateTime
                } else {
                    cell.setCellValue(""); // 空值兜底，避免显示 null
                }
                cell.setCellStyle(dateStyle);
            }

            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // 保存到文件
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }
        } catch (IOException e) {
            log.error("订单导出到 Excel 失败", e);
            throw new BusinessException("订单导出失败，请联系管理员");
        }
    }

    // 查询订单
    private PageInfo<Order.Entity> queryOrders(Order.SearchVo searchVo, int pageNum, int pageSize) {
        try {
            // 开始分页查询
            PageHelper.startPage(pageNum, pageSize);
            return new PageInfo<>(orderMapper.searchByCondition(searchVo));
        } catch (BusinessException e) {
            log.warn("订单查询业务异常：{}，查询条件={}", e.getMessage(), searchVo);
            throw e;
        } catch (Exception e) {
            logErrorAndThrow("订单分页查询系统异常", e, searchVo);
        }
        return null;
    }

    // 校验分页参数
    private void validatePg(Pg<Order.Entity, Order.SearchVo> pg) {
        if (pg == null) {
            log.warn("订单分页查询：分页参数pg不能为空");
            throw new BusinessException("查询参数异常，请刷新重试");
        }
    }

    // 通用错误日志输出并抛出异常
    private void logErrorAndThrow(String message, Exception e, Object... params) {
        log.error(message + "，查询条件={}", params, e);
        throw new BusinessException(message + "，请联系管理员");
    }

    // 统一处理查询条件
    private Order.SearchVo getValidSearchVo(Order.SearchVo searchVo) {
        Order.SearchVo validVo = Optional.ofNullable(searchVo).orElse(new Order.SearchVo());
        validVo.setDeleteFlag(0);

        // 校验时间范围
        if (validVo.getCreateTime() != null && validVo.getUpdateTime() != null) {
            if (validVo.getCreateTime().after(validVo.getUpdateTime())) {
                throw new BusinessException("开始时间不能晚于结束时间");
            }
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
