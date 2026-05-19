package com.fashion.common.datasource;

import java.lang.annotation.*;

/**
 * 数据源切换注解
 * 标注在方法上，用于指定该方法使用哪个数据源
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataSource {

    /**
     * 指定数据源类型
     *
     * @return 数据源类型
     */
    DataSourceType value() default DataSourceType.DEFAULT;

    /**
     * 是否自动恢复到默认数据源
     * 默认true，方法执行完毕后恢复到默认数据源
     *
     * @return 是否自动恢复
     */
    boolean autoRestore() default true;
}