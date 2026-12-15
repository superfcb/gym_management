package com.gym.service;

import com.gym.dao.EnrollmentDao;
import com.gym.dao.MemberDao;
import com.gym.entity.Member;
import com.gym.util.TextUtil;

import java.sql.SQLException;
import java.util.List;

/**
 * 会员管理业务。
 */
public class MemberService {

    private final MemberDao memberDao = new MemberDao();
    private final EnrollmentDao enrollmentDao = new EnrollmentDao();

    public List<Member> list(String keyword) throws ServiceException {
        try {
            return memberDao.findAll(keyword);
        } catch (SQLException e) {
            throw new ServiceException("查询会员失败：" + e.getMessage(), e);
        }
    }

    public Member findById(long id) throws ServiceException {
        try {
            return memberDao.findById(id);
        } catch (SQLException e) {
            throw new ServiceException("查询会员失败：" + e.getMessage(), e);
        }
    }

    public void create(Member member) throws ServiceException {
        validate(member);
        try {
            if (memberDao.existsUsername(member.getUsername(), -1L)) {
                throw new ServiceException("用户名已存在，请更换一个");
            }
            member.setId(memberDao.insert(member));
        } catch (SQLException e) {
            throw new ServiceException("新增会员失败：" + e.getMessage(), e);
        }
    }

    public void update(Member member) throws ServiceException {
        validate(member);
        try {
            if (memberDao.existsUsername(member.getUsername(), member.getId())) {
                throw new ServiceException("用户名已被其他会员使用");
            }
            if (memberDao.update(member) == 0) {
                throw new ServiceException("会员不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("修改会员失败：" + e.getMessage(), e);
        }
    }

    /**
     * 删除会员前检查是否存在报名记录，避免破坏外键约束。
     */
    public void delete(long id) throws ServiceException {
        try {
            if (enrollmentDao.countActiveByMember(id) > 0) {
                throw new ServiceException("该会员仍有生效中的报名，请先在“预约管理”中删除相关预约，或让会员先退选");
            }
            // 只剩“已取消”的历史记录时，先清理，避免外键 RESTRICT 阻止删除
            if (enrollmentDao.countByMember(id) > 0) {
                enrollmentDao.deleteCancelledByMember(id);
            }
            if (memberDao.delete(id) == 0) {
                throw new ServiceException("会员不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("删除会员失败：" + e.getMessage(), e);
        }
    }

    /**
     * 会员修改本人资料；newPassword 为空表示不修改密码。
     */
    public Member updateProfile(long id, String name, String phone, String email,
                                String newPassword) throws ServiceException {
        try {
            Member member = memberDao.findById(id);
            if (member == null) {
                throw new ServiceException("会员不存在或已被删除");
            }
            member.setName(TextUtil.trimToNull(name));
            member.setPhone(TextUtil.trimToNull(phone));
            member.setEmail(TextUtil.trimToNull(email));
            if (!TextUtil.isValidPhone(member.getPhone())) {
                throw new ServiceException("手机号格式不正确");
            }
            if (!TextUtil.isValidEmail(member.getEmail())) {
                throw new ServiceException("邮箱格式不正确");
            }
            if (!TextUtil.isBlank(newPassword)) {
                if (newPassword.length() < 6) {
                    throw new ServiceException("新密码不能少于 6 位");
                }
                member.setPassword(newPassword);
            }
            memberDao.update(member);
            return member;
        } catch (SQLException e) {
            throw new ServiceException("保存个人资料失败：" + e.getMessage(), e);
        }
    }

    private void validate(Member member) throws ServiceException {
        if (TextUtil.isBlank(member.getUsername())) {
            throw new ServiceException("用户名不能为空");
        }
        if (TextUtil.isBlank(member.getPassword())) {
            throw new ServiceException("密码不能为空");
        }
        if (member.getPassword().length() < 6) {
            throw new ServiceException("密码不能少于 6 位");
        }
        member.setUsername(member.getUsername().trim());
        member.setName(TextUtil.trimToNull(member.getName()));
        member.setPhone(TextUtil.trimToNull(member.getPhone()));
        member.setEmail(TextUtil.trimToNull(member.getEmail()));
        if (!TextUtil.isValidPhone(member.getPhone())) {
            throw new ServiceException("手机号格式不正确");
        }
        if (!TextUtil.isValidEmail(member.getEmail())) {
            throw new ServiceException("邮箱格式不正确");
        }
    }
}
