package scm.erp.sale.contract.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.sale.contract.domain.Contract;
import scm.erp.sale.contract.enums.ContractEnums;
import scm.erp.sale.contract.mapper.ContractMapper;

import java.io.IOException;

import java.util.List;
import java.util.UUID;

@Service
@Slf4j

public class ContractService {
    private static ContractMapper contractMapper;

    public ContractService(ContractMapper contractMapper) {
        this.contractMapper = contractMapper;
    }

    /**
     * 新增
     *
     * @param vo
     * @return
     */
    public String insert(Contract.Vo vo) {
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
        // ========== 处理附件 ==========
        handleAttachment(vo);
        log.info("准备新增合同...");
        int ret = contractMapper.insert(vo);
        log.info("新增合同结束：{}", ret);
        return vo.getId();
    }

    /**
     * 更新
     *
     * @param vo
     * @return
     */
    public Boolean update(Contract.Vo vo) {
        log.info("准备更新...");
        // ========== 处理附件 ==========
        handleAttachment(vo);
        int updateNum = contractMapper.update(vo);
        log.info("更新结果：{}", updateNum);
        return updateNum == 1;
    }

    /**
     * 统一处理附件：将MultipartFile转为byte[]，并填充附件元信息
     */
    private void handleAttachment(Contract.Vo vo) {
        MultipartFile file = vo.getFile();
        if (file == null || file.isEmpty()) {
            log.info("无附件需要上传，跳过文件处理");
            return;
        }

        try {
            // 1. 文件转二进制数组（存储到BLOB）
            byte[] fileBytes = file.getBytes();
            vo.setImage(fileBytes);

            // 2. 填充附件元信息
            vo.setFileName(file.getOriginalFilename());  // 原始文件名
            vo.setFileType(file.getContentType());        // 文件类型（如application/pdf）
            vo.setFileSize(file.getSize());               // 文件大小（字节）

            log.info("附件处理完成：文件名={}，大小={}字节，类型={}",
                    vo.getFileName(), vo.getFileSize(), vo.getFileType());
        } catch (IOException e) {
            log.error("附件处理失败", e);
            throw new RuntimeException("附件上传失败：" + e.getMessage());
        }
    }

    /**
     * 批量物理删除
     *
     * @param ids
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            log.warn("批量删除失败，ID列表为空");
            throw new IllegalArgumentException("删除的ID列表不能为空");
        }
        int deleteCount = contractMapper.deleteByIds(ids);
        if (deleteCount > 0) {
            log.info("批量删除成功，删除数量：{}", deleteCount, ids);
        } else {
            log.warn("批量删除无数据变更，未找到对应ID订单，传入的ID列表:{}", ids);
        }
    }

    /**
     * 批量逻辑删除
     *
     * @param ids
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void batchRemove(List<String> ids) {
        int idList = this.contractMapper.removeByIds(ids);
        if (idList > 0) {
            log.info("删除结果：{}", idList);
        }
    }

    /**
     * 批量更新合同状态
     *
     * @param param 批量更新参数
     * @return 实际更新条数
     */
    @Transactional(rollbackFor = Exception.class) // 事务控制：失败回滚
    public int batchUpdateStatus(Contract.ContractBatchUpdateStatusParam param) {
        // 1. 基础参数校验
        validateParam(param);

        // 2. 校验ID有效性（避免更新不存在/已删除数据）
        int validCount = contractMapper.countValidContractByIds(param.getIds());
        if (validCount == 0) {
            log.warn("批量更新合同状态：无有效合同ID，ids={}", param.getIds());
            throw new IllegalArgumentException("所选合同不存在或已删除，无法更新");
        }
        if (validCount < param.getIds().size()) {
            log.warn("批量更新合同状态：部分ID无效，传入{}条，有效{}条", param.getIds().size(), validCount);
            // 可选：抛出异常/仅警告继续执行
            // throw new IllegalArgumentException("部分合同ID不存在或已删除，请核对后重试");
        }

        // 3. 枚举值合法性校验（避免传入无效枚举值）
        validateEnumValue(param);

        // 4. 执行批量更新
        int updateCount = contractMapper.batchUpdateContractStatus(param);
        log.info("批量更新合同状态完成：操作人={}，传入ID数={}，有效ID数={}，实际更新数={}",
                param.getUpdateUser(), param.getIds().size(), validCount, updateCount);

        // 5. 返回更新条数
        return updateCount;
    }

    /**
     * 基础参数校验
     */
    private void validateParam(Contract.ContractBatchUpdateStatusParam param) {
        // 校验ID列表非空
        if (param.getIds() == null || param.getIds().isEmpty()) {
            throw new IllegalArgumentException("合同ID列表不能为空");
        }
        // 校验操作人非空
        if (param.getUpdateUser() == null || param.getUpdateUser().trim().isEmpty()) {
            throw new IllegalArgumentException("操作人ID不能为空");
        }
        // 校验至少有一个状态字段需要更新
        if (param.getContractStatus() == null
                && param.getPayType() == null
                && param.getDeliveryType() == null) {
            throw new IllegalArgumentException("至少选择一个需要更新的状态（合同状态/支付方式/交货方式）");
        }
    }

    /**
     * 枚举值合法性校验
     */
    private void validateEnumValue(Contract.ContractBatchUpdateStatusParam param) {
        // 校验合同状态枚举值
        if (param.getContractStatus() != null) {
            try {
                ContractEnums.ContractStatus.getByValue(param.getContractStatus());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的合同状态值：" + param.getContractStatus());
            }
        }
        // 校验支付方式枚举值
        if (param.getPayType() != null) {
            try {
                ContractEnums.PayType.getByValue(param.getPayType());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的支付方式值：" + param.getPayType());
            }
        }
        // 校验交货方式枚举值
        if (param.getDeliveryType() != null) {
            try {
                ContractEnums.DeliveryType.getByValue(param.getDeliveryType());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的交货方式值：" + param.getDeliveryType());
            }
        }
    }
}
