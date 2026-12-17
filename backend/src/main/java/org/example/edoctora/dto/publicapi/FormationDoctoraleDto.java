package org.example.edoctora.dto.publicapi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FormationDoctoraleDto {
    private Long id;
    private String titre;
    private String initiale;
}
