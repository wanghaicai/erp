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
     * 新增合同
     * @param vo 合同新增参数
     * @return 合同ID
     */
    @PostMapping("/insert")
    @ApiOperation(value = "新增合同", notes = "新增合同信息，返回生成的合同ID")
    public ResponseEntity<String> insert(
            @ApiParam(name = "vo", value = "合同新增参数", required = true)
            @Valid @RequestBody Contract.Vo vo) {
        try {
            String contractId = contractService.insert(vo);
            log.info("新增合同成功，合同ID：{}", contractId);
            return new ResponseEntity<>(contractId, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("新增合同失败", e);
            throw new RuntimeException("新增合同失败：" + e.getMessage());
        }
    }

    /**
     * 更新合同
     * @param vo 合同更新参数
     * @return 更新结果（true=成功，false=无数据更新）
     */
    @PutMapping("/update")
    @ApiOperation(value = "更新合同", notes = "根据合同ID更新合同信息，返回是否更新成功")
    public ResponseEntity<Boolean> update(
            @ApiParam(name = "vo", value = "合同更新参数（需包含ID）", required = true)
            @Valid @RequestBody Contract.Vo vo) {
        try {
            Boolean result = contractService.update(vo);
            if (result) {
                log.info("更新合同成功，合同ID：{}", vo.getId());
            } else {
                log.warn("更新合同无数据变更，合同ID：{}", vo.getId());
            }
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("更新合同失败，合同ID：{}", vo.getId(), e);
            throw new RuntimeException("更新合同失败：" + e.getMessage());
        }
    }

    /**
     * 批量物理删除合同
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

    // ========== 全局异常处理
//    @ExceptionHandler(IllegalArgumentException.class)
//    public ResponseEntity<String> handleIllegalArgument(IllegalArgumentException e) {
//        return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
//    }
//
//    @ExceptionHandler(RuntimeException.class)
//    public ResponseEntity<String> handleRuntimeException(RuntimeException e) {
//        return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
//    }
}