package lzpu.logistics.hq.domain.vo;

import lombok.Data;

@Data
public class ProjectUserVo {
    private Long userId;
    private String userName;
    private String nickName;
    private String email;
    private String phonenumber;
    private Integer sex;
    private String avatar;
    private Integer status;
}
