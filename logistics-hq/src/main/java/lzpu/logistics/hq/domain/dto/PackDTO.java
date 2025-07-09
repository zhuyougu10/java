package lzpu.logistics.hq.domain.dto;

import java.util.List;

/**
 * 项目打包数据传输对象
 *
 * @author gpt
 */
public class PackDTO {

    /**
     * 打包后的项目名称
     */
    private String pjtName;

    /**
     * 要打包的子项目ID列表
     */
    private List<Long> pjtIds;

    /**
     * 父项目ID
     */
    private Long fatherPjtId;

    public String getPjtName() {
        return pjtName;
    }

    public void setPjtName(String pjtName) {
        this.pjtName = pjtName;
    }

    public List<Long> getPjtIds() {
        return pjtIds;
    }

    public void setPjtIds(List<Long> pjtIds) {
        this.pjtIds = pjtIds;
    }

    public Long getFatherPjtId() {
        return fatherPjtId;
    }

    public void setFatherPjtId(Long fatherPjtId) {
        this.fatherPjtId = fatherPjtId;
    }
}
