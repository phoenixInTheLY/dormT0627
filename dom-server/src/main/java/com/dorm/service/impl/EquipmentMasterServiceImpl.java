package com.dorm.service.impl;

import com.dorm.entity.EquipmentMaster;
import com.dorm.entity.dto.EquipmentMasterDTO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.EquipmentMasterMapper;
import com.dorm.service.EquipmentMasterService;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EquipmentMasterServiceImpl implements EquipmentMasterService {

    private final EquipmentMasterMapper mapper;
    private final SqlSessionFactory ssf;

    public EquipmentMasterServiceImpl(EquipmentMasterMapper mapper, SqlSessionFactory ssf) {
        this.mapper = mapper; this.ssf = ssf;
    }

    @Override
    public List<EquipmentMaster> listAll() {
        return mapper.selectAll();
    }

    @Override
    public EquipmentMaster getById(String equipmentId) {
        EquipmentMaster e = mapper.selectById(equipmentId);
        if (e == null) throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "備品が存在しません");
        return e;
    }

    @Override
    public String create(EquipmentMasterDTO dto) {
        String id = generateId();
        EquipmentMaster e = new EquipmentMaster();
        e.setEquipmentId(id);
        e.setEquipmentName(dto.getEquipmentName());
        e.setEquipmentType(dto.getEquipmentType());
        mapper.insert(e);
        return id;
    }

    @Override
    public void update(String equipmentId, EquipmentMasterDTO dto) {
        if (mapper.selectById(equipmentId) == null)
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "備品が存在しません");
        EquipmentMaster e = new EquipmentMaster();
        e.setEquipmentId(equipmentId);
        e.setEquipmentName(dto.getEquipmentName());
        e.setEquipmentType(dto.getEquipmentType());
        mapper.update(e);
    }

    @Override
    public void delete(String equipmentId) {
        if (mapper.selectById(equipmentId) == null)
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "備品が存在しません");
        mapper.deleteById(equipmentId);
    }

    private String generateId() {
        try (SqlSession s = ssf.openSession()) {
            String max = s.selectOne("com.dorm.mapper.EquipmentMasterMapper.selectMaxId");
            if (max == null || max.isEmpty()) return "EQ001";
            int n = Integer.parseInt(max.substring(2)) + 1;
            return String.format("EQ%03d", n);
        }
    }
}
