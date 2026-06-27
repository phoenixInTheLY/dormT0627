package com.dorm.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 空室一覧レスポンス VO
 */
public class VacancyListVO {
    private Integer totalVacancies;
    private Integer maleVacancies;
    private Integer femaleVacancies;
    private List<DormitoryVacancy> dormitories;

    public Integer getTotalVacancies() { return totalVacancies; }
    public void setTotalVacancies(Integer totalVacancies) { this.totalVacancies = totalVacancies; }
    public Integer getMaleVacancies() { return maleVacancies; }
    public void setMaleVacancies(Integer maleVacancies) { this.maleVacancies = maleVacancies; }
    public Integer getFemaleVacancies() { return femaleVacancies; }
    public void setFemaleVacancies(Integer femaleVacancies) { this.femaleVacancies = femaleVacancies; }
    public List<DormitoryVacancy> getDormitories() { return dormitories; }
    public void setDormitories(List<DormitoryVacancy> dormitories) { this.dormitories = dormitories; }

    public static class DormitoryVacancy {
        private String dormitoryId;
        private String dormitoryName;
        private String dormitoryType;
        private Integer totalRooms;
        private Integer vacantRooms;
        private List<RoomVacancy> rooms;

        public String getDormitoryId() { return dormitoryId; }
        public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
        public String getDormitoryName() { return dormitoryName; }
        public void setDormitoryName(String dormitoryName) { this.dormitoryName = dormitoryName; }
        public String getDormitoryType() { return dormitoryType; }
        public void setDormitoryType(String dormitoryType) { this.dormitoryType = dormitoryType; }
        public Integer getTotalRooms() { return totalRooms; }
        public void setTotalRooms(Integer totalRooms) { this.totalRooms = totalRooms; }
        public Integer getVacantRooms() { return vacantRooms; }
        public void setVacantRooms(Integer vacantRooms) { this.vacantRooms = vacantRooms; }
        public List<RoomVacancy> getRooms() { return rooms; }
        public void setRooms(List<RoomVacancy> rooms) { this.rooms = rooms; }
    }

    public static class RoomVacancy {
        private String roomId;
        private String roomName;
        private BigDecimal areaSqm;
        private String status;
        private String statusLabel;
        private String currentOccupant;
        private String moveInDate;

        public String getRoomId() { return roomId; }
        public void setRoomId(String roomId) { this.roomId = roomId; }
        public String getRoomName() { return roomName; }
        public void setRoomName(String roomName) { this.roomName = roomName; }
        public BigDecimal getAreaSqm() { return areaSqm; }
        public void setAreaSqm(BigDecimal areaSqm) { this.areaSqm = areaSqm; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getStatusLabel() { return statusLabel; }
        public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }
        public String getCurrentOccupant() { return currentOccupant; }
        public void setCurrentOccupant(String currentOccupant) { this.currentOccupant = currentOccupant; }
        public String getMoveInDate() { return moveInDate; }
        public void setMoveInDate(String moveInDate) { this.moveInDate = moveInDate; }
    }
}
