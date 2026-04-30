package com.llxx.framework.auth.interceptor;

import cn.hutool.core.util.StrUtil;
import com.llxx.framework.auth.constant.AuthHeaderConstants;
import com.llxx.framework.auth.context.UserContext;
import com.llxx.framework.auth.context.UserContextHolder;
import io.micrometer.common.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * 用户上下文拦截器
 * 功能：从网关传递的请求头中提取用户信息，并存储到ThreadLocal中
 * 在请求结束后清除ThreadLocal，防止内存泄漏
 * 
 */
@Slf4j
public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        String userIdStr = request.getHeader(AuthHeaderConstants.HEADER_USER_ID);
        String username = request.getHeader(AuthHeaderConstants.HEADER_USERNAME);

        if(StringUtils.isBlank(userIdStr) && StringUtils.isBlank(username)){
            return true;
        }

        try {
            Long userId = Long.parseLong(userIdStr);
            UserContext userContext = UserContext.builder()
                    .userId(userId)
                    .username(username)
                    .build();

            UserContextHolder.setContext(userContext);
            log.debug("用户上下文已设置：userId={}, username={}", userId, username);
            return true;
        } catch (Exception e) {
            log.error("用户ID格式错误：{}", userIdStr, e);
            throw new RuntimeException("系统错误，请联系管理员！");
        }
    }

    @Override
    public void postHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable ModelAndView modelAndView) {
        // 请求处理完成后，可以在这里做一些后置处理
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) {
        // 请求完全结束后，清除ThreadLocal，防止内存泄漏
        UserContextHolder.clear();
        log.debug("用户上下文已清除");
    }
}

