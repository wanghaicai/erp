package scm.erp.car.controller;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.car.domain.Car;
import scm.erp.car.enums.CarCheckStatusEnum;
import scm.erp.car.enums.CarStatusEnum;
import scm.erp.car.mapper.CarMapper;
import scm.erp.car.service.CarService;
import scm.erp.common.response.Result;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 车辆管理Controller
 */
@Slf4j
@RestController
@RequestMapping("/car")

public class CarController {

    private final CarService carService;
    private final CarMapper carMapper;
    public CarController(CarService service, CarMapper carMapper){
        this.carService = service;
        this.carMapper = carMapper;
    }

    /**
     * 分页查询车辆列表
     */
    @PostMapping("/search")
    public Result<PageInfo<Car.Entity>> search(@RequestBody Pg<Car.Entity, Car.SearchVo> pg) {
        try {
            PageInfo<Car.Entity> pageInfo = carService.search(pg);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.warn("分页查询车辆失败：{}", e.getMessage());
            return Result.serverError(e.getMessage());
        } catch (Exception e) {
            log.error("分页查询车辆系统异常", e);
            return Result.serverError("查询失败，请联系管理员");
        }
    }

    /**
     * 单个新增车辆
     */
    @PostMapping("/add")
    public Result<String> add(@RequestBody Car.Vo vo) {
        try {
            // 补充基础字段
            vo.setCreateTime(LocalDateTime.now());
            vo.setUpdateTime(LocalDateTime.now());
            vo.setDeleteFlag(0); // 未删除
            vo.setCheckStatus(1); // 默认未审核
            vo.setStatus(0); // 默认启用
            String id = carService.insert(vo);
            return Result.success(id);
        } catch (Exception e) {
            log.error("新增车辆失败", e);
            return Result.serverError("新增失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询车辆详情
     */
    @GetMapping("/{id}")
    public Result<Car.Vo> getById(@PathVariable String id) {
        try {
            Car.Vo vo = carService.one(id);
            if (vo == null) {
                return Result.serverError("车辆不存在");
            }
            return Result.success(vo);
        } catch (Exception e) {
            log.error("查询车辆详情失败", e);
            return Result.serverError("查询失败：" + e.getMessage());
        }
    }

    /**
     * 更新车辆信息
     *
     * @param vo 车辆更新参数VO
     * @return 统一返回结果
     */
    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody Car.Vo vo) {
        // 1. 基础参数校验：ID不能为空
        if (vo == null || vo.getId() == null) {
            log.warn("更新车辆信息失败：参数为空或车辆ID未传");
            Result<Boolean> failResult = new Result<>();
            failResult.setCode(400);
            failResult.setMsg("更新失败：车辆ID不能为空");
            failResult.setData(false);
            return failResult;
        }

        try {
            // 2. 先查询数据库中真实的车辆信息（关键：获取最新状态）
            Car.Vo dbCar = carService.one(vo.getId());
            if (dbCar == null) {
                // 数据库中无此车辆，直接返回“数据不存在”
                Result<Boolean> failResult = new Result<>();
                failResult.setCode(404);
                failResult.setMsg("更新失败：车辆ID=" + vo.getId() + " 不存在");
                failResult.setData(false);
                return failResult;
            }

            // 3. 提前判断：如果数据库中车辆已审核，直接拒绝更新（无需执行update）
            if (dbCar.getCheckStatus() != null && dbCar.getCheckStatus() == 1) {
                log.info("更新失败：车辆ID={} 已审核，不允许修改", vo.getId());
                Result<Boolean> failResult = new Result<>();
                failResult.setCode(403);
                failResult.setMsg("更新失败：车辆ID=" + vo.getId() + " 已审核，不允许修改");
                failResult.setData(false);
                return failResult;
            }

            // 4. 执行更新逻辑（此时已排除“已审核”和“数据不存在”场景）
            vo.setUpdateTime(LocalDateTime.now());
            Boolean success = carService.update(vo);

            // 5. 处理更新结果（仅可能是“更新成功”或“数据未变更”）
            if (success) {
                return Result.success(true);
            } else {
                Result<Boolean> failResult = new Result<>();
                failResult.setCode(200); // 数据未变更返回200（非错误，只是无更新）
                failResult.setMsg("更新失败：车辆ID=" + vo.getId() + " 数据未发生变更");
                failResult.setData(false);
                return failResult;
            }

        } catch (Exception e) {
            // 6. 系统异常处理
            log.error("修改车辆信息失败，车辆ID：{}", vo.getId(), e);
            Result<Boolean> errorResult = new Result<>();
            errorResult.setCode(500);
            errorResult.setMsg("修改失败：系统异常，请联系管理员");
            errorResult.setData(false);
            return errorResult;
        }
    }
    /**
     * 批量物理删除
     */
    @DeleteMapping("/batch/delete")
    public Result<Void> batchDelete(@RequestBody List<String> ids) {
        try {
            carService.deleteByIds(ids);
            return Result.success();
        } catch (IllegalArgumentException e) {
            log.warn("批量删除车辆失败：{}", e.getMessage());
            return Result.serverError(e.getMessage());
        } catch (Exception e) {
            log.error("批量删除车辆失败", e);
            return Result.serverError("删除失败：" + e.getMessage());
        }
    }

    /**
     * 批量修改启用/禁用状态
     *
     * @param ids        车辆ID列表
     * @param statusCode 状态值：0-启用，1-禁用
     */
    @PutMapping("/batch/status")
    public Result<Void> updateStatus(@RequestParam List<String> ids, @RequestParam Integer statusCode) {
        try {
            carService.updateStatus(ids, statusCode);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.serverError(e.getMessage());
        } catch (BusinessException e) {
            return Result.serverError(e.getMessage());
        } catch (Exception e) {
            log.error("批量修改车辆状态失败", e);
            return Result.serverError("修改状态失败，请联系管理员");
        }
    }

    /**
     * 批量修改审核状态
     *
     * @param ids             车辆ID列表
     * @param checkStatusCode 审核状态值：0-已审核，1-未审核
     */
    @PutMapping("/batch/check-status")
    public Result<Void> updateCheckStatus(@RequestParam List<String> ids, @RequestParam Integer checkStatusCode) {
        try {
            carService.updateCheckStatus(ids, checkStatusCode);
            return Result.success();
        } catch (IllegalArgumentException e) {
            return Result.serverError(e.getMessage());
        } catch (BusinessException e) {
            return Result.serverError(e.getMessage());
        } catch (Exception e) {
            log.error("批量修改车辆审核状态失败", e);
            return Result.serverError("修改审核状态失败，请联系管理员");
        }
    }

    /**
     * 【扩展】获取状态枚举列表（给前端用）
     */
    @GetMapping("/status/enum")
    public Result<List<CarStatusEnum>> getStatusEnum() {
        return Result.success(List.of(CarStatusEnum.values()));
    }

    /**
     * 【扩展】获取审核状态枚举列表（给前端用）
     */
    @GetMapping("/check-status/enum")
    public Result<List<CarCheckStatusEnum>> getCheckStatusEnum() {
        return Result.success(List.of(CarCheckStatusEnum.values()));
    }

    /**
     * Excel导入批量新增车辆
     */
    @PostMapping("/import")
    public Result<String> importCar(@RequestParam("file") MultipartFile file) {
        // 1. 文件校验
        if (file == null || file.isEmpty()) {
            return Result.serverError("导入文件不能为空");
        }
        if (!Objects.requireNonNull(file.getOriginalFilename()).endsWith(".xlsx") && !file.getOriginalFilename().endsWith(".xls")) {
            return Result.serverError("仅支持Excel格式文件（.xlsx/.xls）");
        }

        // 2. 读取Excel并解析
        List<Car.Vo> carVoList = new ArrayList<>();
        try (InputStream inputStream = file.getInputStream()) {
            // EasyExcel读取Excel（需定义Excel数据接收类）
            EasyExcel.read(inputStream, Car.CarImportData.class, new CarService.CarImportListener(carVoList))
                    .sheet() // 读取第一个sheet
                    .doRead();
        } catch (IOException e) {
            log.error("读取导入文件失败", e);
            return Result.serverError("文件读取失败：" + e.getMessage());
        }

        // 3. 批量新增
        if (carVoList.isEmpty()) {
            return Result.serverError("文件中无有效数据");
        }
        try {
            for (Car.Vo vo : carVoList) {
                // 补充基础字段
                vo.setId(java.util.UUID.randomUUID().toString().replace("-", ""));
                vo.setCreateTime(LocalDateTime.now());
                vo.setUpdateTime(LocalDateTime.now());
                vo.setDeleteFlag(0);
                vo.setCheckStatus(1); // 默认未审核
                vo.setStatus(0); // 默认启用
                carService.insert(vo);
            }
            log.info("Excel导入车辆成功，共导入{}条数据", carVoList.size());
            return Result.success("导入成功，共导入" + carVoList.size() + "条数据");
        } catch (Exception e) {
            log.error("批量导入车辆失败", e);
            return Result.serverError("导入失败：" + e.getMessage());
        }
    }
    /**
     * 下载车辆导入模板
     */
    @GetMapping("/import/template")
    public void downloadImportTemplate(HttpServletResponse response) {
        try {
            // 1. 设置响应头（指定文件名+格式）
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            // 文件名编码，避免中文乱码
            String fileName = URLEncoder.encode("车辆导入模板", StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            // 2. 生成模板（空数据，仅表头）
            EasyExcel.write(response.getOutputStream(), Car.CarImportTemplate.class)
                    .sheet("车辆导入数据") // Sheet名称
                    .registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()) // 自动适配列宽
                    .doWrite(new ArrayList<>()); // 空数据，仅生成表头

            log.info("车辆导入模板下载成功");
        } catch (IOException e) {
            log.error("下载车辆导入模板失败", e);
            // 异常时返回错误信息
            response.reset();
            response.setContentType("application/json");
            response.setCharacterEncoding("utf-8");
            try {
                response.getWriter().write("{\"code\":500,\"msg\":\"模板下载失败：" + e.getMessage() + "\"}");
            } catch (IOException ex) {
                log.error("返回模板下载错误信息失败", ex);
            }
        }
    }
}