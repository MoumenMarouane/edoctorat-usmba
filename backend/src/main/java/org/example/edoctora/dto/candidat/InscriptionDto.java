package org.example.edoctora.dto.candidat;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class InscriptionDto {
    private Long id;
    private Long sujetId;
    private String sujet;
    private LocalDate dateDepotDossier;
    private String remarque;
    private Boolean validee;
}
