package org.example.edoctora.dto.candidat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class DiplomeRequest {
    @NotBlank
    private String intitule;

    private String type;

    @NotNull
    private LocalDate dateCommission;

    @NotBlank
    private String mention;

    @NotBlank
    private String pays;

    @NotBlank
    private String etablissement;

    private String specialite;

    @NotBlank
    private String ville;

    @NotBlank
    private String province;

    private Double moyenGenerale;
}
