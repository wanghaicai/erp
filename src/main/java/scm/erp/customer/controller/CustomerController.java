package scm.erp.customer.controller;

import com.github.pagehelper.PageInfo;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.common.response.Result;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.customer.domain.Customer;
import scm.erp.customer.service.CustomerService;


import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 客户接口控制器
 */
@Slf4j
@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * 分页条件查询客户
     */
    @PostMapping("/search")
    public Result<PageInfo<Customer.Entity>> search(@RequestBody Pg<Customer.Entity, Customer.Search> pg) {
        try {
            PageInfo<Customer.Entity> pageInfo = customerService.search(pg);
            return Result.success(pageInfo);
        } catch (BusinessException e) {
            log.warn("分页查询客户失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("分页查询客户系统异常", e);
            return Result.serverError("查询失败，请联系管理员");
        }
    }

    /**
     * 新增客户（支持文件上传）
     */
    @PostMapping(value = "/add", consumes = "multipart/form-data")
    public Result<String> add(
            @Valid @RequestPart("entity") Customer.Entity entity,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "accessoryFile", required = false) MultipartFile accessoryFile
    ) {
        try {
            // 绑定临时文件字段
            entity.setImageFile(imageFile);
            entity.setAccessoryFile(accessoryFile);
            String id = customerService.insert(entity);
            return Result.success(id);
        } catch (BusinessException e) {
            log.warn("新增客户失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("新增客户系统异常", e);
            return Result.serverError("新增失败，请联系管理员");
        }
    }

    /**
     * 根据ID查询客户详情
     */
    @GetMapping("/{id}")
    public Result<Customer.Vo> getById(@PathVariable String id) {
        try {
            Customer.Vo vo = customerService.one(id);
            if (vo == null) {
                return Result.fail(403,"客户不存在");
            }
            return Result.success(vo);
        } catch (BusinessException e) {
            log.warn("查询客户详情失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("查询客户详情系统异常", e);
            return Result.serverError("查询失败，请联系管理员");
        }
    }

    /**
     * 更新客户（支持文件上传）
     */
    @PutMapping(value = "/update", consumes = "multipart/form-data")
    public Result<Boolean> update(
            @Valid @RequestPart("entity") Customer.Entity entity,
            @RequestPart(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestPart(value = "accessoryFile", required = false) MultipartFile accessoryFile
    ) {
        try {
            // 绑定临时文件字段
            entity.setImageFile(imageFile);
            entity.setAccessoryFile(accessoryFile);
            Boolean success = customerService.update(entity);
            return Result.success(success);
        } catch (BusinessException e) {
            log.warn("更新客户失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("更新客户系统异常", e);
            return Result.serverError("更新失败，请联系管理员");
        }
    }

    /**
     * 批量删除客户
     */
    @DeleteMapping("/batch/delete")
    public Result<Void> batchDelete(@RequestBody List<String> ids) {
        try {
            customerService.deleteByIds(ids);
            return Result.success();
        } catch (BusinessException e) {
            log.warn("批量删除客户失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("批量删除客户系统异常", e);
            return Result.serverError("删除失败，请联系管理员");
        }
    }

    /**
     * 批量更新客户状态
     */
    @PutMapping("/batch/status")
    public Result<Void> updateStatus(
            @RequestParam List<String> ids,
            @RequestParam Integer statusCode
    ) {
        try {
            customerService.updateStatus(ids, statusCode);
            return Result.success();
        } catch (BusinessException e) {
            log.warn("批量更新客户状态失败：{}", e.getMessage());
            return Result.fail(403,e.getMessage());
        } catch (Exception e) {
            log.error("批量更新客户状态系统异常", e);
            return Result.serverError("修改状态失败，请联系管理员");
        }
    }

    /**
     * 下载图片
     */
    @GetMapping("/download/image/{id}")
    public ResponseEntity<byte[]> downloadImage(@PathVariable String id) {
        try {
            // 获取文件二进制数据
            byte[] data = customerService.downloadFile(id, true);
            if (data == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            // 获取文件元信息
            Customer.Entity meta = customerService.getFileMetaInfo(id, true);
            // 构建响应头
            HttpHeaders headers = new HttpHeaders();
            String fileName = URLEncoder.encode(meta.getImageFileName(), StandardCharsets.UTF_8);
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setContentType(MediaType.parseMediaType(meta.getImageFileType()));
            // 返回响应
            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (BusinessException e) {
            log.warn("下载图片失败：{}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("下载图片系统异常", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 下载附件
     */
    @GetMapping("/download/accessory/{id}")
    public ResponseEntity<byte[]> downloadAccessory(@PathVariable String id) {
        try {
            // 获取文件二进制数据
            byte[] data = customerService.downloadFile(id, false);
            if (data == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
            // 获取文件元信息
            Customer.Entity meta = customerService.getFileMetaInfo(id, false);
            // 构建响应头
            HttpHeaders headers = new HttpHeaders();
            String fileName = URLEncoder.encode(meta.getAccessoryFileName(), StandardCharsets.UTF_8);
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setContentType(MediaType.parseMediaType(meta.getAccessoryFileType()));
            // 返回响应
            return new ResponseEntity<>(data, headers, HttpStatus.OK);
        } catch (BusinessException e) {
            log.warn("下载附件失败：{}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("下载附件系统异常", e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}