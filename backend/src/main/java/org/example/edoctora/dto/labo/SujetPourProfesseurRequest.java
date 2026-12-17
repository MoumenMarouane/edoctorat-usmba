package org.example.edoctora.dto.labo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SujetPourProfesseurRequest {
    @NotNull
    private Long professeurId;

    @NotNull
    private Long formationDoctoraleId;

    @NotBlank
    private String titre;

    @NotBlank
    private String description;
}
