package scm.erp.sale.plan.service;

import com.github.pagehelper.PageInfo;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;
import scm.erp.sale.plan.domain.Plan;
import scm.erp.sale.plan.enums.PlanStatus;
import scm.erp.sale.plan.mapper.PlanMapper;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
@Slf4j
@Service
public class PlanService {
    private final PlanMapper planmapper;
    public PlanService(PlanMapper mapper) {this.planmapper = mapper;}

    /**
     * 全部查询
     * @param searchVo
     * @return
     */
    public List<Plan.Entity> list(Plan.SearchVo searchVo) {
        List<Plan.Entity> entityList = this.planmapper.select(searchVo);
        log.info("查询数量:{}", entityList.size());
        return entityList;
    }
    /**
     * 新增
     * @param vo
     * @return
     */
    public String insert(Plan.Vo vo) {
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
        log.info("准备新增计划...");
        int ret = planmapper.insert(vo);
        log.info("新增计划结果:{}", ret);
        return vo.getId();
    }
    /**
     * 更新
     * @param vo
     * @return
     */
    public Boolean update(Plan.Vo vo) {
        log.info("准备更新计划...");
        int updateNum = planmapper.update(vo);
        log.info("更新计划结果:{}", updateNum);
        return updateNum == 1;
    }

    public Plan.Vo one(String id) {
        Plan.Entity one = this.planmapper.selectById(id);
        if (one == null) {
            log.warn("计划不存在!");
            return null;
        }
        return one.convert(Plan.Vo.class);
    }

    /**
     * 批量删除
     * @param ids
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void batchRemove(List<String> ids) {
        int idList = this.planmapper
                .removeByIds(ids);
        if (idList  > 0) {
            log.info("删除计划结果:{}", idList);
            }
        }

    /**
     * remove
     * @param id
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void remove(String id) {
        int deleteNum = this.planmapper.remove(id);
        log.info("删除计划结果:{}", deleteNum);
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void delete(String id) {
        int deleteNum = this.planmapper.delete(id);
        deleteNum = this.planmapper.delete(id);
        log.info("逻辑删除品类结果:{}", deleteNum);
        }
    /**
     * 物理批量删除
     *
     * @param ids 品系ID
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void deleteByIds(List<String> ids) {
        int idList = this.planmapper
                .deleteByIds(ids);
        if (idList  > 0) {
            log.info("删除计划结果:{}", idList);
        }
    }

    /**
     * 导出
     * @param vo
     * @param response
     */
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRED)
    public void export(Plan.SearchVo vo, HttpServletResponse response) {
        List<Plan.Entity> seriesList = this.planmapper.select(vo);
    }

    /**
     * 批量新增
     * @param insertVoList
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public List<String> insertBatch(List<Plan.Vo> insertVoList) {
        return insertVoList
                .stream()
                .map(this::insert)
                .collect(Collectors.toList());
    }

    @Transactional(rollbackFor = Exception.class) // 统一添加事务，确保更新原子性
    public int updatePlanStatus(Plan.PlanStatusUpdateRequest request) {
        // 1. 参数校验
        List<String> ids = request.getIds();
        PlanStatus status = request.getPalnStatus();

        if (CollectionUtils.isEmpty(ids)) {
            log.error("更新订单状态失败：ID列表为空");
            throw new IllegalArgumentException("订单ID列表不能为空");
        }
        if (status == null) {
            log.error("更新订单状态失败：状态为null");
            throw new IllegalArgumentException("订单状态不能为空");
        }
        // 2. 调用Mapper层统一的状态更新方法（传入ID列表和状态枚举）
        int updateCount = planmapper.updatePlanStatus(ids, status);

        // 3. 日志记录
        log.info("更新订单状态成功，状态类型：{}，更新数量：{}，涉及ID列表：{}",
                status, updateCount, ids);

        return updateCount;
    }

    public PageInfo<Plan.Entity> search(Pg<Plan.Entity, Plan.SearchVo> pg) {
        Plan.SearchVo searchVo = getSearchVo(pg);
        try {
            pg.startPage()  // PageHelper自动开启分页
                    // 直接调用Mapper获取List，PageHelper会自动分页
                    .selectPage(() -> planmapper.searchByCondition(searchVo))
                    .closePage();
            return pg.getPageInfo();
        } catch (BusinessException e) {
            log.warn("订单查询业务异常：{}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("订单分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("订单查询失败，请联系管理员");
        }
    }

    private Plan.SearchVo getSearchVo(Pg<Plan.Entity, Plan.SearchVo> pg) {
        Plan.SearchVo searchVo = pg.getPageData();

        // 1. 若查询条件为 null，返回空对象（避免 XML 解析空指针）
        if (searchVo == null) {
            return new Plan.SearchVo();
        }
        // 订单状态合法性校验（注意：枚举类型需校验枚举实例，而非直接对比数字）
        if (searchVo.getStatus() != null) {
            List<PlanStatus> validStatusList = List.of(
                    PlanStatus.DEFAULT,
                    PlanStatus.APPLY,
                    PlanStatus.REVIEW,
                    PlanStatus.AGREE,
                    PlanStatus.REFUSE

            );
            if (!validStatusList.contains(searchVo.getStatus())) {
                throw new BusinessException("订单状态无效（仅支持：0-默认、1-签到、2-入场、3-称皮、4-装货、5-称毛、6-出厂、7-完成、8-申请）");
            }
        }

        // 3. 校验通过，返回原始查询条件（非 null）
        return searchVo;
    }
}

