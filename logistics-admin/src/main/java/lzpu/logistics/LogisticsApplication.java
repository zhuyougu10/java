package lzpu.logistics;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 *
 * @author lgt
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
public class LogisticsApplication
{
    public static void main(String[] args)
    {
        // System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(LogisticsApplication.class, args);
        System.out.println("(♥◠‿◠)ﾉﾞ  我是奶龙   ლ(´ڡ`ლ)ﾞ  \n" );
    }
}
