package org.example.edoctora.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.labo.InscriptionResumeDto;
import org.example.edoctora.dto.pole.CalendrierDto;
import org.example.edoctora.dto.pole.CalendrierUpdateRequest;
import org.example.edoctora.dto.professeur.ResultatDto;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Notification;
import org.example.edoctora.model.professeur.Examiner;
import org.example.edoctora.model.professeur.Inscription;
import org.example.edoctora.model.professeur.Sujet;
import org.example.edoctora.repository.candidat.CandidatRepository;
import org.example.edoctora.repository.candidat.NotificationRepository;
import org.example.edoctora.repository.professeur.ExaminerRepository;
import org.example.edoctora.repository.professeur.InscriptionRepository;
import org.example.edoctora.repository.professeur.SujetRepository;
import org.example.edoctora.repository.auth.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class PoleService {
    private final CalendrierService calendrierService;
    private final DtoMapper dtoMapper;
    private final CandidatRepository candidatRepository;
    private final SujetRepository sujetRepository;
    private final ExaminerRepository examinerRepository;
    private final InscriptionRepository inscriptionRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public PoleService(
            CalendrierService calendrierService,
            DtoMapper dtoMapper,
            CandidatRepository candidatRepository,
            SujetRepository sujetRepository,
            ExaminerRepository examinerRepository,
            InscriptionRepository inscriptionRepository,
            NotificationRepository notificationRepository,
            UserRepository userRepository) {
        this.calendrierService = calendrierService;
        this.dtoMapper = dtoMapper;
        this.candidatRepository = candidatRepository;
        this.sujetRepository = sujetRepository;
        this.examinerRepository = examinerRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<CalendrierDto> listerCalendrier() {
        return calendrierService.listerPourPole();
    }

    @Transactional
    public CalendrierDto modifierCalendrier(Integer id, CalendrierUpdateRequest request) {
        return calendrierService.modifierPourPole(id, request);
    }

    @Transactional(readOnly = true)
    public List<CandidatProfilDto> listerCandidats() {
        List<CandidatProfilDto> resultats = new ArrayList<>();
        for (Candidat candidat : candidatRepository.findAll()) {
            resultats.add(dtoMapper.toDto(candidat));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<SujetDto> listerSujets() {
        List<SujetDto> resultats = new ArrayList<>();
        for (Sujet sujet : sujetRepository.findAll()) {
            var user = userRepository.findById(sujet.getProfesseur().getUserId())
                    .orElseThrow(() -> new IllegalStateException("Compte professeur introuvable."));
            resultats.add(dtoMapper.toDto(sujet, user));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<ResultatDto> listerResultats() {
        List<ResultatDto> resultats = new ArrayList<>();
        for (Examiner examen : examinerRepository.findAll()) {
            if (Boolean.TRUE.equals(examen.getValider())) {
                resultats.add(dtoMapper.toDto(examen));
            }
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<InscriptionResumeDto> listerInscriptions() {
        List<InscriptionResumeDto> resultats = new ArrayList<>();
        for (Inscription inscription : inscriptionRepository.findAll()) {
            resultats.add(dtoMapper.toResumeDto(inscription));
        }
        return resultats;
    }

    @Transactional
    public List<ResultatDto> publierListe(String decision) {
        List<ResultatDto> resultats = new ArrayList<>();
        for (Examiner examen : examinerRepository.findAll()) {
            if (Boolean.TRUE.equals(examen.getValider())
                    && decision.equalsIgnoreCase(examen.getDecision())) {
                examen.setPublier(true);
                examinerRepository.save(examen);
                if (!notificationRepository.existsByCandidat_IdAndCommission_IdAndSujet_IdAndTypeIgnoreCase(
                        examen.getCandidat().getId(),
                        examen.getCommission().getId(),
                        examen.getSujet().getId(),
                        "RESULTAT")) {
                    notificationRepository.save(Notification.builder()
                            .type("RESULTAT")
                            .candidat(examen.getCandidat())
                            .commission(examen.getCommission())
                            .sujet(examen.getSujet())
                            .build());
                }
                resultats.add(dtoMapper.toDto(examen));
            }
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public byte[] genererRapportInscriptions() {
        try {
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, sortie);
            document.open();
            document.add(new Paragraph("Rapport des inscriptions"));
            for (Inscription inscription : inscriptionRepository.findAll()) {
                document.add(new Paragraph(
                        inscription.getCandidat().getUser().getFirstName() + " "
                                + inscription.getCandidat().getUser().getLastName()
                                + " — " + inscription.getSujet().getTitre()
                                + " — dossier déposé le " + inscription.getDateDiposeDossier()
                                + " — validée : " + inscription.getValider()
                ));
            }
            document.close();
            return sortie.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Impossible de générer le rapport d’inscription.", exception);
        }
    }

}
