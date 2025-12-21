package scm.erp.freight.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.method.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.freight.domain.Freight;
import scm.erp.freight.mapper.FreightMapper;
import scm.erp.sale.order.domain.Order;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class FreightService {
    private static FreightMapper freightMapper;
    public  FreightService(FreightMapper freightMapper) {
        this.freightMapper = freightMapper;
    }
    public String insert(Freight.Vo vo){
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
        log.info("insert freight id:{}",id);
        int ret = freightMapper.insert(vo);
        log.info("insert freight ret:{}",ret);
        return vo.getId();
    }
    public Boolean update(Freight.Vo vo){
        log.info("update freight id:{}",vo.getId());
        int updateNum = freightMapper.update(vo);
        log.info("update freight num:{}",updateNum);
        return updateNum==1;
    }
    public Freight.Vo select(String id){
        Freight.Entity select = this.freightMapper.selectById(id);
        if (select == null){
            log.warn("不存在");
            return null;
        }
        return select.convert(Freight.Vo.class);
    }
    @Transactional(rollbackFor = Exception.class,propagation = Propagation.REQUIRED)
    public void delete(List<String> ids){
        if (CollectionUtils.isEmpty(ids)){
            log.warn("删除失败。id为空");
            throw new IllegalArgumentException("id不能为空");
        }
        int idList = this.freightMapper.deleteByIds(ids);
        if (idList > 0) {
            log.info("批量删除订单成功，删除数量：{}，删除的ID列表：{}", idList, ids);
        } else {
            log.warn("批量删除订单无数据变更：未找到对应ID的订单，传入的ID列表：{}", ids);
        }
    }
    public PageInfo<Freight.Entity> search (Pg<Freight.Entity,Freight.SearchVo>pg){
        if (pg == null){
            log.warn("分页查询：分页参数pg不能为空");
            throw new BusinessException("查询参数异常，请刷新重试");
        }
        Freight.SearchVo searchVo =getValidSearchVo(pg.getCondition());
        try {
            PageHelper.startPage(pg.getPageNum(), pg.getPageSize());
            return new PageInfo<>(freightMapper.searchByCondition(searchVo));
        }catch (BusinessException e){
            log.warn("查询业务异常：{}，查询条件={}", e.getMessage(), searchVo);
            throw e; // 抛出业务异常，由上层统一处理
        } catch (Exception e) {
            log.error("分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("订单查询失败，请联系管理员");
        }
    }
    private Freight.SearchVo getValidSearchVo(Freight.SearchVo searchVo) {
        Freight.SearchVo validVo = Optional.ofNullable(searchVo).orElse(new Freight.SearchVo());
        validVo.setDeleteFlag(0);

        // 校验时间范围
        if (validVo.getCreateTime() != null && validVo.getUpdateTime() != null) {
            if (validVo.getCreateTime().after(validVo.getUpdateTime())) {
                throw new BusinessException("开始时间不能晚于结束时间");
            }
        }

        return validVo;
    }
}
