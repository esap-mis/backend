package ru.javavlsu.kb.esap.domain.core.repository;

import java.time.LocalDate;

public interface AppointmentsCountByDayProjection {
    LocalDate getDate();
    Long getCount();
}
