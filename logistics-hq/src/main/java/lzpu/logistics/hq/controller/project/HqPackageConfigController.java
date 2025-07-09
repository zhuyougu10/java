package lzpu.logistics.hq.controller.project;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lzpu.logistics.common.core.controller.BaseController;
import lzpu.logistics.common.core.domain.AjaxResult;
import lzpu.logistics.system.service.ISysConfigService;

/**
 * 打包项目配置
 *
 * @author gpt
 */
@RestController
@RequestMapping("/hq/package/config")
public class HqPackageConfigController extends BaseController {

  @Autowired
  private ISysConfigService configService;

  private static final String INDIVIDUAL_CAP_KEY = "hq.package.individual.cap";
  private static final String TOTAL_CAP_KEY = "hq.package.total.cap";

  /**
   * 获取打包项目配置
   */
  @GetMapping
  public AjaxResult getConfig() {
    Map<String, String> configMap = new HashMap<>();
    String individualCap = configService.selectConfigByKey(INDIVIDUAL_CAP_KEY);
    String totalCap = configService.selectConfigByKey(TOTAL_CAP_KEY);
    configMap.put("individualCap", individualCap);
    configMap.put("totalCap", totalCap);
    return AjaxResult.success(configMap);
  }

  /**
   * 修改打包项目配置
   */
  @PutMapping
  public AjaxResult updateConfig(@RequestBody Map<String, String> configMap) {
    String individualCap = configMap.get("individualCap");
    String totalCap = configMap.get("totalCap");

    //  此处可以添加对数值的校验

    configService.updateConfigByKey(INDIVIDUAL_CAP_KEY, individualCap);
    configService.updateConfigByKey(TOTAL_CAP_KEY, totalCap);

    return AjaxResult.success();
  }
}
