package com.dorm.entity.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 遨ｺ螳､扈溯ｮ｡VO
 */
public class VacancyStatsVO {
    private Integer totalRooms;
    private Integer occupiedRooms;
    private Integer vacantRooms;
    private String occupancyRate;
    private Map<String, VacancyTypeStat> byType;
    private Map<String, VacancyAreaStat> byArea;

    public Integer getTotalRooms() { return totalRooms; }
    public void setTotalRooms(Integer totalRooms) { this.totalRooms = totalRooms; }
    public Integer getOccupiedRooms() { return occupiedRooms; }
    public void setOccupiedRooms(Integer occupiedRooms) { this.occupiedRooms = occupiedRooms; }
    public Integer getVacantRooms() { return vacantRooms; }
    public void setVacantRooms(Integer vacantRooms) { this.vacantRooms = vacantRooms; }
    public String getOccupancyRate() { return occupancyRate; }
    public void setOccupancyRate(String occupancyRate) { this.occupancyRate = occupancyRate; }
    public Map<String, VacancyTypeStat> getByType() { return byType; }
    public void setByType(Map<String, VacancyTypeStat> byType) { this.byType = byType; }
    public Map<String, VacancyAreaStat> getByArea() { return byArea; }
    public void setByArea(Map<String, VacancyAreaStat> byArea) { this.byArea = byArea; }

    public static class VacancyTypeStat {
        private Integer total;
        private Integer vacant;
        private Integer occupied;
        public Integer getTotal() { return total; }
        public void setTotal(Integer total) { this.total = total; }
        public Integer getVacant() { return vacant; }
        public void setVacant(Integer vacant) { this.vacant = vacant; }
        public Integer getOccupied() { return occupied; }
        public void setOccupied(Integer occupied) { this.occupied = occupied; }
    }

    public static class VacancyAreaStat {
        private Integer total;
        private Integer vacant;
        public Integer getTotal() { return total; }
        public void setTotal(Integer total) { this.total = total; }
        public Integer getVacant() { return vacant; }
        public void setVacant(Integer vacant) { this.vacant = vacant; }
    }
}
