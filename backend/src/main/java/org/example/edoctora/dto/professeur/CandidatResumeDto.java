package org.example.edoctora.dto.professeur;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CandidatResumeDto {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Long sujetId;
    private String sujet;
}
