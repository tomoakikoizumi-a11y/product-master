package com.portfolio.master.controller;

import com.portfolio.master.domain.Category;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** すべての画面で共通に使う値をModelへ設定する。 */
@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();
    }

    @ModelAttribute("loginUser")
    public String loginUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return isLoggedIn(auth) ? auth.getName() : null;
    }

    /** 登録・編集・削除ボタンの表示制御に使う。 */
    @ModelAttribute("isAdmin")
    public boolean isAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return isLoggedIn(auth) && auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);
    }

    private boolean isLoggedIn(Authentication auth) {
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());
    }
}
