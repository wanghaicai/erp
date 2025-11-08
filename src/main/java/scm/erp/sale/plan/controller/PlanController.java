package scm.erp.sale.plan.controller;

//import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.data.domain.Page;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import scm.erp.core.domain.Pg;
import scm.erp.core.domain.Ret;
import scm.erp.sale.plan.domain.Plan;
import scm.erp.sale.plan.service.PlanService;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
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

    @PostMapping("/page")
    public Ret<Object> page(
            @Validated @RequestBody Pg<Plan.Entity, Plan.SearchVo> pg) {
        PageInfo<Plan.Entity> pageInfo = pg
                .startPage()
                .selectPage(() -> this.service.list(pg.getPageData()))
                .closePage()
                .getPageInfo();
        return Ret.ok(pageInfo);
    }



//    @PostMapping("/search-plan")
//    public Ret<List<Plan.searchPlanCodeVo>> searchPlanCode(
//            @RequestBody @Validated Plan.SearchVo searchVo) {
//        List<Plan.searchPlanCodeVo> planCode = service.searchPlanCode(searchVo);
//        return Ret.ok(planCode);
//    }

//    /**
//     * 导出
//     *
//     * @param searchVo 查询结果
//     * @param response 查询条件
//     */
//    @PostMapping("/export")
//    public void export(
//            @RequestBody @Validated Category.SearchVo searchVo,
//            HttpServletResponse response) {
//        try {
//            // 查询结果 categoryList
//            List<Category.Entity> categoryList = this.service.list(searchVo);
//            // 导出数据 excelExportVoList
//            List<Category.ExcelExportVo> excelExportVoList = categoryList
//                    .stream()
//                    .map(el -> el.convert(Category.ExcelExportVo.class))
//                    .collect(Collectors.toList());
//            processExcelDownloadHead(response, "品类导出结果");
//            // 写入excel
//            EasyExcel
//                    .write(response.getOutputStream(), Category.ExcelExportVo.class)
//                    .sheet("导出结果")
//                    .doWrite(excelExportVoList);
//        } catch (IOException e) {
//            throw new RuntimeException("生成Excel文件出错!");
//        }
//    }
//
//    /**
//     * 下载模板
//     *
//     * @param response
//     */
//    @GetMapping("/download")
//    public void download(HttpServletResponse response) {
//        try {
//            processExcelDownloadHead(response, "品类导入模板");
//            // 写入excel
//            EasyExcel
//                    .write(response.getOutputStream(), Category.ExcelVo.class)
//                    .sheet("导入模板")
//                    .doWrite(new ArrayList<>());
//        } catch (IOException e) {
//            throw new RuntimeException("生成Excel模板文件出错!");
//        }
//    }
//
//    /**
//     * 导入
//     *
//     * @param response
//     * @param file     导入文件
//     * @throws IOException
//     */
//    @PostMapping("/import")
//    public void importList(
//            HttpServletResponse response,
//            @RequestPart("file") MultipartFile file) throws IOException {
//        service.upload(response, file);
//    }

    /**
     * 启用
     *
     * @param id
     * @return
     */
    @PostMapping("/enable/{id}")
    public Ret<Integer> enable(
            @PathVariable @NotEmpty(message = "id不能为空！") String id) {
        int i = this.service.updateStatusEnable(id);
        return Ret.ok(i);
    }

    /**
     * 禁用
     *
     * @param id
     * @return
     */
    @PostMapping("/disable/{id}")
    public Ret<Integer> disable(
            @PathVariable @NotEmpty(message = "id不能为空！") String id) {
        int i = this.service.updateStatusDisable(id);
        return Ret.ok(i);
    }

    /**
     * excel处理
     *
     * @param response
     * @param fileName
     * @throws UnsupportedEncodingException
     */
    private void processExcelDownloadHead(HttpServletResponse response, String fileName)
            throws UnsupportedEncodingException {


//        response.reset();
//        response.setHeader("Access-Control-Allow-Origin", "*");
//        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE");
//        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
//        response.setHeader("Access-Control-Max-Age", "3600");
//        response.setHeader("Access-Control-Allow-Headers", "x-requested-with");
//        response.setHeader("Access-Control-Allow-Credentials", "true"); //是否支持cookie跨域
//        response.setHeader("Access-Control-Expose-Headers", "Content-Disposition");
//        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
//        response.setCharacterEncoding("utf-8");
//        fileName = URLEncoder
//                .encode(fileName, StandardCharsets.UTF_8)
//                .replaceAll("\\+", "%20");
//        response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
//        response.reset();

        response.setHeader("Access-Control-Expose-Headers",
                "Content-Disposition, Origin, X-Requested-With, Content-Type, Accept, Connection, User-Agent, Cookie, File-Name");
//            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setContentType("application/octet-stream");
        String encodeFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "attachment;filename=" + encodeFileName);
        response.setHeader("File-Name", encodeFileName);
    }
}
