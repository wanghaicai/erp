package scm.erp.dict.mapper;



import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import scm.erp.dict.domain.Dict;

import java.util.List;

@Mapper
public interface DictMapper {
    // 新增类型
    int insert(Dict.Entity entity);

    // 修改类型
    int update(Dict.Entity entity);

    // 按ID查询
    Dict.Entity selectById(String id);

    // 按模块编码+类型编码查询（唯一）
    Dict.Entity selectByModuleAndCode(@Param("moduleCode") String moduleCode, @Param("typeCode") String typeCode);

    // 按模块编码+类型名称查询（唯一）
    Dict.Entity selectByModuleAndName(@Param("moduleCode") String moduleCode, @Param("typeName") String typeName);

    // 按条件查询（模块+类型关键词）
    List<Dict.Entity> searchByCondition(@Param("searchVo") Dict.SearchVo searchVo);

    // 按模块编码查询所有有效类型（供前端下拉选择）
    List<Dict.Entity> selectValidByModule(@Param("moduleCode") String moduleCode);

    // 批量软删除
    int deleteByIds(List<String> ids);
}