package org.example.edoctora.dto.professeur;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class InscriptionProfesseurDto {
    private Long id;
    private Long candidatId;
    private String nomCandidat;
    private String prenomCandidat;
    private Long sujetId;
    private String sujet;
    private Boolean validee;
}
