package scm.erp.freight.controller;

import com.github.pagehelper.PageInfo;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.core.domain.Ret;
import scm.erp.freight.domain.Freight;
import scm.erp.freight.service.FreightService;

@Slf4j
@RestController
@RequestMapping("/freight")
public class FreightController {
    private final FreightService service;

    public FreightController(FreightService freightService) {
        this.service = freightService;
    }

    @GetMapping("/one/{id}")
    public Ret<Freight.Vo> one(@PathVariable String id) {
        Freight.Vo freightVo = service.select(id);
        return Ret.ok(freightVo);
    }

    @PostMapping("/insert")
    public Ret<String> insert(@Validated @RequestBody Freight.Vo vo) {
        String id = service.insert(vo);
        return Ret.ok(id);
    }

    @PostMapping("/update")
    public Ret<Boolean> update(@Validated @RequestBody Freight.Vo vo) {
        Boolean ret = service.update(vo);
        return Ret.ok(ret);
    }

    @PostMapping("/delete/batch")
    public Ret<Boolean> delete(@RequestBody @Valid Freight.BatchDeleteRequest request) {
        try {
            service.delete(request.getIds());
            return Ret.ok(true);
        } catch (IllegalArgumentException e) {
            log.error("批量删除参数错误：", e);
            return Ret.fail(false, e.getMessage());
        } catch (BusinessException e) {
            log.error("批量删除业务异常：", e);
            return Ret.fail(false, e.getMessage());
        } catch (Exception e) {
            log.error("批量删除系统异常：", e);
            return Ret.fail(false, "删除失败，请联系管理员");
        }
    }

    @PostMapping("/search")
    @ApiOperation(value = "分页模糊查询")
    public Ret<PageInfo<Freight.Entity>> searchFreight(
            @RequestBody @ApiParam(value = "分页参数+查询条件", required = true)
            @Valid Pg<Freight.Entity, Freight.SearchVo> pg
    ) {
        PageInfo<Freight.Entity> pageInfo = service.search(pg);
        return Ret.ok(pageInfo, "模糊查询成功");
    }
}
