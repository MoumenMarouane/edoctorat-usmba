package org.example.edoctora.dto.candidat;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CandidatInscriptionRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String password;

    private String nom;
    private String prenom;

    private String nomCandidatAr;
    private String prenomCandidatAr;
    private String adresse;
    private String adresseAr;
    private String sexe;

    @NotBlank
    private String cne;

    @NotBlank
    private String cin;

    @NotBlank
    private String villeDeNaissance;

    private String villeDeNaissanceAr;

    @NotBlank
    private String ville;

    @NotNull
    private LocalDate dateDeNaissance;

    @NotBlank
    private String pays;

    @NotNull
    private Boolean fonctionaire;

    private String telCandidat;
    private String typeDeHandiCape;
    private String situationFamiliale;
}
