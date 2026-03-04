package udpm.hn.server.infrastructure.constant;

import lombok.Getter;

import java.time.LocalTime;

@Getter
public enum Shift {
    CA1(LocalTime.of(7, 0), LocalTime.of(9, 15)),
    CA2(LocalTime.of(9, 16), LocalTime.of(11, 30)),
    CA3(LocalTime.of(11, 31), LocalTime.of(14, 0)),
    CA4(LocalTime.of(14, 1), LocalTime.of(16, 10)),
    CA5(LocalTime.of(16, 11), LocalTime.of(18, 20)),
    CA6(LocalTime.of(18, 21), LocalTime.of(20, 30));

    private final LocalTime startTime;
    private final LocalTime endTime;

    Shift(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public static Shift getCurrentShift() {
        LocalTime now = LocalTime.now();
        for (Shift shift : Shift.values()) {
            if ((now.isAfter(shift.getStartTime()) ||
                    now.equals(shift.getStartTime())) && now.isBefore(shift.getEndTime())
            ) {
                return shift;
            }
        }
        return null;
    }

    public static Shift fromString(String shift) {
        for (Shift s : Shift.values()) {
            if (s.name().equals(shift)) {
                return s;
            }
        }
        return null;
    }

    public static String getShift(Shift shift) {
        return shift.name();
    }

}