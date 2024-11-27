package lzpu.logistics.hq.domain;

import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import lzpu.logistics.common.annotation.Excel;
import lzpu.logistics.common.core.domain.BaseEntity;

/**
 * 用户单位关联对象 hq_user_unit
 *
 * @author lgt
 * @date 2024-11-19
 */
@Setter
@Getter
public class HqUserUnit extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * $column.columnComment
     */
    private Long id;

    /**
     * 用户id
     */
    @Excel(name = "用户id")
    private Long userId;

    /**
     * 单位id
     */
    @Excel(name = "单位id")
    private Long unitId;

    public HqUserUnit() {
    }

    public HqUserUnit(Long userId, Long unitId) {
        super();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("userId", getUserId())
                .append("unitId", getUnitId())
                .toString();
    }
}
