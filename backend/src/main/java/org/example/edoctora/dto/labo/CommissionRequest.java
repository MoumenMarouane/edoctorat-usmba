package org.example.edoctora.dto.labo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
public class CommissionRequest {
    @NotNull
    private LocalDate dateCommission;

    @NotNull
    private LocalTime heure;

    @NotBlank
    private String lieu;

    @NotEmpty
    private List<@NotNull Long> professeurIds;
}
