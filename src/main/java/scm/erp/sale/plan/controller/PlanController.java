package scm.erp.sale.plan.controller;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.core.domain.Ret;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.plan.domain.Plan;
import scm.erp.sale.plan.service.PlanService;
@Slf4j
@RestController
@RequestMapping("/plan")
public class PlanController {
    private final PlanService service;

    public PlanController(PlanService service) {

        this.service = service;
    }

    /**
     * 查询单条（未用）
     *
     * @param id 数据ID
     * @return PlanVo 查询结果
     */
    @GetMapping("/one/{id}")
    public Ret<Plan.Vo> one(@PathVariable String id) {
        Plan.Vo PlanVo = service.one(id);
        return Ret.ok(PlanVo);
    }
    /**
     * 新增
     *
     * @param vo 新增数据
     * @return 数据ID
     */
    @PostMapping("/insert")
    public Ret<String> insert(
            @Validated @RequestBody Plan.Vo vo) {
        String id = service.insert(vo);
        return Ret.ok(id);
    }

    /**
     * 更新
     *
     * @param vo 更新数据
     * @return 更新结果
     */
    @PostMapping("/update")
    public Ret<Boolean> update(
            @Validated @RequestBody Plan.Vo vo) {
        Boolean ret = service.update(vo);
        return Ret.ok(ret);
    }
    @PostMapping("/delete{id}")
    public Ret<Boolean> delete(@PathVariable String id) {
        service.delete(id);
        return Ret.ok(true);
    }

    /**
     * 批量删除
     */
    @PostMapping("delete/batch")
    public Ret<Boolean> batchDelete(@RequestBody @Valid Order.BatchDeleteRequest request) {
        try {
            service.deleteByIds(request.getIds());
            return Ret.ok(true); // 无异常则表示删除成功（包括无数据删除，若Service未抛异常）
        } catch (IllegalArgumentException e) {
            log.error("批量删除订单参数错误：", e);
            return Ret.fail(false, e.getMessage()); // 如“删除的订单ID列表不能为空”
        } catch (BusinessException e) {
            log.error("批量删除订单业务异常：", e);
            return Ret.fail(false, e.getMessage()); // 如“未找到待删除的订单记录”
        } catch (Exception e) {
            log.error("批量删除订单系统异常：", e);
            return Ret.fail(false, "删除订单失败，请联系管理员");
        }
    }
    /**
     * 批量修改状态
     * @param request
     * @return
     */
    @PostMapping("/status/batch")
    public Ret<Integer> batchUpdateStatus(@RequestBody @Valid Plan.PlanStatusUpdateRequest request) {
        int updateCount = this.service.updatePlanStatus(request);
        return Ret.ok(updateCount);
    }

    /**
     * 模糊查询加分页
     * @param pg
     * @return
     */
    @PostMapping("/search")
    @ApiOperation(value = "订单分页模糊查询", notes = "支持订单编号、客户名称、车牌号模糊查询，状态精准查询")
    public Ret<PageInfo<Plan.Entity>> searchPlan(
            @RequestBody
            @ApiParam(value = "分页参数+查询条件", required = true)
            @Valid Pg<Plan.Entity, Plan.SearchVo> pg // @Valid触发Pg内pageNum/pageSize的@NotNull校验
    ) {
        // 直接调用Service方法（异常由全局处理器统一捕获）
        PageInfo<Plan.Entity> pageInfo = service.search(pg);
        return Ret.ok( pageInfo,"订单模糊查询成功");
    }
}

