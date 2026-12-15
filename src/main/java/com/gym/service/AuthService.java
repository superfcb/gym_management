package com.gym.service;

import com.gym.dao.AdminDao;
import com.gym.dao.MemberDao;
import com.gym.entity.Admin;
import com.gym.entity.Member;
import com.gym.util.TextUtil;

import java.sql.SQLException;

/**
 * 登录、注册相关业务。
 */
public class AuthService {

    private final AdminDao adminDao = new AdminDao();
    private final MemberDao memberDao = new MemberDao();

    public Admin loginAdmin(String username, String password) throws ServiceException {
        if (TextUtil.isBlank(username) || TextUtil.isBlank(password)) {
            throw new ServiceException("请输入用户名和密码");
        }
        try {
            Admin admin = adminDao.findByUsername(username.trim());
            if (admin == null || !admin.getPassword().equals(password)) {
                throw new ServiceException("管理员账号或密码错误");
            }
            return admin;
        } catch (SQLException e) {
            throw new ServiceException("数据库访问失败：" + e.getMessage(), e);
        }
    }

    public Member loginMember(String username, String password) throws ServiceException {
        if (TextUtil.isBlank(username) || TextUtil.isBlank(password)) {
            throw new ServiceException("请输入用户名和密码");
        }
        try {
            Member member = memberDao.findByUsername(username.trim());
            if (member == null || !member.getPassword().equals(password)) {
                throw new ServiceException("会员账号或密码错误");
            }
            return member;
        } catch (SQLException e) {
            throw new ServiceException("数据库访问失败：" + e.getMessage(), e);
        }
    }

    /**
     * 会员自助注册。
     */
    public Member register(String username, String password, String name,
                           String phone, String email) throws ServiceException {
        if (TextUtil.isBlank(username)) {
            throw new ServiceException("用户名不能为空");
        }
        String user = username.trim();
        if (user.length() < 3 || user.length() > 20) {
            throw new ServiceException("用户名长度应为 3~20 个字符");
        }
        if (TextUtil.isBlank(password) || password.length() < 6) {
            throw new ServiceException("密码不能少于 6 位");
        }
        try {
            if (memberDao.existsUsername(user, -1L)) {
                throw new ServiceException("用户名已存在，请更换一个");
            }
            if (!TextUtil.isValidPhone(phone)) {
                throw new ServiceException("手机号格式不正确");
            }
            if (!TextUtil.isValidEmail(email)) {
                throw new ServiceException("邮箱格式不正确");
            }
            Member member = new Member();
            member.setUsername(user);
            member.setPassword(password);
            member.setName(TextUtil.trimToNull(name));
            member.setPhone(TextUtil.trimToNull(phone));
            member.setEmail(TextUtil.trimToNull(email));
            long id = memberDao.insert(member);
            member.setId(id);
            return member;
        } catch (SQLException e) {
            throw new ServiceException("注册失败：" + e.getMessage(), e);
        }
    }
}
