package com.dorm.service.impl;

import com.dorm.entity.Dormitory;
import com.dorm.entity.Room;
import com.dorm.entity.vo.VacancyListVO;
import com.dorm.entity.vo.VacancyListVO.DormitoryVacancy;
import com.dorm.entity.vo.VacancyListVO.RoomVacancy;
import com.dorm.mapper.VacancyMapper;
import com.dorm.service.VacancyService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 空室管理サービス実装
 */
@Service
public class VacancyServiceImpl implements VacancyService {

    @Override
    public Map<String, Object> stats() {
        int totalRooms = vacancyMapper.countTotalRoomsInAll();
        int vacantRooms = vacancyMapper.countTotalVacancies();
        int occupiedRooms = totalRooms - vacantRooms;
        String occupancyRate = totalRooms > 0
            ? String.format("%.1f%%", occupiedRooms * 100.0 / totalRooms)
            : "0%";

        Map<String, Object> byType = Map.of(
            "MALE", Map.of(
                "total", vacancyMapper.countRoomsByType("MALE"),
                "vacant", vacancyMapper.countVacanciesByType("MALE")
            ),
            "FEMALE", Map.of(
                "total", vacancyMapper.countRoomsByType("FEMALE"),
                "vacant", vacancyMapper.countVacanciesByType("FEMALE")
            )
        );

        return Map.of(
            "totalRooms", totalRooms,
            "occupiedRooms", occupiedRooms,
            "vacantRooms", vacantRooms,
            "occupancyRate", occupancyRate,
            "byType", byType
        );
    }

    private final VacancyMapper vacancyMapper;

    public VacancyServiceImpl(VacancyMapper vacancyMapper) {
        this.vacancyMapper = vacancyMapper;
    }

    @Override
    public VacancyListVO list(String gender, String area) {
        VacancyListVO result = new VacancyListVO();

        // 全体統計
        result.setTotalVacancies(vacancyMapper.countTotalVacancies());
        result.setMaleVacancies(vacancyMapper.countVacanciesByType("MALE"));
        result.setFemaleVacancies(vacancyMapper.countVacanciesByType("FEMALE"));

        // 寮一覧
        List<Dormitory> dormitories = vacancyMapper.selectDormitories(gender, area);
        List<DormitoryVacancy> dormList = new ArrayList<>();

        for (Dormitory d : dormitories) {
            DormitoryVacancy dv = new DormitoryVacancy();
            dv.setDormitoryId(d.getDormitoryId());
            dv.setDormitoryName(d.getDormitoryName());
            dv.setDormitoryType(d.getDormitoryType());

            // 部屋一覧
            List<Room> rooms = vacancyMapper.selectRoomsByDormitory(d.getDormitoryId());
            List<RoomVacancy> roomList = new ArrayList<>();
            int totalRooms = rooms.size();
            int vacantRooms = 0;

            for (Room r : rooms) {
                RoomVacancy rv = new RoomVacancy();
                rv.setRoomId(r.getRoomId());
                rv.setRoomName(r.getRoomName());
                rv.setAreaSqm(r.getAreaSqm() != null ? r.getAreaSqm() : BigDecimal.ZERO);

                // 入居中かどうか判定
                Map<String, Object> occupant = vacancyMapper.selectCurrentOccupant(r.getRoomId());
                if (occupant != null && !occupant.isEmpty()) {
                    rv.setStatus("OCCUPIED");
                    rv.setStatusLabel("入居中");
                    rv.setCurrentOccupant((String) occupant.get("employeeName"));
                    rv.setMoveInDate((String) occupant.get("moveInDate"));
                } else {
                    rv.setStatus("VACANT");
                    rv.setStatusLabel("空室");
                    vacantRooms++;
                }

                roomList.add(rv);
            }

            dv.setTotalRooms(totalRooms);
            dv.setVacantRooms(vacantRooms);
            dv.setRooms(roomList);
            dormList.add(dv);
        }

        result.setDormitories(dormList);
        return result;
    }
}
