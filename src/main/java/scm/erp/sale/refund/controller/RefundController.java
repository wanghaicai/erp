package scm.erp.sale.refund.controller;

import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scm.erp.common.response.Result;
import scm.erp.core.domain.Pg;
import scm.erp.core.domain.Ret;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.refund.domain.Refund;
import scm.erp.sale.refund.service.RefundService;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/refund")
public class RefundController {
    @Autowired
    private final RefundService service;
    @Autowired
    private RefundService refundService;

    public RefundController(RefundService service) {
        this.service = service;
    }
    /**
     * 批量插入退款单（核心接口）
     * 入参：包含订单ID、退款状态等的参数列表
     */
    @PostMapping("/batch/insert")
    @ApiOperation(value = "批量插入退款单", notes = "根据订单ID批量生成退款单，部分字段从订单表查询，部分手动传入")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "list", value = "退款单批量插入参数列表", required = true, dataType = "List<RefundBatchInsertParam>")
    })
    public Result<Void> batchInsertRefund(
            @Valid @RequestBody @NotEmpty(message = "批量插入参数列表不能为空") List<Refund.RefundBatchInsertParam> paramList
    ) {
        try {
            // 调用业务层批量插入方法
            refundService.batchInsertRefund(paramList);
            return Result.success();
        } catch (Exception e) {
            // 生产环境建议打印日志，返回友好提示
            log.error("批量插入退款单失败", e);
            return Result.serverError("批量插入退款单失败：" + e.getMessage());
        }
    }

    /**
     * 简化版：仅传入订单ID列表生成退款单
     * 适合无需自定义退款单参数的场景
     */
    @PostMapping("/batch/insert-by-order-ids")
    @ApiOperation(value = "根据订单ID批量生成退款单", notes = "自动填充退款单默认参数，部分字段从订单表查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "orderIds", value = "订单ID列表", required = true, dataType = "List<String>"),
            @ApiImplicitParam(name = "userId", value = "操作人ID", required = true, dataType = "String")
    })
    public Result<Void> batchInsertByOrderIds(
            @RequestBody BatchInsertByOrderIdsRequest request
    ) {
        try {
            // 校验参数
            if (request.getOrderIds() == null || request.getOrderIds().isEmpty()) {
                return Result.serverError("订单ID列表不能为空");
            }
            if (request.getUserId() == null || request.getUserId().trim().isEmpty()) {
                return Result.serverError("操作人ID不能为空");
            }

            // 调用业务层方法
            refundService.batchInsertRefund(request.getOrderIds(), request.getUserId());
            return Result.success();
        } catch (Exception e) {
            log.error("根据订单ID批量生成退款单失败", e);
            return Result.serverError("批量生成退款单失败：" + e.getMessage());
        }
    }

    /**
     * 内部静态类：简化版接口的入参封装
     */
    @Data
    public static class BatchInsertByOrderIdsRequest {
        @NotEmpty(message = "订单ID列表不能为空")
        private List<String> orderIds;

        @NotEmpty(message = "操作人ID不能为空")
        private String userId;
    }
    /**
     * 批量修改状态
     */
    @PostMapping("/status/batch")
    public Ret<Integer> batchUpdateStatus(@RequestBody @Valid Refund.RefundStatusUpdateRequest request) {
        int updateCount = this.service.updateRefundStatus(request);
        return Ret.ok(updateCount);
    }

    /**
     * 订单分页模糊查询（支持多条件组合+参数校验+异常统一响应）
     *
     * @param pg 分页参数+模糊查询条件封装（Pg工具类，含pageNum/pageSize/pageData）
     * @return 标准化分页响应（含总条数、数据列表、分页信息）
     */
    @PostMapping("/search")
    @ApiOperation(value = "订单分页模糊查询", notes = "支持订单编号、客户名称、车牌号模糊查询，状态精准查询")
    public Ret<PageInfo<Refund.Entity>> searchRefund(
            @RequestBody
            @ApiParam(value = "分页参数+查询条件", required = true)
            @Valid Pg<Refund.Entity, Refund.SearchVo> pg // @Valid触发Pg内pageNum/pageSize的@NotNull校验
    ) {
        // 直接调用Service方法（异常由全局处理器统一捕获）
        PageInfo<Refund.Entity> pageInfo = service.search(pg);
        return Ret.ok(pageInfo, "订单模糊查询成功");
    }
}
