package scm.erp.dict.service;



import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import scm.erp.core.domain.BusinessException;
import scm.erp.dict.domain.Dict;
import scm.erp.dict.mapper.DictMapper;


import java.util.Date;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class DictService {
    private final DictMapper dictMapper;

    public DictService(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    // 新增模块类型
    public String insert(Dict.Vo vo) {
        // 1. 校验唯一性：同一模块下编码/名称不能重复
        if (dictMapper.selectByModuleAndCode(vo.getModuleCode(), vo.getTypeCode()) != null) {
            throw new BusinessException("模块[" + vo.getModuleName() + "]下类型编码[" + vo.getTypeCode() + "]已存在");
        }
        if (dictMapper.selectByModuleAndName(vo.getModuleCode(), vo.getTypeName()) != null) {
            throw new BusinessException("模块[" + vo.getModuleName() + "]下类型名称[" + vo.getTypeName() + "]已存在");
        }

        // 2. 填充基础字段
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
        vo.setCreateTime(new Date());
        vo.setCreateUser("system"); // 实际从登录上下文获取
        vo.setUpdateTime(new Date());
        vo.setUpdateUser("system");
        vo.setDeleteFlag(0);

        // 3. 插入数据库
        int ret = dictMapper.insert(vo);
        if (ret != 1) {
            throw new BusinessException("新增模块类型失败");
        }
        log.info("新增模块类型：模块={}，类型编码={}，类型名称={}，ID={}",
                vo.getModuleCode(), vo.getTypeCode(), vo.getTypeName(), id);
        return id;
    }

    // 修改模块类型
    public Boolean update(Dict.Vo vo) {
        if (!StringUtils.hasText(vo.getId())) {
            throw new BusinessException("类型ID不能为空");
        }

        // 校验唯一性（排除自身）
        Dict.Entity existByCode = dictMapper.selectByModuleAndCode(vo.getModuleCode(), vo.getTypeCode());
        if (existByCode != null && !existByCode.getId().equals(vo.getId())) {
            throw new BusinessException("模块[" + vo.getModuleName() + "]下类型编码[" + vo.getTypeCode() + "]已存在");
        }
        Dict.Entity existByName = dictMapper.selectByModuleAndName(vo.getModuleCode(), vo.getTypeName());
        if (existByName != null && !existByName.getId().equals(vo.getId())) {
            throw new BusinessException("模块[" + vo.getModuleName() + "]下类型名称[" + vo.getTypeName() + "]已存在");
        }

        // 填充更新字段
        vo.setUpdateTime(new Date());
        vo.setUpdateUser("system");

        int ret = dictMapper.update(vo);
        log.info("修改模块类型：ID={}，结果={}", vo.getId(), ret > 0);
        return ret > 0;
    }

    // 按ID查询
    public Dict.Vo selectById(String id) {
        if (!StringUtils.hasText(id)) {
            throw new BusinessException("类型ID不能为空");
        }
        Dict.Entity entity = dictMapper.selectById(id);
        return entity == null ? null : entity.convert(Dict.Vo.class);
    }

    // 按模块编码查询所有有效类型（供前端下拉选择）
    public List<Dict.Entity> selectValidByModule(String moduleCode) {
        if (!StringUtils.hasText(moduleCode)) {
            throw new BusinessException("模块编码不能为空");
        }
        return dictMapper.selectValidByModule(moduleCode);
    }

    // 批量删除（软删除）
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("删除ID列表不能为空");
        }
        int ret = dictMapper.deleteByIds(ids);
        log.info("删除模块类型数量：{}，ID列表：{}", ret, ids);
    }

    // 校验模块类型是否存在（供其他模块调用）
    public boolean checkTypeExist(String moduleCode, String typeCode) {
        if (!StringUtils.hasText(moduleCode) || !StringUtils.hasText(typeCode)) {
            return false;
        }
        return dictMapper.selectByModuleAndCode(moduleCode, typeCode) != null;
    }

    // 按模块+类型编码查询详情（供其他模块使用）
    public Dict.Entity getTypeByModuleAndCode(String moduleCode, String typeCode) {
        if (!StringUtils.hasText(moduleCode) || !StringUtils.hasText(typeCode)) {
            throw new BusinessException("模块编码和类型编码不能为空");
        }
        Dict.Entity entity = dictMapper.selectByModuleAndCode(moduleCode, typeCode);
        if (entity == null) {
            throw new BusinessException("模块[" + moduleCode + "]下不存在类型编码[" + typeCode + "]的配置");
        }
        return entity;
    }
}