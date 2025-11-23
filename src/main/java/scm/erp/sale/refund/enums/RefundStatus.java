package scm.erp.sale.refund.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import scm.erp.core.mybatis.type.EnumValue;

public enum RefundStatus {
    APPLY(0, "申请"),
    CHECK(1, "审核"),
    PASS(2, "通过"),
    SETTLE(3, "结算"),
    ;

    RefundStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonValue
    @EnumValue
    private final Integer value;
    private String name;

    public Integer getValue() {
        return value;
    }

    public String getName() {
        if (value==0){
            name="申请";
        }
        else if (value==1){
            name="审核";
        }
        else if(value==2) {
            name="通过";
        }
        else {
            name = "结算";
        }
        return name;
    }
}
