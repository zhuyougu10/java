package lzpu.logistics.hq.domain.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class HqProjectChangeDto {
    private Long projectId;
    private String reason;
    private String quantity;
    private BigDecimal amount;
} 