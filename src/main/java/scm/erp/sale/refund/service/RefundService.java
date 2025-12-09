package scm.erp.sale.refund.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.sale.refund.domain.Refund;
import scm.erp.sale.refund.enums.RefundStatus;
import scm.erp.sale.refund.mapper.RefundMapper;

import java.util.*;

@Slf4j
@Service
public class RefundService {
    private final RefundMapper refundmapper;

    public RefundService(RefundMapper mapper) {
        this.refundmapper = mapper;
    }

    // 适配 Controller 的批量插入方法（自定义参数）
    public void batchInsertRefund(List<Refund.RefundBatchInsertParam> paramList) {
        if (paramList.isEmpty()) {
            throw new IllegalArgumentException("批量插入参数列表不能为空");
        }
        // 可选：批量校验订单是否存在（避免插入空数据）
        List<String> orderIds = paramList.stream().map(Refund.RefundBatchInsertParam::getOrderId).toList();
        // 此处可调用订单查询接口，校验所有orderIds是否存在，不存在则抛异常
        // List<Order.Entity> orderList = orderMapper.batchSelectByIds(orderIds);
        // if (orderList.size() != orderIds.size()) { ... }

        // 执行批量插入
        int count = refundmapper.batchInsertRefund(paramList);
        if (count != paramList.size()) {
            throw new RuntimeException("批量插入退款单数量不匹配，预期插入" + paramList.size() + "条，实际插入" + count + "条");
        }
    }

    // 原简化版批量插入方法（根据订单ID）
    public void batchInsertRefund(List<String> orderIds, String userId) {
        // 构建参数列表（逻辑同之前）
        List<Refund.RefundBatchInsertParam> paramList = new ArrayList<>();
        for (String orderId : orderIds) {
            Refund.RefundBatchInsertParam param = new Refund.RefundBatchInsertParam();
            param.setId(generateId());
            param.setRefundCode(generateRefundCode());
            param.setOrderId(orderId);
            param.setRefundStatus("0");
            param.setCreateTime(new Date());
            param.setCreateUser(userId);
            param.setUpdateTime(new Date());
            param.setUpdateUser(userId);
            param.setDeleteFlag("0");
            paramList.add(param);
        }
        // 调用上面的批量插入方法
        batchInsertRefund(paramList);
    }

    // 生成ID和退款单号的工具方法
    private String generateId() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    private String generateRefundCode() {
        return "RF" + System.currentTimeMillis();
    }
    /**
     *
     * @param request
     * @return
     */
    @Transactional(rollbackFor = Exception.class) // 统一添加事务，确保更新原子性
    public int updateRefundStatus(Refund.RefundStatusUpdateRequest request) {
        // 1. 参数校验
        List<String> ids = request.getIds();
        RefundStatus status = request.getRefundStatus();

        if (CollectionUtils.isEmpty(ids)) {
            log.error("更新订单状态失败：ID列表为空");
            throw new IllegalArgumentException("订单ID列表不能为空");
        }
        if (status == null) {
            log.error("更新订单状态失败：状态为null");
            throw new IllegalArgumentException("订单状态不能为空");
        }

        // 2. 调用Mapper层统一的状态更新方法（传入ID列表和状态枚举）
        int updateCount = refundmapper.updateRefundStatus(ids, status);

        // 3. 日志记录
        log.info("更新订单状态成功，状态类型：{}，更新数量：{}，涉及ID列表：{}",
                status, updateCount, ids);

        return updateCount;
    }

    /**
     * 分页查询
     */
    public PageInfo<Refund.Entity> search(Pg<Refund.Entity, Refund.SearchVo> pg) {
        // 1. 空校验：避免传入null导致空指针
        if (pg == null) {
            log.warn("分页查询：分页参数pg不能为空");
            throw new BusinessException("查询参数异常，请刷新重试");
        }

        // 2. 复用统一的查询条件处理（包含校验、默认值设置）
        Refund.SearchVo searchVo = getValidSearchVo(pg.getCondition());

        try {
            // 3. PageHelper简化用法：startPage后直接查询，自动分页（无需手动closePage）
            PageHelper.startPage(pg.getPageNum(), pg.getPageSize());
            return new PageInfo<>(refundmapper.searchByCondition(searchVo));
        } catch (BusinessException e) {
            log.warn("订单查询业务异常：{}，查询条件={}", e.getMessage(), searchVo);
            throw e; // 抛出业务异常，由上层统一处理
        } catch (Exception e) {
            log.error("订单分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("订单查询失败，请联系管理员");
        }
    }

    // 统一处理查询条件
    private Refund.SearchVo getValidSearchVo(Refund.SearchVo searchVo) {
        Refund.SearchVo validVo = Optional.ofNullable(searchVo).orElse(new Refund.SearchVo());
        validVo.setDeleteFlag(0);

        // 校验时间范围
        if (validVo.getCreateTime() != null && validVo.getUpdateTime() != null) {
            if (validVo.getCreateTime().after(validVo.getUpdateTime())) {
                throw new BusinessException("开始时间不能晚于结束时间");
            }
        }

        return validVo;
    }


}
