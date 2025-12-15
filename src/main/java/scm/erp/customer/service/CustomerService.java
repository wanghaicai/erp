package scm.erp.customer.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.customer.domain.Customer;
import scm.erp.customer.enums.CustomerEnums;
import scm.erp.customer.mapper.CustomerMapper;

import jakarta.validation.Valid;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 客户业务服务层
 */
@Slf4j
@Service
public class CustomerService {

    private final CustomerMapper customerMapper;

    public CustomerService(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    /**
     * 新增客户
     * @param entity 客户实体（包含临时文件字段）
     * @return 客户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public String insert(@Valid Customer.Entity entity) {
        // 基础参数校验
        if (entity == null || !StringUtils.hasText(entity.getCustomerName())) {
            throw new BusinessException("供应商名称不能为空");
        }

        // 填充基础字段
        String id = UUID.randomUUID().toString().replace("-", "");
        entity.setId(id);
        entity.setCreateTime(LocalDateTime.now());
        entity.setUpdateTime(LocalDateTime.now());
        entity.setDeleteFlag(0);
        entity.setStatus(CustomerEnums.ENABLE.getCode()); // 默认启用

        // 处理文件字段（MultipartFile转byte[] + 元信息）
        handleFileFields(entity);

        // 执行新增
        int ret = customerMapper.insert(entity);
        if (ret != 1) {
            throw new BusinessException("新增客户失败");
        }
        log.info("新增客户成功，ID：{}", id);
        return id;
    }

    /**
     * 更新客户
     * @param entity 客户实体
     * @return 是否更新成功
     */
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(@Valid Customer.Entity entity) {
        // 参数校验
        if (entity == null || !StringUtils.hasText(entity.getId())) {
            throw new BusinessException("客户ID不能为空");
        }

        // 校验数据存在性
        Customer.Entity dbEntity = customerMapper.selectById(entity.getId());
        if (dbEntity == null) {
            throw new BusinessException("客户不存在");
        }

        // 填充更新字段
        entity.setUpdateTime(LocalDateTime.now());

        // 处理文件字段（无新文件则沿用原数据）
        handleFileFields(entity, dbEntity);

        // 执行更新
        int updateNum = customerMapper.update(entity);
        log.info("更新客户{}，影响行数：{}", entity.getId(), updateNum);
        return updateNum == 1;
    }

    /**
     * 根据ID查询客户（含Base64转换）
     * @param id 客户ID
     * @return 客户VO
     */
    public Customer.Vo one(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("客户ID不能为空");
        }

        Customer.Entity entity = customerMapper.selectById(id);
        if (entity == null) {
            log.warn("客户ID：{} 不存在", id);
            return null;
        }

        // 转换为VO并处理Base64
        Customer.Vo vo = new Customer.Vo();
        org.springframework.beans.BeanUtils.copyProperties(entity, vo);
        // 二进制转Base64（前端展示用）
        if (entity.getImage() != null) {
            vo.setImageBase64(Base64.getEncoder().encodeToString(entity.getImage()));
        }
        if (entity.getAccessory() != null) {
            vo.setAccessoryBase64(Base64.getEncoder().encodeToString(entity.getAccessory()));
        }

        return vo;
    }

    /**
     * 批量删除客户
     * @param ids 客户ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("删除的客户ID列表不能为空");
        }

        int delNum = customerMapper.deleteByIds(ids);
        log.info("批量删除客户，删除数量：{}，ID列表：{}", delNum, ids);
    }

    /**
     * 分页条件查询客户
     * @param pg 分页+查询条件
     * @return 分页结果
     */
    public PageInfo<Customer.Entity> search(Pg<Customer.Entity, Customer.Search> pg) {
        if (pg == null) {
            throw new BusinessException("分页参数不能为空");
        }

        Customer.Search search = getValidSearchVo(pg.getCondition());
        try {
            PageHelper.startPage(pg.getPageNum(), pg.getPageSize());
            List<Customer.Entity> list = customerMapper.searchByCondition(search);
            return new PageInfo<>(list);
        } catch (Exception e) {
            log.error("分页查询客户失败，条件：{}", search, e);
            throw new BusinessException("查询客户失败，请联系管理员");
        }
    }

    /**
     * 批量更新客户状态
     * @param ids 客户ID列表
     * @param statusCode 状态码（0-启用，1-禁用）
     * @return 影响行数
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(List<String> ids, Integer statusCode) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("客户ID列表不能为空");
        }

        // 校验状态合法性
        CustomerEnums status = CustomerEnums.getByCode(statusCode);
        if (status == null) {
            throw new BusinessException("状态码不合法");
        }

        int updateNum = customerMapper.updateStatus(ids, statusCode);
        log.info("批量更新客户状态为{}，影响行数：{}", status.getDesc(), updateNum);
        return updateNum;
    }

    // ========== 私有工具方法 ==========

    /**
     * 处理文件字段（新增场景）
     */
    private void handleFileFields(Customer.Entity entity) {
        handleFileFields(entity, null);
    }

    /**
     * 处理文件字段（新增/更新通用）
     * @param entity 当前实体
     * @param dbEntity 数据库原实体（更新场景）
     */
    private void handleFileFields(Customer.Entity entity, Customer.Entity dbEntity) {
        try {
            // 处理图片文件
            MultipartFile imageFile = entity.getImageFile();
            if (imageFile != null && !imageFile.isEmpty()) {
                // 校验文件大小（最大5MB）
                long maxImageSize = 5 * 1024 * 1024;
                if (imageFile.getSize() > maxImageSize) {
                    throw new BusinessException("图片大小不能超过5MB");
                }
                // 校验文件类型（仅允许图片）
                String imageType = imageFile.getContentType();
                if (imageType == null || !imageType.startsWith("image/")) {
                    throw new BusinessException("仅支持上传图片类型文件（jpg/png等）");
                }
                // 赋值二进制+元信息
                entity.setImage(imageFile.getBytes());
                entity.setImageFileName(imageFile.getOriginalFilename());
                entity.setImageFileType(imageType);
                entity.setImageFileSize(imageFile.getSize());
            } else if (dbEntity != null) {
                // 更新场景：无新文件则沿用原数据
                entity.setImage(dbEntity.getImage());
                entity.setImageFileName(dbEntity.getImageFileName());
                entity.setImageFileType(dbEntity.getImageFileType());
                entity.setImageFileSize(dbEntity.getImageFileSize());
            }

            // 处理附件文件（最大10MB）
            MultipartFile accessoryFile = entity.getAccessoryFile();
            if (accessoryFile != null && !accessoryFile.isEmpty()) {
                long maxAccessorySize = 10 * 1024 * 1024;
                if (accessoryFile.getSize() > maxAccessorySize) {
                    throw new BusinessException("附件大小不能超过10MB");
                }
                // 赋值二进制+元信息
                entity.setAccessory(accessoryFile.getBytes());
                entity.setAccessoryFileName(accessoryFile.getOriginalFilename());
                entity.setAccessoryFileType(accessoryFile.getContentType());
                entity.setAccessoryFileSize(accessoryFile.getSize());
            } else if (dbEntity != null) {
                // 更新场景：无新文件则沿用原数据
                entity.setAccessory(dbEntity.getAccessory());
                entity.setAccessoryFileName(dbEntity.getAccessoryFileName());
                entity.setAccessoryFileType(dbEntity.getAccessoryFileType());
                entity.setAccessoryFileSize(dbEntity.getAccessoryFileSize());
            }
        } catch (IOException e) {
            log.error("文件转换失败", e);
            throw new BusinessException("文件处理失败：" + e.getMessage());
        }
    }

    /**
     * 校验并处理查询条件
     */
    private Customer.Search getValidSearchVo(Customer.Search search) {
        Customer.Search validVo = Optional.ofNullable(search).orElse(new Customer.Search());
        validVo.setDeleteFlag(0); // 只查未删除的数据

        // 时间范围校验（如果有）
        if (validVo.getCreateTime() != null && validVo.getUpdateTime() != null) {
            if (validVo.getCreateTime().isAfter(validVo.getUpdateTime())) {
                throw new BusinessException("创建开始时间不能晚于结束时间");
            }
        }
        return validVo;
    }

    /**
     * 下载文件（获取二进制数据）
     */
    public byte[] downloadFile(String id, boolean isImage) {
        Customer.Entity entity = customerMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("客户不存在");
        }
        return isImage ? entity.getImage() : entity.getAccessory();
    }

    /**
     * 获取文件元信息
     */
    public Customer.Entity getFileMetaInfo(String id, boolean isImage) {
        Customer.Entity entity = customerMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("客户不存在");
        }
        Customer.Entity meta = new Customer.Entity();
        if (isImage) {
            meta.setImageFileName(entity.getImageFileName());
            meta.setImageFileType(entity.getImageFileType());
        } else {
            meta.setAccessoryFileName(entity.getAccessoryFileName());
            meta.setAccessoryFileType(entity.getAccessoryFileType());
        }
        return meta;
    }
}