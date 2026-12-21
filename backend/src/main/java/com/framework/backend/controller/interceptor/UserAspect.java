package com.framework.backend.controller.interceptor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.framework.backend.model.dto.BaseQuery;
import com.framework.backend.model.entity.User;
import com.framework.backend.util.BlogConstant;
import com.framework.backend.utils.SecurityUtils;
import java.util.List;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 非管理员查询时自动按当前登录用户过滤数据（create_user = 当前用户 id）。
 *
 * <p>覆盖两类查询：
 *
 * <ul>
 *   <li>自定义 Mapper 中参数为 {@link BaseQuery}（及其子类）的 select*
 *   <li>MyBatis-Plus {@code BaseMapper.select*} 中携带 {@link QueryWrapper} 的查询
 * </ul>
 *
 * @author fuCong
 */
@Component
@Aspect
@Order(1)
public class UserAspect {

  /** 业务自定义 Mapper（包路径 com.framework.backend.mapper） */
  @Pointcut("execution(public * com.framework.backend.mapper.*.select*(..))")
  public void customMapperAspect() {}

  /** MyBatis-Plus BaseMapper 提供的 select* */
  @Pointcut("execution(public * com.baomidou.mybatisplus.core.mapper.BaseMapper.select*(..))")
  public void baseMapperAspect() {}

  @Before("customMapperAspect()")
  public void beforeCustomMapper(JoinPoint joinPoint) {
    User user = currentNonAdminUser();
    if (user == null) {
      return;
    }
    Object[] args = joinPoint.getArgs();
    if (args.length > 0 && args[0] instanceof BaseQuery baseQuery) {
      baseQuery.setCreateUser(user.getId());
    }
  }

  @Before("baseMapperAspect()")
  public void beforeBaseMapper(JoinPoint joinPoint) {
    User user = currentNonAdminUser();
    if (user == null) {
      return;
    }
    Object[] args = joinPoint.getArgs();
    if (args.length == 0) {
      return;
    }
    String methodName = joinPoint.getSignature().getName();
    // selectPage / selectMapsPage 等：第二个参数才是 Wrapper
    Object wrapperArg =
        methodName.endsWith("Page") && args.length > 1 ? args[1] : args[0];
    applyCreateUserFilter(wrapperArg, user.getId());
  }

  /**
   * 返回需要做数据过滤的当前用户；管理员、未登录、非 User 主体时返回 null（不做过滤）。
   */
  private User currentNonAdminUser() {
    User user = SecurityUtils.getCurrentUser();
    if (user == null) {
      return null;
    }
    List<String> roleCodes = user.getRoleCodes();
    if (roleCodes != null && roleCodes.contains(BlogConstant.ROLE_ADMIN)) {
      return null;
    }
    return user;
  }

  private void applyCreateUserFilter(Object wrapperArg, String userId) {
    // QueryWrapper 的列类型是 String；不要用 AbstractWrapper<?,?,?>，否则 eq 的列参数会落入通配符捕获导致编译失败
    if (wrapperArg instanceof QueryWrapper<?> queryWrapper) {
      queryWrapper.eq("create_user", userId);
    }
  }
}
