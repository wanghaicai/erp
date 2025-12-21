package scm.erp.freight.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import scm.erp.freight.domain.Freight;

import java.util.List;

@Mapper
public interface FreightMapper {
    int insert(Freight.Entity entity);

    int update(Freight.Entity entity);

    Freight.Entity selectById(String id);

    int deleteById(String id);

    int deleteByIds(List<String> ids);

    List<Freight.Entity> searchByCondition(@Param("SearchVo") Freight.SearchVo searchVo);
}
