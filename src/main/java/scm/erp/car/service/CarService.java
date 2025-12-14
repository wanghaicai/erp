package scm.erp.car.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory; // 修正：使用Slf4j的日志工厂
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import scm.erp.car.domain.Car;
import scm.erp.car.enums.CarCheckStatusEnum;
import scm.erp.car.enums.CarStatusEnum;
import scm.erp.car.mapper.CarMapper;
import scm.erp.core.domain.BusinessException;
import scm.erp.core.domain.Pg;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class CarService {
    // 实例变量，由Spring注入
    private final CarMapper carMapper;

    // 构造器注入
    public CarService(CarMapper carMapper) {
        this.carMapper = carMapper;
    }

    public List<Car.Entity> list(Car.SearchVo searchVo) {
        List<Car.Entity> entityList = this.carMapper.select(searchVo);
        log.info("查询数量:{}", entityList.size());
        return entityList;
    }

    public String insert(Car.Vo vo) {
        String id = UUID.randomUUID().toString().replace("-", "");
        vo.setId(id);
        log.info("准备新增数据...");
        int ret = this.carMapper.insert(vo);
        log.info("新增数据结果：{}", ret);
        return vo.getId();
    }

    public Boolean update(Car.Vo vo) {
        log.info("准备更新数据...");
        int updateNum = this.carMapper.update(vo);
        log.info("更新结果：{}", updateNum);
        if (updateNum == 0) {
            log.info("更新失败:{}",vo.getId());
            return false;
        }else if (vo.getCheckStatus() == 1) {
            log.info("已审核无法更新：{}",vo.getId());
            return  false;
        }
        return updateNum == 1;
    }

    public Car.Vo one(String id) {
        Car.Entity one = this.carMapper.selectById(id);
        if (one == null) {
            log.info("不存在这条数据！");
            return null;
        }
        return one.convert(Car.Vo.class);
    }

    public void batchRemove(List<String> ids) {
        int idList = this.carMapper.removeByIds(ids);
        if (idList > 0) {
            log.info("删除数据结果：{}", idList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteByIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            log.warn("批量删除数据失败：ID列表为空");
            throw new IllegalArgumentException("删除的数据ID列表不能为空");
        }
        int idList = this.carMapper.deleteByIds(ids);
        if (idList > 0) {
            log.info("批量删除数据成功，删除数量：{},删除的ID列表：{}", idList, ids);
        } else {
            log.warn("批量删除无数据变更：未找到对应ID的数据，传入的ID列表：{}", ids);
        }
    }

    public PageInfo<Car.Entity> search(Pg<Car.Entity, Car.SearchVo> pg) {
        if (pg == null) {
            log.warn("分页查询：分页参数pg不能为空");
            throw new BusinessException("查询参数异常，请刷新重试");
        }
        Car.SearchVo searchVo = getValidSearchVo(pg.getCondition());
        try {
            PageHelper.startPage(pg.getPageNum(), pg.getPageSize());
            return new PageInfo<>(carMapper.searchByCondition(searchVo));
        } catch (BusinessException e) {
            log.warn("查询业务异常：{}，查询条件={}", e.getMessage(), searchVo);
            throw e;
        } catch (Exception e) {
            log.error("分页查询系统异常：分页参数={}, 查询条件={}", pg, searchVo, e);
            throw new BusinessException("查询失败，请联系管理员");
        }
    }

    private Car.SearchVo getValidSearchVo(Car.SearchVo searchVo) {
        Car.SearchVo validVo = Optional.ofNullable(searchVo).orElse(new Car.SearchVo());
        validVo.setDeleteFlag(0);

        if (validVo.getCreateTime() != null && validVo.getUpdateTime() != null) {
            if (validVo.getCreateTime().isAfter(validVo.getUpdateTime())) {
                throw new BusinessException("开始时间不能晚于结束时间");
            }
        }
        return validVo;
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateStatus(List<String> ids, Integer statusCode) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("ID列表不能为空");
        }
        CarStatusEnum status = CarStatusEnum.getByCode(statusCode);
        log.info("批量修改车辆状态：{}，ID列表：{}", status.getDesc(), ids);
        return carMapper.updateStatus(ids, status);
    }

    @Transactional(rollbackFor = Exception.class)
    public int updateCheckStatus(List<String> ids, Integer checkStatusCode) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new BusinessException("ID列表不能为空");
        }
        CarCheckStatusEnum checkStatus = CarCheckStatusEnum.getByCode(checkStatusCode);
        log.info("批量修改车辆审核状态：{}，ID列表：{}", checkStatus.getDesc(), ids);
        return carMapper.updateCheckStatus(ids, checkStatus);
    }

    /**
     * EasyExcel读取监听器（内部类保持不变，但日志依赖修正）
     */
    public static class CarImportListener implements com.alibaba.excel.read.listener.ReadListener<Car.CarImportTemplate> {
        private final List<Car.Vo> carVoList;
        // 修正：使用Slf4j的Logger
        private static final Logger log = LoggerFactory.getLogger(CarImportListener.class);

        public CarImportListener(List<Car.Vo> carVoList) {
            this.carVoList = carVoList;
        }

        @Override
        public void invoke(Car.CarImportTemplate data, com.alibaba.excel.context.AnalysisContext context) {
            int rowNum = context.readRowHolder().getRowIndex() + 1;

            // 必填字段校验
            if (data.getCarNumber() == null || data.getCarNumber().trim().isEmpty()) {
                throw new BusinessException("第" + rowNum + "行：车牌号不能为空");
            }
            if (data.getDriverName() == null || data.getDriverName().trim().isEmpty()) {
                throw new BusinessException("第" + rowNum + "行：司机姓名不能为空");
            }
            if (data.getPhone() == null || data.getPhone().trim().isEmpty()) {
                throw new BusinessException("第" + rowNum + "行：联系电话不能为空");
            }
            if (data.getIdCard() == null || data.getIdCard().trim().isEmpty()) {
                throw new BusinessException("第" + rowNum + "行：身份证号不能为空");
            }

            // 手机号格式校验
            String phone = data.getPhone().trim();
            if (!phone.matches("^1[3-9]\\d{9}$")) {
                throw new BusinessException("第" + rowNum + "行：联系电话格式错误（请填写11位手机号）");
            }

            // 身份证号格式校验
            String idCard = data.getIdCard().trim();
            if (!idCard.matches("^[1-9]\\d{17}([0-9Xx])$")) {
                throw new BusinessException("第" + rowNum + "行：身份证号格式错误");
            }

            // 转换为Car.Vo
            Car.Vo vo = new Car.Vo();
            vo.setCarNumber(data.getCarNumber().trim());
            vo.setTrailerNumber(data.getTrailerNumber() != null ? data.getTrailerNumber().trim() : "");
            vo.setDriverName(data.getDriverName().trim());
            vo.setPhone(data.getPhone().trim());
            vo.setIdCard(data.getIdCard().trim());
            carVoList.add(vo);
        }

        @Override
        public void doAfterAllAnalysed(com.alibaba.excel.context.AnalysisContext context) {
            log.info("Excel数据解析完成，共解析有效数据{}条", carVoList.size());
        }

        @Override
        public void onException(Exception exception, com.alibaba.excel.context.AnalysisContext context) throws Exception {
            int rowNum = context.readRowHolder().getRowIndex() + 1;
            log.error("Excel数据解析异常（行号：{}）", rowNum, exception);

            String errorMsg = (exception instanceof BusinessException)
                    ? exception.getMessage()
                    : "第" + rowNum + "行数据解析失败：" + exception.getMessage();
            throw new BusinessException(errorMsg);
        }
    }
}