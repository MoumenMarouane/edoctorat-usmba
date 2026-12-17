package org.example.edoctora.dto.professeur;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.example.edoctora.dto.publicapi.SujetDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class CommissionDto {
    private Long id;
    private LocalDate date;
    private LocalTime heure;
    private String lieu;
    private Long laboratoireId;
    private String laboratoire;
    private List<CommissionMembreDto> membres;
    private List<SujetDto> sujets;
    private List<CommissionCandidatDto> candidats;
}
