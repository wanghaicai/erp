package scm.erp.dict.controller;



import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import scm.erp.core.domain.Ret;
import scm.erp.dict.domain.Dict;
import scm.erp.dict.service.DictService;
import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/sys/module-type")
@Api(tags = "通用模块类型管理（所有模块的类型设置）")
public class DictController {
    private final DictService dictService;

    public DictController(DictService dictService) {
        this.dictService = dictService;
    }

    @PostMapping("/insert")
    @ApiOperation("新增模块类型（如货运模块的空运/陆运）")
    public Ret<String> insert(@Valid @RequestBody Dict.Vo vo) {
        try {
            String id = dictService.insert(vo);
            return Ret.ok(id, "新增类型成功");
        } catch (Exception e) {
            log.error("新增类型失败：{}", vo, e);
            return Ret.fail(null, e.getMessage());
        }
    }

    @PostMapping("/update")
    @ApiOperation("修改模块类型")
    public Ret<Boolean> update(@Valid @RequestBody Dict.Vo vo) {
        try {
            Boolean success = dictService.update(vo);
            return Ret.ok(success, success ? "修改成功" : "修改失败");
        } catch (Exception e) {
            log.error("修改类型失败：{}", vo, e);
            return Ret.fail(null, e.getMessage());
        }
    }

    @GetMapping("/one/{id}")
    @ApiOperation("按ID查询模块类型")
    public Ret<Dict.Vo> selectById(@PathVariable String id) {
        try {
            Dict.Vo vo = dictService.selectById(id);
            return Ret.ok(vo);
        } catch (Exception e) {
            log.error("查询类型失败：{}", id, e);
            return Ret.fail(null, e.getMessage());
        }
    }

    @GetMapping("/module/{moduleCode}")
    @ApiOperation("按模块编码查询所有有效类型（供前端下拉选择）")
    public Ret<List<Dict.Entity>> selectValidByModule(@PathVariable String moduleCode) {
        try {
            List<Dict.Entity> list = dictService.selectValidByModule(moduleCode);
            return Ret.ok(list);
        } catch (Exception e) {
            log.error("查询模块类型失败：{}", moduleCode, e);
            return Ret.fail(null, e.getMessage());
        }
    }

    @PostMapping("/delete/batch")
    @ApiOperation("批量删除模块类型")
    public Ret<Boolean> delete(@RequestBody List<String> ids) {
        try {
            dictService.delete(ids);
            return Ret.ok(true, "删除成功");
        } catch (Exception e) {
            log.error("删除类型失败：{}", ids, e);
            return Ret.fail(false, e.getMessage());
        }
    }
}