package com.txdyx.common.annotation;

import com.txdyx.common.enums.OperType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解：标注在B端管理接口的写方法上，由切面异步落库
 *
 * @author Alu
 * @date 2026-12-02
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /**
     * 操作模块，如：角色管理
     */
    String module() default "";

    /**
     * 操作类型
     */
    OperType type() default OperType.OTHER;

    /**
     * 操作描述，如：新增角色
     */
    String desc() default "";
}
