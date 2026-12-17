package org.example.edoctora.dto.candidat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CandidatProfilUpdateRequest {
    @NotBlank
    private String nom;

    @NotBlank
    private String prenom;

    private String nomCandidatAr;
    private String prenomCandidatAr;
    private String adresse;
    private String adresseAr;
    private String sexe;

    @NotBlank
    private String villeDeNaissance;

    private String villeDeNaissanceAr;

    @NotBlank
    private String ville;

    @NotNull
    private LocalDate dateDeNaissance;

    private String typeDeHandiCape;
    private String academie;
    private String telCandidat;
    private String situationFamiliale;

    @NotNull
    private Long paysId;

    @NotNull
    private Boolean fonctionaire;
}
