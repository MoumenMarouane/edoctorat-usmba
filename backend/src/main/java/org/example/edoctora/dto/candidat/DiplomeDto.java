package org.example.edoctora.dto.candidat;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class DiplomeDto {
    private Long id;
    private String intitule;
    private String type;
    private LocalDate dateCommission;
    private String mention;
    private String pays;
    private String etablissement;
    private String specialite;
    private String ville;
    private String province;
    private Double moyenGenerale;
}
