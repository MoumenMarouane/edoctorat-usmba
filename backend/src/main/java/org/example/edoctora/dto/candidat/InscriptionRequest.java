package org.example.edoctora.dto.candidat;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InscriptionRequest {
    @NotNull
    private Long sujetId;
}
