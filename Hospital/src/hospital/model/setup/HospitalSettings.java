package hospital.model.setup;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

// Owner: M2
public class HospitalSettings {
    private LocalTime openTime = LocalTime.of(9, 0);
    private LocalTime closeTime = LocalTime.of(17, 0);
    private int slotMinutes = 20;
    private Set<DayOfWeek> workingDays = Set.of(DayOfWeek.SUNDAY, DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY);

    public LocalTime getOpenTime() {
        return openTime;
    }

    public LocalTime getCloseTime() {
        return closeTime;
    }

    public int getSlotMinutes() {
        return slotMinutes;
    }

    public Set<DayOfWeek> getWorkingDays() {
        return workingDays;
    }
}
