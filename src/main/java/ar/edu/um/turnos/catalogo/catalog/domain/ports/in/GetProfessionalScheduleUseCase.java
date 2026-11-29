package ar.edu.um.turnos.catalogo.catalog.domain.ports.in;

import ar.edu.um.turnos.catalogo.catalog.domain.model.WeeklySchedule;
import java.util.List;
import java.util.Optional;

public interface GetProfessionalScheduleUseCase {
    /** Optional vacio si el profesional no existe o esta deshabilitado. */
    Optional<List<WeeklySchedule>> getProfessionalSchedule(Long professionalId);
}
