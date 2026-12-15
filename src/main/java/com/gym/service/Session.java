package com.gym.service;

import com.gym.entity.Admin;
import com.gym.entity.Member;

/**
 * 保存当前登录用户，供各界面读取。
 */
public final class Session {

    private static Admin currentAdmin;
    private static Member currentMember;

    private Session() {
    }

    public static Admin getCurrentAdmin() {
        return currentAdmin;
    }

    public static void setCurrentAdmin(Admin admin) {
        currentAdmin = admin;
        currentMember = null;
    }

    public static Member getCurrentMember() {
        return currentMember;
    }

    public static void setCurrentMember(Member member) {
        currentMember = member;
        currentAdmin = null;
    }

    public static void clear() {
        currentAdmin = null;
        currentMember = null;
    }
}
