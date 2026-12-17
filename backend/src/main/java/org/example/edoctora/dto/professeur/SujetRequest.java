package org.example.edoctora.dto.professeur;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SujetRequest {
    @NotBlank
    private String titre;

    @NotBlank
    private String description;

    @NotNull
    private Long formationDoctoraleId;
}
