package org.example.edoctora.dto.professeur;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EvaluationRequest {
    @NotNull
    private Long sujetId;

    @NotNull
    private Float noteDossier;

    @NotNull
    private Integer noteEntretien;

    @NotNull
    @Pattern(regexp = "LP|LA")
    private String decision;
}
