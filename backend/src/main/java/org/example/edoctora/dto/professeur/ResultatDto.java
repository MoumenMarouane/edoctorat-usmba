package org.example.edoctora.dto.professeur;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ResultatDto {
    private Long candidatId;
    private String nom;
    private String prenom;
    private Long sujetId;
    private String sujet;
    private Float noteDossier;
    private Integer noteEntretien;
    private String decision;
}
