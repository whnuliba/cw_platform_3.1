package com.chr.external.common;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * CookieUtils
 * 2023/3/16 16:07
 *
 * @author wanghao
 * @vrsion 1.0
 * IntelliJ IDEA
 * intell-plant
 */
public class CookieUtils {
    public static void addCookie(String key, String value, HttpServletResponse response) {
        Cookie cookie = new Cookie(key, value);
        /*cookie.setMaxAge(1000);*/
        cookie.setHttpOnly(true);
        response.addCookie(cookie);
    }

    public static String getCookie(String key, HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (key.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }



    public static void removeCookie(String key, HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        for (Cookie cookie : cookies) {
            if (key.equals(cookie.getName())) {
                cookie.setMaxAge(0);
                //路径一定要写上，不然销毁不了
                //cookie.setPath("/");
                response.addCookie(cookie);
            }
        }
    }

    public static void removeCookieAll(HttpServletRequest request, HttpServletResponse response) {
        Cookie[] cookies = request.getCookies();
        for (Cookie cookie : cookies) {
            cookie.setMaxAge(0);
            //路径一定要写上，不然销毁不了
            cookie.setPath("/wms");
            response.addCookie(cookie);
        }
    }
}
