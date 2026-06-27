package com.dorm.service.impl;

import com.dorm.common.Result.PageResult;
import com.dorm.entity.Dormitory;
import com.dorm.entity.dto.DormitoryDTO;
import com.dorm.entity.vo.DormitoryDetailVO;
import com.dorm.entity.vo.DormitoryListVO;
import com.dorm.entity.vo.RoomVO;
import com.dorm.exception.BusinessException;
import com.dorm.exception.ErrorCode;
import com.dorm.mapper.DormitoryMapper;
import com.dorm.service.DormitoryService;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 寮管理サービス実装
 */
@Service
public class DormitoryServiceImpl implements DormitoryService {

    private final DormitoryMapper dormitoryMapper;
    private final SqlSessionFactory sqlSessionFactory;

    private static final Map<String, String> TYPE_LABEL = Map.of(
        "MALE", "男性寮",
        "FEMALE", "女性寮"
    );

    public DormitoryServiceImpl(DormitoryMapper dormitoryMapper, SqlSessionFactory sqlSessionFactory) {
        this.dormitoryMapper = dormitoryMapper;
        this.sqlSessionFactory = sqlSessionFactory;
    }

    @Override
    public PageResult<DormitoryListVO> list(int page, int size, String dormitoryId, String type, String layout, Integer roomCount, String keyword) {
        int offset = (page - 1) * size;
        List<Dormitory> dorms = dormitoryMapper.selectPage(dormitoryId, type, layout, roomCount, keyword, offset, size);
        long total = dormitoryMapper.countFiltered(dormitoryId, type, layout, roomCount, keyword);

        List<DormitoryListVO> items = new ArrayList<>();
        for (Dormitory d : dorms) {
            DormitoryListVO vo = new DormitoryListVO();
            vo.setDormitoryId(d.getDormitoryId());
            vo.setDormitoryName(d.getDormitoryName());
            vo.setAddress(d.getAddress());
            vo.setLayout(d.getLayout());
            vo.setDormitoryType(d.getDormitoryType());
            vo.setDormitoryTypeLabel(TYPE_LABEL.getOrDefault(d.getDormitoryType(), d.getDormitoryType()));
            vo.setRemarks(d.getRemarks());
            vo.setRoomCount(dormitoryMapper.countRooms(d.getDormitoryId()));
            vo.setVacancyCount(dormitoryMapper.countVacancies(d.getDormitoryId()));
            if (d.getCreatedAt() != null) {
                vo.setCreatedAt(d.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            items.add(vo);
        }
        return new PageResult<>(total, items);
    }

    @Override
    public DormitoryDetailVO getById(String dormitoryId) {
        Dormitory d = dormitoryMapper.selectById(dormitoryId);
        if (d == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }

        DormitoryDetailVO vo = new DormitoryDetailVO();
        vo.setDormitoryId(d.getDormitoryId());
        vo.setDormitoryName(d.getDormitoryName());
        vo.setAddress(d.getAddress());
        vo.setLayout(d.getLayout());
        vo.setDormitoryType(d.getDormitoryType());
        vo.setDormitoryTypeLabel(TYPE_LABEL.getOrDefault(d.getDormitoryType(), d.getDormitoryType()));
        vo.setRemarks(d.getRemarks());
        if (d.getCreatedAt() != null) {
            vo.setCreatedAt(d.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }
        if (d.getUpdatedAt() != null) {
            vo.setUpdatedAt(d.getUpdatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        // 部屋一覧
        try (SqlSession session = sqlSessionFactory.openSession()) {
            List<Map<String, Object>> rooms = session.selectList(
                "com.dorm.mapper.RoomMapper.selectCurrentOccupancies",
                Map.of("dormitoryId", dormitoryId));
            List<RoomVO> roomVOs = new ArrayList<>();
            for (Map<String, Object> rm : rooms) {
                RoomVO rv = new RoomVO();
                rv.setRoomId((String) rm.get("room_id"));
                rv.setRoomName((String) rm.get("room_name"));
                rv.setStatus("OCCUPIED");
                roomVOs.add(rv);
            }
            vo.setRooms(roomVOs);
        }
        return vo;
    }

    @Override
    public String create(DormitoryDTO dto) {
        // 名称+住所 重複チェック
        if (dormitoryMapper.selectByNameAndAddress(dto.getDormitoryName(), dto.getAddress(), null) != null) {
            throw new BusinessException(ErrorCode.DORM_DUPLICATE);
        }

        String dormitoryId = generateDormitoryId();
        Dormitory d = new Dormitory();
        d.setDormitoryId(dormitoryId);
        d.setDormitoryName(dto.getDormitoryName());
        d.setAddress(dto.getAddress());
        d.setLayout(dto.getLayout());
        d.setDormitoryType(dto.getDormitoryType());
        d.setRemarks(dto.getRemarks());
        dormitoryMapper.insert(d);
        return dormitoryId;
    }

    @Override
    public void update(String dormitoryId, DormitoryDTO dto) {
        Dormitory existing = dormitoryMapper.selectById(dormitoryId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }

        // BR-01: 種別変更不可
        if (dto.getDormitoryType() != null && !dto.getDormitoryType().equals(existing.getDormitoryType())) {
            throw new BusinessException(ErrorCode.DORM_TYPE_CANNOT_CHANGE);
        }

        // 名称+住所 重複チェック（自分自身は除外）
        if (dormitoryMapper.selectByNameAndAddress(dto.getDormitoryName(), dto.getAddress(), dormitoryId) != null) {
            throw new BusinessException(ErrorCode.DORM_DUPLICATE);
        }

        Dormitory d = new Dormitory();
        d.setDormitoryId(dormitoryId);
        d.setDormitoryName(dto.getDormitoryName());
        d.setAddress(dto.getAddress());
        d.setLayout(dto.getLayout());
        d.setRemarks(dto.getRemarks());
        dormitoryMapper.update(d);
    }

    @Override
    public void delete(String dormitoryId) {
        Dormitory existing = dormitoryMapper.selectById(dormitoryId);
        if (existing == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }

        int roomCount = dormitoryMapper.countRooms(dormitoryId);
        if (roomCount > 0) {
            throw new BusinessException(ErrorCode.DORM_HAS_ROOMS.getCode(),
                "この寮には部屋が存在するため削除できません。先に部屋を削除してください（" + roomCount + "部屋）");
        }

        dormitoryMapper.deleteById(dormitoryId);
    }

    @Override
    public Map<String, Object> getVacancySummary(String dormitoryId) {
        Dormitory d = dormitoryMapper.selectById(dormitoryId);
        if (d == null) {
            throw new BusinessException(ErrorCode.DORM_NOT_FOUND);
        }

        int totalRooms = dormitoryMapper.countRooms(dormitoryId);
        int vacancies = dormitoryMapper.countVacancies(dormitoryId);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dormitoryId", dormitoryId);
        result.put("dormitoryName", d.getDormitoryName());
        result.put("totalRooms", totalRooms);
        result.put("occupiedRooms", totalRooms - vacancies);
        result.put("vacancyRooms", vacancies);
        return result;
    }

    private String generateDormitoryId() {
        try (SqlSession session = sqlSessionFactory.openSession()) {
            String maxId = session.selectOne("com.dorm.mapper.DormitoryMapper.selectMaxId");
            if (maxId == null || maxId.isEmpty()) return "D001";
            int num = Integer.parseInt(maxId.substring(1)) + 1;
            return String.format("D%03d", num);
        }
    }
}
