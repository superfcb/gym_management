package com.gym.service;

import com.gym.dao.EquipmentDao;
import com.gym.entity.Equipment;
import com.gym.util.TextUtil;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * 器材管理业务。
 */
public class EquipmentService {

    public static final List<String> STATUS_OPTIONS =
            Arrays.asList("可用", "维修中", "报废");

    private final EquipmentDao equipmentDao = new EquipmentDao();

    public List<Equipment> list(String keyword) throws ServiceException {
        try {
            return equipmentDao.findAll(keyword);
        } catch (SQLException e) {
            throw new ServiceException("查询器材失败：" + e.getMessage(), e);
        }
    }

    public void create(Equipment equipment) throws ServiceException {
        validate(equipment);
        try {
            equipmentDao.insert(equipment);
        } catch (SQLException e) {
            throw new ServiceException("新增器材失败：" + e.getMessage(), e);
        }
    }

    public void update(Equipment equipment) throws ServiceException {
        validate(equipment);
        try {
            if (equipmentDao.update(equipment) == 0) {
                throw new ServiceException("器材不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("修改器材失败：" + e.getMessage(), e);
        }
    }

    public void delete(long id) throws ServiceException {
        try {
            if (equipmentDao.delete(id) == 0) {
                throw new ServiceException("器材不存在或已被删除");
            }
        } catch (SQLException e) {
            throw new ServiceException("删除器材失败：" + e.getMessage(), e);
        }
    }

    private void validate(Equipment equipment) throws ServiceException {
        if (TextUtil.isBlank(equipment.getName())) {
            throw new ServiceException("器材名称不能为空");
        }
        if (!STATUS_OPTIONS.contains(equipment.getStatus())) {
            throw new ServiceException("器材状态必须是：可用 / 维修中 / 报废");
        }
        equipment.setName(equipment.getName().trim());
        equipment.setType(TextUtil.trimToNull(equipment.getType()));
        equipment.setPurchaseDate(TextUtil.trimToNull(equipment.getPurchaseDate()));
    }
}
