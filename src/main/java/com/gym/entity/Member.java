package com.gym.entity;

/**
 * 会员实体，对应 member 表。
 */
public class Member {

    private long id;
    private String username;
    private String password;
    private String name;
    private String phone;
    private String email;

    public Member() {
    }

    public Member(long id, String username, String password, String name, String phone, String email) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /**
     * 界面上显示的名字：有姓名用姓名，没有则用登录名。
     */
    public String getDisplayName() {
        if (name != null && name.trim().length() > 0) {
            return name;
        }
        return username;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
