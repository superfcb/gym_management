package com.gym.entity;

/**
 * 器材实体，对应 equipment 表。
 */
public class Equipment {

    private long id;
    private String name;
    private String type;
    private String purchaseDate;
    private String status;

    public Equipment() {
    }

    public Equipment(long id, String name, String type, String purchaseDate, String status) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.purchaseDate = purchaseDate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(String purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
