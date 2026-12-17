package org.example.edoctora.dto.publicapi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SujetDto {
    private Long id;
    private String titre;
    private String description;
    private Long formationDoctoraleId;
    private String formationDoctorale;
    private Long professeurId;
    private String nomProfesseur;
    private String prenomProfesseur;
    private Long laboratoireId;
}
