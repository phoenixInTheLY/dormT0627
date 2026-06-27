package com.dorm.service.impl;

import com.dorm.entity.EquipmentProcess;
import com.dorm.entity.dto.EquipmentProcessDTO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.EquipmentProcessMapper;
import com.dorm.service.EquipmentProcessService;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EquipmentProcessServiceImpl implements EquipmentProcessService {

    private final EquipmentProcessMapper mapper;
    private final SqlSessionFactory ssf;

    private static final Map<String, String> TYPE_LABEL = Map.of(
        "DISPOSE", "廃棄", "STORE", "保管", "REUSE", "次回利用"
    );

    public EquipmentProcessServiceImpl(EquipmentProcessMapper mapper, SqlSessionFactory ssf) {
        this.mapper = mapper; this.ssf = ssf;
    }

    @Override
    public List<Map<String, Object>> listAll() {
        List<EquipmentProcess> list = mapper.selectAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (EquipmentProcess ep : list) {
            result.add(toMap(ep));
        }
        return result;
    }

    @Override
    public Map<String, Object> getById(String processId) {
        EquipmentProcess ep = mapper.selectById(processId);
        if (ep == null) throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "処理記録が存在しません");
        return toMap(ep);
    }

    @Override
    public String create(EquipmentProcessDTO dto) {
        String id = generateId();
        EquipmentProcess ep = new EquipmentProcess();
        ep.setProcessId(id);
        ep.setOccupancyId(dto.getOccupancyId());
        ep.setEquipmentId(dto.getEquipmentId());
        ep.setProcessType(dto.getProcessType());
        ep.setStorageLocation(dto.getStorageLocation());
        ep.setStatus(dto.getStatus());
        mapper.insert(ep);
        return id;
    }

    @Override
    public void update(String processId, EquipmentProcessDTO dto) {
        if (mapper.selectById(processId) == null)
            throw new BusinessException(ErrorCode.NOT_FOUND.getCode(), "処理記録が存在しません");
        EquipmentProcess ep = new EquipmentProcess();
        ep.setProcessId(processId);
        ep.setProcessType(dto.getProcessType());
        ep.setStorageLocation(dto.getStorageLocation());
        ep.setStatus(dto.getStatus());
        mapper.update(ep);
    }

    @Override
    public List<Map<String, Object>> listByOccupancy(String occupancyId) {
        List<EquipmentProcess> list = mapper.selectByOccupancyId(occupancyId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (EquipmentProcess ep : list) {
            result.add(toMapWithName(ep));
        }
        return result;
    }

    private Map<String, Object> toMap(EquipmentProcess ep) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("processId", ep.getProcessId());
        m.put("occupancyId", ep.getOccupancyId());
        m.put("equipmentId", ep.getEquipmentId());
        m.put("processType", ep.getProcessType());
        m.put("processTypeLabel", TYPE_LABEL.getOrDefault(ep.getProcessType(), ep.getProcessType()));
        m.put("storageLocation", ep.getStorageLocation());
        m.put("status", ep.getStatus());
        if (ep.getProcessedAt() != null) m.put("processedAt", ep.getProcessedAt().toString());
        return m;
    }

    private Map<String, Object> toMapWithName(EquipmentProcess ep) {
        Map<String, Object> m = toMap(ep);
        try (SqlSession s = ssf.openSession()) {
            Map<String, Object> eq = s.selectOne(
                "com.dorm.mapper.EquipmentMasterMapper.selectNameById", ep.getEquipmentId());
            if (eq != null) {
                m.put("equipmentName", eq.get("equipment_name"));
            }
        }
        return m;
    }

    private String generateId() {
        try (SqlSession s = ssf.openSession()) {
            String max = s.selectOne("com.dorm.mapper.EquipmentProcessMapper.selectMaxId");
            if (max == null || max.isEmpty()) return "EP001";
            int n = Integer.parseInt(max.substring(2)) + 1;
            return String.format("EP%03d", n);
        }
    }
}
