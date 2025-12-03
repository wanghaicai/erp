package scm.erp.sale.order.controller;
import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.IPage;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import jakarta.servlet.http.HttpServletResponse;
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

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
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

//    /**
//     *分页
//     */
//    @PostMapping("/page")
//    public Ret<Object> page(
//            @Validated @RequestBody Pg<Order.Entity, Order.SearchVo> pg) {
//        PageInfo<Order.Entity> pageInfo = pg
//                .startPage()
//                .selectPage(() -> this.service.list(pg.getPageData()))
//                .closePage()
//                .getPageInfo();
//        return Ret.ok(pageInfo);
//    }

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
    @GetMapping("/download")
    public void download(HttpServletResponse response) {
        try {
            processExcelDownloadHead(response, "品系导入模板");
            EasyExcel
                    .write(response.getOutputStream(), Order.ExcelExportVo.class)
                    .sheet("导入模板")
                    .doWrite(new ArrayList<>());
        } catch (IOException e) {
            throw new RuntimeException("下载模板失败!");
        }
    }
    void processExcelDownloadHead(HttpServletResponse response, String fileName)
            throws UnsupportedEncodingException {
        response.setHeader("Access-Control-Expose-Headers",
                "Content-Disposition");
        response.setContentType("application/octet-stream");
        String encodeFileName = URLEncoder.encode(fileName+ ".xlsx", StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + encodeFileName+";fileType=xlsx");

    }
    /**
     * 订单分页模糊查询（支持多条件组合+参数校验+异常统一响应）
     * @param pg 分页参数+模糊查询条件封装（Pg工具类，含pageNum/pageSize/pageData）
     * @return 标准化分页响应（含总条数、数据列表、分页信息）
     */
    @PostMapping("/search")
    @ApiOperation(value = "订单分页模糊查询", notes = "支持订单编号、客户名称、车牌号模糊查询，状态精准查询")
    public Ret<PageInfo<Order.Entity>> searchOrder(
            @RequestBody
            @ApiParam(value = "分页参数+查询条件", required = true)
            @Valid Pg<Order.Entity, Order.SearchVo> pg // @Valid触发Pg内pageNum/pageSize的@NotNull校验
    ) {
        // 直接调用Service方法（异常由全局处理器统一捕获）
        PageInfo<Order.Entity> pageInfo = service.search(pg);
        return Ret.ok( pageInfo,"订单模糊查询成功");
    }
}

