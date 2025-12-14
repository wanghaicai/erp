package scm.erp.sale.contract.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.sale.contract.domain.Contract;
import scm.erp.sale.contract.service.ContractService;


import java.util.List;

/**
 * 合同管理控制器
 * 提供合同新增、更新、删除、批量操作等接口
 */
@RestController
@RequestMapping("/contract")
@Api(tags = "合同管理接口")
@Slf4j
@Validated // 开启方法参数校验
public class ContractController {

    @Resource
    private ContractService contractService;


    /**
     * 新增合同（支持附件上传）
     *
     * @param vo   合同基本信息（表单参数）
     * @param file 附件文件（可选）
     * @return 合同ID
     */
    @PostMapping(value = "/insert", consumes = "multipart/form-data")
    @ApiOperation(value = "新增合同（含附件）", notes = "新增合同信息，支持上传附件（PDF/图片等）")
    public ResponseEntity<String> insert(
            @ApiParam(name = "vo", value = "合同基本信息", required = true)
            @Valid @RequestPart("vo") Contract.Vo vo,  // 表单JSON参数
            @ApiParam(name = "file", value = "附件文件（可选）", required = false)
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            // 将文件传入VO
            vo.setFile(file);
            String contractId = contractService.insert(vo);
            log.info("新增合同（含附件）成功，合同ID：{}", contractId);
            return new ResponseEntity<>(contractId, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("新增合同失败", e);
            throw new RuntimeException("新增合同失败：" + e.getMessage());
        }
    }

    /**
     * 更新合同（支持附件更新）
     *
     * @param vo   合同基本信息
     * @param file 新附件（可选，不传则不更新附件）
     * @return 更新结果
     */
    @PutMapping(value = "/update", consumes = "multipart/form-data")
    @ApiOperation(value = "更新合同（含附件）", notes = "更新合同信息，支持替换附件")
    public ResponseEntity<Boolean> update(
            @ApiParam(name = "vo", value = "合同基本信息（含ID）", required = true)
            @Valid @RequestPart("vo") Contract.Vo vo,
            @ApiParam(name = "file", value = "新附件（可选）", required = false)
            @RequestPart(value = "file", required = false) MultipartFile file) {
        try {
            vo.setFile(file);
            Boolean result = contractService.update(vo);
            if (result) {
                log.info("更新合同（含附件）成功，合同ID：{}", vo.getId());
            } else {
                log.warn("更新合同（含附件）无数据变更，合同ID：{}", vo.getId());
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("更新合同失败，合同ID：{}", vo.getId(), e);
            throw new RuntimeException("更新合同失败：" + e.getMessage());
        }
    }

    /**
     * 批量物理删除合同
     *
     * @param ids 合同ID列表
     * @return 无返回值（成功=204 No Content）
     */
    @DeleteMapping("/delete/physical")
    @ApiOperation(value = "批量物理删除合同", notes = "永久删除合同数据，谨慎使用")
    public ResponseEntity<Void> deleteByIds(
            @ApiParam(name = "ids", value = "合同ID列表", required = true)
            @NotEmpty(message = "删除的ID列表不能为空")
            @RequestParam("ids") List<String> ids) {
        try {
            contractService.deleteByIds(ids);
            log.info("批量物理删除合同成功，ID列表：{}", ids);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            log.warn("批量物理删除合同参数异常：{}", e.getMessage());
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            log.error("批量物理删除合同失败，ID列表：{}", ids, e);
            throw new RuntimeException("批量物理删除合同失败：" + e.getMessage());
        }
    }

    /**
     * 批量逻辑删除合同
     *
     * @param ids 合同ID列表
     * @return 无返回值（成功=204 No Content）
     */
    @DeleteMapping("/delete/logical")
    @ApiOperation(value = "批量逻辑删除合同", notes = "标记合同为删除状态（delete_flag=1），可恢复")
    public ResponseEntity<Void> batchRemove(
            @ApiParam(name = "ids", value = "合同ID列表", required = true)
            @NotEmpty(message = "删除的ID列表不能为空")
            @RequestParam("ids") List<String> ids) {
        try {
            contractService.batchRemove(ids);
            log.info("批量逻辑删除合同成功，ID列表：{}", ids);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("批量逻辑删除合同失败，ID列表：{}", ids, e);
            throw new RuntimeException("批量逻辑删除合同失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新合同状态
     *
     * @param param 批量更新参数（包含ID列表、待更新状态、操作人）
     * @return 实际更新的合同数量
     */
    @PutMapping("/batch/update-status")
    @ApiOperation(value = "批量更新合同状态", notes = "支持批量更新合同状态/支付方式/交货方式，仅更新未删除的合同")
    public ResponseEntity<Integer> batchUpdateStatus(
            @ApiParam(name = "param", value = "批量更新参数", required = true)
            @Valid @RequestBody Contract.ContractBatchUpdateStatusParam param) {
        try {
            int updateCount = contractService.batchUpdateStatus(param);
            log.info("批量更新合同状态完成，操作人：{}，更新数量：{}", param.getUpdateUser(), updateCount);
            return ResponseEntity.ok(updateCount);
        } catch (IllegalArgumentException e) {
            log.warn("批量更新合同状态参数异常：{}", e.getMessage());
            throw new IllegalArgumentException(e.getMessage());
        } catch (Exception e) {
            log.error("批量更新合同状态失败", e);
            throw new RuntimeException("批量更新合同状态失败：" + e.getMessage());
        }
    }

}