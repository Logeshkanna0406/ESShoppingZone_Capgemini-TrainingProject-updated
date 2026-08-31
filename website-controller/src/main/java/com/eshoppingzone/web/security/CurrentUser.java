package com.eshoppingzone.web.security;

import com.eshoppingzone.web.dto.WebDtos.AuthResponseDto;
import jakarta.servlet.http.HttpSession;
import lombok.Data;

@Data
public class CurrentUser {

    public static final String SESSION_USER_KEY = "LOGGED_IN_USER";

    public static AuthResponseDto get(HttpSession session) {
        if (session == null) return null;
        return (AuthResponseDto) session.getAttribute(SESSION_USER_KEY);
    }

    public static void set(HttpSession session, AuthResponseDto user) {
        if (session != null) {
            session.setAttribute(SESSION_USER_KEY, user);
            session.setAttribute("user", UserSession.from(user));
        }
    }

    public static void clear(HttpSession session) {
        if (session != null) {
            session.removeAttribute(SESSION_USER_KEY);
            session.removeAttribute("user");
            session.invalidate();
        }
    }

    public static boolean isAuthenticated(HttpSession session) {
        return get(session) != null;
    }

    public static Long getUserId(HttpSession session) {
        AuthResponseDto user = get(session);
        return user != null ? user.getUserId() : null;
    }

    public static String getRole(HttpSession session) {
        AuthResponseDto user = get(session);
        return user != null ? user.getRole() : null;
    }
}
