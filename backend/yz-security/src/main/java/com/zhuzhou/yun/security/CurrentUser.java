package com.zhuzhou.yun.security;

import com.zhuzhou.yun.common.BizException;
import com.zhuzhou.yun.common.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
    private CurrentUser() {}

    public static LoginUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser user)) {
            throw new BizException(ErrorCode.TOKEN_INVALID, "请先登录");
        }
        return user;
    }

    public static Long id() { return get().getUserId(); }

    public static Integer type() { return get().getUserType(); }

    /** 商户只能操作归属自己的景点；运营与超管不受限。 */
    public static void assertMerchant(Long ownerMerchantId) {
        LoginUser user = get();
        if (user.getUserType() == 2 && !user.getUserId().equals(ownerMerchantId)) {
            throw new BizException(ErrorCode.NO_PERMISSION);
        }
    }

    public static boolean isManager() {
        Integer t = type();
        return t != null && t >= 3;
    }
}
