package lzpu.logistics.common.utils;

import com.github.pagehelper.PageHelper;
import lzpu.logistics.common.core.page.PageDomain;
import lzpu.logistics.common.core.page.TableSupport;
import lzpu.logistics.common.utils.sql.SqlUtil;

/**
 * 分页工具类
 *
 * @author lgt
 */
public class PageUtils extends PageHelper
{
    /**
     * 设置请求分页数据
     */
public static void startPage() {
    PageDomain pageDomain = TableSupport.buildPageRequest();
    Integer pageNum = pageDomain.getPageNum();
    Integer pageSize = pageDomain.getPageSize();
    String orderBy = SqlUtil.escapeOrderBySql(pageDomain.getOrderBy());
    Boolean reasonable = pageDomain.getReasonable();
    if (pageNum != null && pageNum == -1) {
        PageHelper.clearPage();
    } else {
        PageHelper.startPage(pageNum, pageSize, orderBy).setReasonable(reasonable);
    }
}


    /**
     * 清理分页的线程变量
     */
    public static void clearPage()
    {
        PageHelper.clearPage();
    }
}
