package org.example.edoctora.dto.candidat;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@AllArgsConstructor
public class NotificationDto {
    private Long id;
    private String type;
    private String message;
    private String sujet;
    private LocalDate dateCommission;
    private LocalTime heureCommission;
    private String lieuCommission;
}
