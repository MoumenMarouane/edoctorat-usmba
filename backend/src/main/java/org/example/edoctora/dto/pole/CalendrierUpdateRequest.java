package org.example.edoctora.dto.pole;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CalendrierUpdateRequest {
    @NotNull
    private LocalDate dateDebut;

    @NotNull
    private LocalDate dateFin;
}
