package org.example.edoctora.dto.labo;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class InscriptionResumeDto {
    private Long id;
    private Long candidatId;
    private String nom;
    private String prenom;
    private Long sujetId;
    private String sujet;
    private LocalDate dateDepotDossier;
    private String remarque;
    private Boolean validee;
}
