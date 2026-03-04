package udpm.hn.server.infrastructure.constant;

import lombok.Getter;

import java.time.LocalTime;

@Getter
public enum study {
    CA1(LocalTime.of(7, 0), LocalTime.of(9, 15)),
    CA2(LocalTime.of(9, 16), LocalTime.of(11, 30)),
    CA3(LocalTime.of(11, 31), LocalTime.of(14, 0)),
    CA4(LocalTime.of(14, 1), LocalTime.of(16, 10)),
    CA5(LocalTime.of(16, 11), LocalTime.of(18, 20)),
    CA6(LocalTime.of(18, 21), LocalTime.of(20, 30));

    private final LocalTime startTime;
    private final LocalTime endTime;


    study(LocalTime startTime, LocalTime endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public static study getCurrentShift() {
        LocalTime now = LocalTime.now();
        for (study shift : study.values()) {
            if ((now.isAfter(shift.getStartTime()) || now.equals(shift.getStartTime()))
                    && now.isBefore(shift.getEndTime())) {
                return shift;
            }
        }
        return null;
    }

    public static study fromString(String shift) {
        for (study s : study.values()) {
            if (s.name().equalsIgnoreCase(shift)) {
                return s;
            }
        }
        return null;
    }

    public static String getShift(study shift) {
        return shift.name();
    }

    public static String[] getValidShift() {
        String[] shiftNames = new String[study.values().length];
        for (int i = 0; i < shiftNames.length; i++) {
            shiftNames[i] = study.values()[i].name();
        }
        return shiftNames;
    }
}