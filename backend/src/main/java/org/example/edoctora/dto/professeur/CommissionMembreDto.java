package org.example.edoctora.dto.professeur;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CommissionMembreDto {
    private Long professeurId;
    private String nom;
    private String prenom;
}
