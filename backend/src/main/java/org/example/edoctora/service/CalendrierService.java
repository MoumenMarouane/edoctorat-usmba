package org.example.edoctora.service;

import org.example.edoctora.dto.pole.CalendrierDto;
import org.example.edoctora.dto.pole.CalendrierUpdateRequest;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.directeur.Calendrier;
import org.example.edoctora.repository.directeur.CalendrierRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class CalendrierService {
    private final CalendrierRepository calendrierRepository;
    private final DtoMapper dtoMapper;

    public CalendrierService(CalendrierRepository calendrierRepository, DtoMapper dtoMapper) {
        this.calendrierRepository = calendrierRepository;
        this.dtoMapper = dtoMapper;
    }

    public void verifierOuvert(String action) {
        Calendrier calendrier = calendrierRepository.findByActionIgnoreCase(action)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette étape n’a pas de période configurée."));
        LocalDate aujourdHui = LocalDate.now();
        if (aujourdHui.isBefore(calendrier.getDateDebut()) || aujourdHui.isAfter(calendrier.getDateFin())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La période de cette étape est fermée.");
        }
    }

    @Transactional(readOnly = true)
    public List<CalendrierDto> listerPublic() {
        List<Calendrier> calendrier = calendrierRepository.findAllByOrderByIdAsc();
        List<CalendrierDto> resultats = new ArrayList<>();
        for (Calendrier ligne : calendrier) {
            resultats.add(dtoMapper.toDto(ligne));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<CalendrierDto> listerPourPole() {
        return listerPublic();
    }

    @Transactional
    public CalendrierDto modifierPourPole(Integer id, CalendrierUpdateRequest request) {
        Calendrier calendrier = calendrierRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Étape du calendrier introuvable."));
        if (request.getDateFin().isBefore(request.getDateDebut())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La date de fin doit suivre la date de début.");
        }
        calendrier.setDateDebut(request.getDateDebut());
        calendrier.setDateFin(request.getDateFin());
        return dtoMapper.toDto(calendrierRepository.save(calendrier));
    }
}
