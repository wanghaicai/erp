package scm.erp.core.domain;


import com.fasterxml.jackson.annotation.JsonIgnore;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.Data;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


@Data
public class Pg<T, S> {
    private static final Logger log = LoggerFactory.getLogger(Pg.class); // 常量日志，避免重复创建

    @NotNull(message = "pageSize不能为空")
    private Integer pageSize = 30;
    @NotNull(message = "pageNum不能为空")
    private Integer pageNum = 1;
    private Map<String, String> pageOrder;
    private S pageData;
    private int total;
    @JsonIgnore
    private com.github.pagehelper.Page<T> page; // 明确泛型类型，避免歧义
    private PageInfo<T> pageInfo;

    /**
     * 设置分页对象
     */
    public Pg<T, S> page(com.github.pagehelper.Page<T> page) {
        this.page = page;
        return this;
    }

    /**
     * 开启分页，默认校验页码和页大小合法性
     */
    public Pg<T, S> startPage() {
        // 校验页码和页大小，避免非法值（如负数、0）
        int validPageNum = Math.max(1, this.pageNum);
        int validPageSize = Math.max(1, Math.min(1000, this.pageSize)); // 限制最大页大小，防止内存溢出
        com.github.pagehelper.Page<T> page = PageHelper.startPage(validPageNum, validPageSize);
        log.info("分页参数设置完毕: pageNum={}, pageSize={}", validPageNum, validPageSize);
        return this.page(page);
    }

    /**
     * 执行查询并封装分页信息
     */
    public Pg<T, S> selectPage(Supplier<List<T>> query) {
        try {
            List<T> list = query.get();
            this.pageInfo = new PageInfo<>(list);
        } finally {
            closePage(); // 自动清理分页上下文，避免内存泄漏
        }
        return this;
    }

    /**
     * 关闭分页：强制清理ThreadLocal，放在finally中更安全
     */
    public void closePage() {
        PageHelper.clearPage();
    }

    // setTotal() 方法：设置总记录数（或总页数）
    public void setTotal(Integer total) {
        this.total = total;
    }

    // 移除未使用的ISelect接口，减少冗余代码
    public S getCondition() {
        return this.pageData;
    }
}