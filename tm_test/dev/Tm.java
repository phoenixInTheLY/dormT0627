import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Tm {
    
    /**
     * 计算两个日期之间相隔的天数
     */
    public static long daysBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.DAYS.between(startDate, endDate);
    }
    
    /**
     * 计算指定日期后的N天
     */
    public static LocalDate addDays(LocalDate date, int days) {
        return date.plusDays(days);
    }
    
    /**
     * 计算指定日期前的N天
     */
    public static LocalDate subtractDays(LocalDate date, int days) {
        return date.minusDays(days);
    }
    
    /**
     * 计算两个日期之间相隔的月数
     */
    public static long monthsBetween(LocalDate startDate, LocalDate endDate) {
        return ChronoUnit.MONTHS.between(startDate, endDate);
    }
    
    /**
     * 计算指定日期是否在两个日期之间
     */
    public static boolean isBetween(LocalDate date, LocalDate startDate, LocalDate endDate) {
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }
}
