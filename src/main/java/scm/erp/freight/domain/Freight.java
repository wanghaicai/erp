package scm.erp.freight.domain;

import lombok.Data;
import scm.erp.core.domain.CommonFields;
import scm.erp.core.domain.IConvert;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class Freight {
    @Data
    public static class Entity extends CommonFields implements IConvert{
        private String id;
        private String freightName;
        private String freightCode;
        private String pcode;
        private String freightType;
        private BigDecimal taxRate;
        private String unit;
        private String site;
        private String remark;

    }
    @Data
    public static class Vo extends Entity{}
    @Data
    public static class SearchVo{
        private String id;
        private String freightName;
        private String freightType;
        private String site;
        private Integer deleteFlag;
        private Date createTime;  // 开始时间
        private Date updateTime;    // 结束时间

    }
    public static class BatchDeleteRequest {
        // 校验规则：ID列表不能为空，且每个ID必须大于0（根据实际业务调整）
        private List<String> ids;
        public List<String> getIds() {
            return ids;
        }
        public void setIds(List<String> ids) {
            this.ids = ids;
        }
    }
}
