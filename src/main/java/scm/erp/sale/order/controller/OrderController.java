package scm.erp.sale.order.controller;
import com.github.pagehelper.IPage;
import com.github.pagehelper.PageInfo;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.core.domain.Ret;
import scm.erp.sale.order.domain.Order;
import scm.erp.sale.order.enums.OrderStatus;
import scm.erp.sale.order.service.OrderService;
import java.util.Collections;
@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService service;
    public  OrderController(OrderService service) {
        this.service = service;
    }
    /**
     * 查询单条（未用）
     *
     * @param id 数据ID
     * @return PlanVo 查询结果
     */
    @GetMapping("/one/{id}")
    public Ret<Order.Vo> one(@PathVariable String id) {
        Order.Vo OrderVo = service.one(id);
        return Ret.ok(OrderVo);
    }
    /**
     * 新增
     *
     * @param vo 新增数据
     * @return 数据ID
     */
    @PostMapping("/insert")
    public Ret<String> insert(
            @Validated @RequestBody Order.Vo vo) {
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
            @Validated @RequestBody Order.Vo vo) {
        Boolean ret = service.update(vo);
        return Ret.ok(ret);
    }

    /**
     *分页
     */
    @PostMapping("/page")
    public Ret<Object> page(
            @Validated @RequestBody Pg<Order.Entity, Order.SearchVo> pg) {
        PageInfo<Order.Entity> pageInfo = pg
                .startPage()
                .selectPage(() -> this.service.list(pg.getPageData()))
                .closePage()
                .getPageInfo();
        return Ret.ok(pageInfo);
    }

    /**
     * 修改状态
     */
    @PostMapping("/status/{id}")
    public Ret<Integer> updateSingleStatus(
            @PathVariable @NotBlank(message = "id不能为空") String id,
            @RequestParam @NotNull(message = "状态类型不能为空") String statusType
    ) {
        Order.OrderStatusUpdateRequest request = new Order.OrderStatusUpdateRequest();
        request.setOrderStatus(OrderStatus.valueOf(statusType));
        request.setIds(Collections.singletonList(id));
        int updateCount = this.service.updateOrderStatus(request);
        return Ret.ok(updateCount);
    }


    /**
     * 批量修改状态
     */
    @PostMapping("/status/batch")
    public Ret<Integer> batchUpdateStatus(@RequestBody @Valid Order.OrderStatusUpdateRequest request) {
        int updateCount = this.service.updateOrderStatus(request);
        return Ret.ok(updateCount);
    }

    /**
     * 删除
     */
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
    @PostMapping("/search")
    public Ret<IPage<Order.Vo>> search(@Validated @RequestBody Pg<Order.SearchVo> pg) {
        // 1. 调用Service层，传入分页参数和搜索条件，获取分页结果
        IPage<Order.Vo> pageResult = service.search(pg.getPage(), pg.getParams());

        // 2. 将分页结果（包含数据列表和总条数等）返回给前端
        return Ret.ok(pageResult);
    }
}
