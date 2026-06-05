package com.smartmember.common.security.interceptor;

import com.smartmember.common.core.constant.Constants;
import com.smartmember.common.core.exception.BusinessException;
import com.smartmember.common.core.result.ResultCode;
import com.smartmember.common.redis.utils.RedisUtils;
import com.smartmember.common.security.annotation.RequireAdmin;
import com.smartmember.common.security.annotation.RequireLogin;
import com.smartmember.common.security.annotation.RequireMember;
import com.smartmember.common.security.utils.JwtUtils;
import com.smartmember.common.security.utils.LoginUser;
import com.smartmember.common.security.utils.SecurityUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证拦截器
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtils jwtUtils;

    @Resource
    private RedisUtils redisUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;

        // 检查注解
        RequireLogin requireLogin = handlerMethod.getMethodAnnotation(RequireLogin.class);
        RequireMember requireMember = handlerMethod.getMethodAnnotation(RequireMember.class);
        RequireAdmin requireAdmin = handlerMethod.getMethodAnnotation(RequireAdmin.class);

        // 如果类上也有注解
        if (requireMember == null) {
            requireMember = handlerMethod.getBeanType().getAnnotation(RequireMember.class);
        }
        if (requireAdmin == null) {
            requireAdmin = handlerMethod.getBeanType().getAnnotation(RequireAdmin.class);
        }

        // 不需要登录
        if (requireLogin == null && requireMember == null && requireAdmin == null) {
            return true;
        }

        // 解析Token
        String token = extractToken(request);
        if (token == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 验证Token
        Claims claims;
        try {
            claims = jwtUtils.parseToken(token);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        } catch (JwtException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        String tokenType = claims.get("tokenType", String.class);
        if (!"access".equals(tokenType)) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        Long userId = claims.get("userId", Long.class);
        String username = claims.get("username", String.class);
        String userType = claims.get("userType", String.class);

        // 检查Token是否在Redis中(支持踢下线)
        String redisKey;
        if ("member".equals(userType)) {
            redisKey = Constants.MEMBER_TOKEN_PREFIX + userId;
        } else {
            redisKey = Constants.ADMIN_TOKEN_PREFIX + userId;
        }
        Object cachedToken = redisUtils.get(redisKey);
        if (cachedToken == null || !token.equals(cachedToken.toString())) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 权限校验
        if (requireMember != null && !"member".equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (requireAdmin != null && !"admin".equals(userType)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }

        // 设置当前用户到ThreadLocal
        SecurityUtils.setLoginUser(new LoginUser(userId, username, userType));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityUtils.clear();
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(Constants.HEADER_TOKEN);
        if (header != null && header.startsWith(Constants.TOKEN_PREFIX)) {
            return header.substring(Constants.TOKEN_PREFIX.length());
        }
        return null;
    }
}
