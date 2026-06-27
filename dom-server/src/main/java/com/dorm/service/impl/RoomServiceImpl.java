package com.dorm.service.impl;

import com.dorm.entity.Dormitory;
import com.dorm.entity.Room;
import com.dorm.entity.dto.RoomDTO;
import com.dorm.entity.vo.OccupantVO;
import com.dorm.entity.vo.RoomVO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.DormitoryMapper;
import com.dorm.mapper.RoomMapper;
import com.dorm.service.RoomService;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 部屋管理サービス実装
 */
@Service
public class RoomServiceImpl implements RoomService {

    private final RoomMapper roomMapper;
    private final DormitoryMapper dormitoryMapper;
    private final SqlSessionFactory sqlSessionFactory;

    private static final Map<String, String> STATUS_LABEL = Map.of(
        "VACANT", "空室",
        "OCCUPIED", "入居中",
        "RESERVED", "予約済"
    );

    public RoomServiceImpl(RoomMapper roomMapper, DormitoryMapper dormitoryMapper,
                           SqlSessionFactory sqlSessionFactory) {
        this.roomMapper = roomMapper;
        this.dormitoryMapper = dormitoryMapper;
        this.sqlSessionFactory = sqlSessionFactory;
    }

    @Override
    public Map<String, Object> listByDormitory(String dormitoryId) {
        Dormitory dorm = dormitoryMapper.selectById(dormitoryId);
        if (dorm == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }

        List<Room> rooms = roomMapper.selectByDormitoryId(dormitoryId);
        Map<String, Map<String, Object>> occupantMap = buildOccupantMap(dormitoryId);

        List<RoomVO> roomVOs = new ArrayList<>();
        for (Room r : rooms) {
            roomVOs.add(buildRoomVO(r, occupantMap));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dormitoryId", dorm.getDormitoryId());
        result.put("dormitoryName", dorm.getDormitoryName());
        result.put("dormitoryType", dorm.getDormitoryType());
        result.put("rooms", roomVOs);
        return result;
    }

    @Override
    public RoomVO getById(String roomId) {
        Room r = roomMapper.selectById(roomId);
        if (r == null) {
            throw new BusinessException(ErrorCode.ROOM_NOT_FOUND);
        }

        RoomVO vo = buildRoomVO(r, Collections.emptyMap());

        Dormitory dorm = dormitoryMapper.selectById(r.getDormitoryId());
        if (dorm != null) {
            vo.setDormitoryId(dorm.getDormitoryId());
            vo.setDormitoryName(dorm.getDormitoryName());
            vo.setDormitoryType(dorm.getDormitoryType());
        }

        // 単一部屋の入居者
        try (SqlSession session = sqlSessionFactory.openSession()) {
            Map<String, Object> occ = session.selectOne(
                "com.dorm.mapper.RoomMapper.selectCurrentOccupant",
                Map.of("roomId", roomId));
            if (occ != null) {
                vo.setStatus("OCCUPIED");
                vo.setStatusLabel("入居中");
                OccupantVO occupant = new OccupantVO();
                occupant.setEmployeeId((String) occ.get("employee_id"));
                occupant.setEmployeeName((String) occ.get("employee_name"));
                if (occ.get("move_in_date") != null) {
                    occupant.setMoveInDate(occ.get("move_in_date").toString());
                }
                vo.setCurrentOccupant(occupant);
            } else if (vo.getStatus() == null) {
                vo.setStatus("VACANT");
                vo.setStatusLabel("空室");
            }
        }
        return vo;
    }

    @Override
    public String create(RoomDTO dto) {
        Dormitory dorm = dormitoryMapper.selectById(dto.getDormitoryId());
        if (dorm == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }
        if (roomMapper.selectByDormitoryAndName(dto.getDormitoryId(), dto.getRoomName(), null) != null) {
            throw new BusinessException(ErrorCode.ROOM_DUPLICATE_NAME);
        }

        String roomId = generateRoomId();
        Room r = new Room();
        r.setRoomId(roomId);
        r.setDormitoryId(dto.getDormitoryId());
        r.setRoomName(dto.getRoomName());
        r.setAreaSqm(dto.getAreaSqm());
        r.setCapacity(dto.getCapacity() != null ? dto.getCapacity() : 1);
        roomMapper.insert(r);
        return roomId;
    }

    @Override
    public void update(String roomId, RoomDTO dto) {
        Room existing = roomMapper.selectById(roomId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.ROOM_NOT_FOUND);
        }
        // 名称が変更された場合のみ重複チェック
        if (!dto.getRoomName().equals(existing.getRoomName())
                && roomMapper.selectByDormitoryAndName(
                    existing.getDormitoryId(), dto.getRoomName(), roomId) != null) {
            throw new BusinessException(ErrorCode.ROOM_DUPLICATE_NAME);
        }

        Room r = new Room();
        r.setRoomId(roomId);
        r.setRoomName(dto.getRoomName());
        r.setAreaSqm(dto.getAreaSqm());
        r.setCapacity(dto.getCapacity() != null ? dto.getCapacity() : 1);
        roomMapper.update(r);
    }

    @Override
    public void delete(String roomId) {
        Room existing = roomMapper.selectById(roomId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.ROOM_NOT_FOUND);
        }
        int historyCount = roomMapper.countOccupancyHistory(roomId);
        if (historyCount > 0) {
            throw new BusinessException(ErrorCode.ROOM_HAS_HISTORY.getCode(),
                "この部屋に入居履歴があるため削除できません（" + historyCount + "件）");
        }
        roomMapper.deleteById(roomId);
    }

    @Override
    public List<Map<String, Object>> getOccupancyHistory(String roomId) {
        if (roomMapper.selectById(roomId) == null) {
            throw new BusinessException(ErrorCode.ROOM_NOT_FOUND);
        }
        try (SqlSession session = sqlSessionFactory.openSession()) {
            return session.selectList(
                "com.dorm.mapper.RoomMapper.selectOccupancyHistoryByRoom", roomId);
        }
    }

    // ---- private helpers ----

    private Map<String, Map<String, Object>> buildOccupantMap(String dormitoryId) {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            List<Map<String, Object>> list = session.selectList(
                "com.dorm.mapper.RoomMapper.selectCurrentOccupancies",
                Map.of("dormitoryId", dormitoryId));
            Map<String, Map<String, Object>> map = new HashMap<>();
            for (Map<String, Object> occ : list) {
                map.put((String) occ.get("room_id"), occ);
            }
            return map;
        }
    }

    private RoomVO buildRoomVO(Room r, Map<String, Map<String, Object>> occupantMap) {
        RoomVO vo = new RoomVO();
        vo.setRoomId(r.getRoomId());
        vo.setRoomName(r.getRoomName());
        vo.setAreaSqm(r.getAreaSqm());
        vo.setCapacity(r.getCapacity());
        if (r.getCreatedAt() != null) {
            vo.setCreatedAt(r.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (r.getUpdatedAt() != null) {
            vo.setUpdatedAt(r.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        Map<String, Object> occ = occupantMap.get(r.getRoomId());
        if (occ != null) {
            vo.setStatus("OCCUPIED");
            vo.setStatusLabel("入居中");
            OccupantVO occupant = new OccupantVO();
            occupant.setEmployeeId((String) occ.get("employee_id"));
            occupant.setEmployeeName((String) occ.get("employee_name"));
            if (occ.get("move_in_date") != null) {
                occupant.setMoveInDate(occ.get("move_in_date").toString());
            }
            vo.setCurrentOccupant(occupant);
        } else {
            vo.setStatus("VACANT");
            vo.setStatusLabel("空室");
        }
        return vo;
    }

    private String generateRoomId() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            String maxId = session.selectOne("com.dorm.mapper.RoomMapper.selectMaxRoomId");
            if (maxId == null || maxId.isEmpty()) return "R001";
            int num = Integer.parseInt(maxId.substring(1)) + 1;
            return String.format("R%03d", num);
        }
    }
}
