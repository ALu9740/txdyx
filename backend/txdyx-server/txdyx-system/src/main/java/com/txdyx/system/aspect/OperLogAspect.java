package com.txdyx.system.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.txdyx.common.annotation.OperLog;
import com.txdyx.system.entity.SysOperLog;
import com.txdyx.system.service.SysOperLogService;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 操作日志切面：拦截 @OperLog 注解方法，异步落库
 *
 * @author Alu
 * @date 2026-12-02
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect implements DisposableBean {

    /**
     * password 类字段值脱敏：匹配 "xxxPassword":"yyy" 形式（不区分大小写）
     */
    private static final Pattern SENSITIVE_PATTERN = Pattern.compile("(\"[^\"]*password[^\"]*\"\\s*:\\s*)\"[^\"]*\"", Pattern.CASE_INSENSITIVE);

    /**
     * 请求参数入库截断长度
     */
    private static final int PARAMS_MAX_LENGTH = 2000;

    /**
     * 异常信息入库截断长度
     */
    private static final int ERROR_MAX_LENGTH = 1000;

    private final SysOperLogService sysOperLogService;

    /**
     * 日志落库线程池：小容量 + CallerRuns，极端情况下退化为同步写，不丢审计记录
     */
    private final ThreadPoolExecutor executor = new ThreadPoolExecutor(
            1, 2, 60, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(2000),
            r -> {
                Thread thread = new Thread(r, "oper-log-writer");
                thread.setDaemon(true);
                return thread;
            },
            new ThreadPoolExecutor.CallerRunsPolicy());

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint pjp, OperLog operLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        Throwable error = null;
        try {
            return pjp.proceed();
        } catch (Throwable throwable) {
            error = throwable;
            // 异常照常上抛，由全局异常处理器统一返回，切面只负责留痕不吞异常
            throw throwable;
        } finally {
            try {
                record(pjp, operLog, System.currentTimeMillis() - startTime, error);
            } catch (Exception recordException) {
                // 记录日志失败绝不影响业务
                log.warn("操作日志落库失败: {}", recordException.getMessage());
            }
        }
    }

    /**
     * 收集上下文并异步落库（request 信息必须在请求线程内取）
     */
    private void record(ProceedingJoinPoint pjp, OperLog operLog, long costTime, Throwable error) {
        Long operUserId = Convert.toLong(StpUtil.getLoginIdDefaultNull());
        HttpServletRequest request = currentRequest();

        SysOperLog logEntity = new SysOperLog();
        logEntity.setOperUserId(operUserId == null ? 0L : operUserId);
        logEntity.setModule(operLog.module());
        logEntity.setType(operLog.type().getCode());
        logEntity.setDescription(StrUtil.blankToDefault(operLog.desc(), null));
        logEntity.setRequestMethod(request == null ? "UNKNOWN" : request.getMethod());
        logEntity.setRequestUrl(request == null ? "UNKNOWN" : request.getRequestURI());
        logEntity.setRequestParams(buildParams(pjp.getArgs()));
        logEntity.setStatus(error == null ? 1 : 0);
        logEntity.setErrorMsg(error == null ? null : truncate(error.toString(), ERROR_MAX_LENGTH));
        logEntity.setCostTime((int) costTime);
        logEntity.setIp(request == null ? null : JakartaServletUtil.getClientIP(request));

        executor.execute(() -> {
            try {
                // 冗余存账号快照，避免后续用户改学号导致留底失真
                logEntity.setOperUsername(sysOperLogService.getUsernameSnapshot(logEntity.getOperUserId()));
                sysOperLogService.save(logEntity);
            } catch (Exception saveException) {
                log.warn("操作日志落库失败: {}", saveException.getMessage());
            }
        });
    }

    /**
     * 参数序列化为 JSON 并脱敏，过滤 servlet/上传/校验类不可序列化参数
     */
    private String buildParams(Object[] args) {
        if (args == null || args.length == 0) {
            return null;
        }
        List<Object> candidates = new ArrayList<>(args.length);
        for (Object arg : args) {
            if (arg == null
                    || arg instanceof ServletRequest
                    || arg instanceof ServletResponse
                    || arg instanceof MultipartFile
                    || arg instanceof BindingResult) {
                continue;
            }
            candidates.add(arg);
        }
        if (candidates.isEmpty()) {
            return null;
        }
        try {
            // 单参数直接对象，多参数存数组
            Object target = candidates.size() == 1 ? candidates.get(0) : candidates;
            String json = JSONUtil.toJsonStr(target);
            json = SENSITIVE_PATTERN.matcher(json).replaceAll("$1\"***\"");
            return truncate(json, PARAMS_MAX_LENGTH);
        } catch (Exception serializeException) {
            return truncate("[参数序列化失败: " + serializeException.getMessage() + "]", PARAMS_MAX_LENGTH);
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    /**
     * 截断字符串并标记
     */
    private String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    @Override
    public void destroy() {
        executor.shutdown();
    }
}
