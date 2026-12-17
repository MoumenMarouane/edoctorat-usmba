package org.example.edoctora.dto.pole;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class CalendrierDto {
    private Integer id;
    private String action;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String pour;
}
