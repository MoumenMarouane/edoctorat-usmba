package org.example.edoctora.dto.publicapi;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LaboratoireDto {
    private Long id;
    private String nom;
    private String etablissementId;
}
