package org.example.edoctora.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.candidat.DiplomeDto;
import org.example.edoctora.dto.professeur.CandidatResumeDto;
import org.example.edoctora.dto.professeur.CommissionCandidatDto;
import org.example.edoctora.dto.professeur.CommissionDto;
import org.example.edoctora.dto.professeur.CommissionMembreDto;
import org.example.edoctora.dto.professeur.EvaluationRequest;
import org.example.edoctora.dto.professeur.InscriptionProfesseurDto;
import org.example.edoctora.dto.professeur.ResultatDto;
import org.example.edoctora.dto.professeur.SujetRequest;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.candidat.Annexe;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Notification;
import org.example.edoctora.model.candidat.Postuler;
import org.example.edoctora.model.professeur.Commission;
import org.example.edoctora.model.professeur.CommissionProfesseurs;
import org.example.edoctora.model.professeur.Examiner;
import org.example.edoctora.model.professeur.FormationDoctorale;
import org.example.edoctora.model.professeur.Inscription;
import org.example.edoctora.model.professeur.Professeur;
import org.example.edoctora.model.professeur.Sujet;
import org.example.edoctora.repository.auth.UserRepository;
import org.example.edoctora.repository.candidat.AnnexeRepository;
import org.example.edoctora.repository.candidat.CandidatRepository;
import org.example.edoctora.repository.candidat.DiplomeRepository;
import org.example.edoctora.repository.candidat.NotificationRepository;
import org.example.edoctora.repository.candidat.PostulerRepository;
import org.example.edoctora.repository.professeur.CommissionProfesseursRepository;
import org.example.edoctora.repository.professeur.CommissionRepository;
import org.example.edoctora.repository.professeur.ExaminerRepository;
import org.example.edoctora.repository.professeur.FormationDoctoraleRepository;
import org.example.edoctora.repository.professeur.InscriptionRepository;
import org.example.edoctora.repository.professeur.SujetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProfesseurService {
    private final CurrentUserService currentUserService;
    private final CalendrierService calendrierService;
    private final DtoMapper dtoMapper;
    private final SujetRepository sujetRepository;
    private final FormationDoctoraleRepository formationRepository;
    private final PostulerRepository postulerRepository;
    private final CandidatRepository candidatRepository;
    private final DiplomeRepository diplomeRepository;
    private final AnnexeRepository annexeRepository;
    private final CommissionRepository commissionRepository;
    private final CommissionProfesseursRepository commissionProfesseursRepository;
    private final ExaminerRepository examinerRepository;
    private final InscriptionRepository inscriptionRepository;
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public ProfesseurService(
            CurrentUserService currentUserService,
            CalendrierService calendrierService,
            DtoMapper dtoMapper,
            SujetRepository sujetRepository,
            FormationDoctoraleRepository formationRepository,
            PostulerRepository postulerRepository,
            CandidatRepository candidatRepository,
            DiplomeRepository diplomeRepository,
            AnnexeRepository annexeRepository,
            CommissionRepository commissionRepository,
            CommissionProfesseursRepository commissionProfesseursRepository,
            ExaminerRepository examinerRepository,
            InscriptionRepository inscriptionRepository,
            NotificationRepository notificationRepository,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.currentUserService = currentUserService;
        this.calendrierService = calendrierService;
        this.dtoMapper = dtoMapper;
        this.sujetRepository = sujetRepository;
        this.formationRepository = formationRepository;
        this.postulerRepository = postulerRepository;
        this.candidatRepository = candidatRepository;
        this.diplomeRepository = diplomeRepository;
        this.annexeRepository = annexeRepository;
        this.commissionRepository = commissionRepository;
        this.commissionProfesseursRepository = commissionProfesseursRepository;
        this.examinerRepository = examinerRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional(readOnly = true)
    public List<SujetDto> listerMesSujets() {
        Professeur professeur = currentUserService.getProfesseur();
        return convertirSujets(sujetRepository.findByProfesseur_IdOrderByIdAsc(professeur.getId()));
    }

    @Transactional
    public SujetDto proposerSujet(SujetRequest request) {
        calendrierService.verifierOuvert("PROPOSER_SUJET");
        Professeur professeur = currentUserService.getProfesseur();
        FormationDoctorale formation = formationRepository.findById(request.getFormationDoctoraleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formation doctorale inconnue."));
        Sujet sujet = Sujet.builder()
                .titre(request.getTitre().trim())
                .description(request.getDescription().trim())
                .formationDoctorale(formation)
                .professeur(professeur)
                .publier(false)
                .build();
        return convertirSujet(sujetRepository.save(sujet));
    }

    @Transactional
    public SujetDto modifierSujet(Long sujetId, SujetRequest request) {
        calendrierService.verifierOuvert("PROPOSER_SUJET");
        Professeur professeur = currentUserService.getProfesseur();
        Sujet sujet = sujetRepository.findByIdAndProfesseur_Id(sujetId, professeur.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sujet introuvable."));
        FormationDoctorale formation = formationRepository.findById(request.getFormationDoctoraleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Formation doctorale inconnue."));
        sujet.setTitre(request.getTitre().trim());
        sujet.setDescription(request.getDescription().trim());
        sujet.setFormationDoctorale(formation);
        return convertirSujet(sujetRepository.save(sujet));
    }

    @Transactional
    public void supprimerSujet(Long sujetId) {
        calendrierService.verifierOuvert("PROPOSER_SUJET");
        Professeur professeur = currentUserService.getProfesseur();
        Sujet sujet = sujetRepository.findByIdAndProfesseur_Id(sujetId, professeur.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sujet introuvable."));
        if (postulerRepository.existsBySujet_Id(sujetId)
                || examinerRepository.existsBySujet_Id(sujetId)
                || inscriptionRepository.existsBySujet_Id(sujetId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce sujet est déjà associé à un dossier.");
        }
        sujetRepository.delete(sujet);
    }

    @Transactional(readOnly = true)
    public List<CandidatResumeDto> listerMesCandidats() {
        Professeur professeur = currentUserService.getProfesseur();
        List<Postuler> postulations = postulerRepository.findBySujet_Professeur_IdOrderByIdAsc(professeur.getId());
        List<CandidatResumeDto> resultats = new ArrayList<>();
        for (Postuler postulation : postulations) {
            resultats.add(resumeCandidat(postulation.getCandidat(), postulation.getSujet()));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public CandidatProfilDto consulterCandidat(Long candidatId) {
        Professeur professeur = currentUserService.getProfesseur();
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable."));
        verifierAccesCandidat(professeur, candidat);
        return dtoMapper.toDto(candidat);
    }

    @Transactional(readOnly = true)
    public List<DiplomeDto> consulterDiplomes(Long candidatId) {
        Professeur professeur = currentUserService.getProfesseur();
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable."));
        verifierAccesCandidat(professeur, candidat);
        List<DiplomeDto> resultats = new ArrayList<>();
        for (var diplome : diplomeRepository.findByCandidat_IdOrderByDateCommissionDesc(candidatId)) {
            resultats.add(dtoMapper.toDto(diplome));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public Path telechargerCvCandidat(Long candidatId) {
        Professeur professeur = currentUserService.getProfesseur();
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable."));
        verifierAccesCandidat(professeur, candidat);
        return fileStorageService.getPath(candidat.getPathCv());
    }

    @Transactional(readOnly = true)
    public Path telechargerAnnexe(Long candidatId, Long diplomeId, Long annexeId) {
        Professeur professeur = currentUserService.getProfesseur();
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable."));
        verifierAccesCandidat(professeur, candidat);
        var diplome = diplomeRepository.findByIdAndCandidat_Id(diplomeId, candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Diplôme introuvable."));
        Annexe annexe = annexeRepository.findByIdAndDiplome_Id(annexeId, diplome.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce jointe introuvable."));
        return fileStorageService.getPath(annexe.getPathFile());
    }

    @Transactional(readOnly = true)
    public List<CommissionDto> listerMesCommissions() {
        Professeur professeur = currentUserService.getProfesseur();
        List<CommissionProfesseurs> memberships =
                commissionProfesseursRepository.findByProfesseur_IdOrderByCommission_DateCommissionAsc(professeur.getId());
        Map<Long, CommissionDto> resultats = new LinkedHashMap<>();
        for (CommissionProfesseurs membership : memberships) {
            Commission commission = membership.getCommission();
            resultats.putIfAbsent(commission.getId(), convertirCommission(commission));
        }
        return new ArrayList<>(resultats.values());
    }

    @Transactional
    public ResultatDto noterCandidat(Long commissionId, Long candidatId, EvaluationRequest request) {
        Professeur professeur = currentUserService.getProfesseur();
        if (!commissionProfesseursRepository.existsByCommission_IdAndProfesseur_Id(commissionId, professeur.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Seul un membre de la commission peut noter.");
        }
        Examiner examen = examinerRepository
                .findFirstByCommission_IdAndSujet_IdAndCandidat_Id(commissionId, request.getSujetId(), candidatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Affectation du candidat à ce sujet et à cette commission introuvable."
                ));
        String decisionPrecedente = examen.getDecision();
        examen.setNoteDossier(request.getNoteDossier());
        examen.setNoteEntretien(request.getNoteEntretien());
        examen.setDecision(request.getDecision());
        examen.setValider(true);
        examen.setPublier(false);
        examinerRepository.save(examen);

        if (!request.getDecision().equalsIgnoreCase(decisionPrecedente)
                || !notificationRepository.existsByCandidat_IdAndCommission_IdAndSujet_IdAndTypeIgnoreCase(
                        candidatId, commissionId, request.getSujetId(), "RESULTAT")) {
            notificationRepository.save(Notification.builder()
                    .type("RESULTAT")
                    .candidat(examen.getCandidat())
                    .commission(examen.getCommission())
                    .sujet(examen.getSujet())
                    .build());
        }
        return resultatDto(examen);
    }

    @Transactional(readOnly = true)
    public List<InscriptionProfesseurDto> listerInscriptions() {
        Professeur professeur = currentUserService.getProfesseur();
        List<Inscription> inscriptions = inscriptionRepository.findBySujet_Professeur_IdOrderByIdAsc(professeur.getId());
        List<InscriptionProfesseurDto> resultats = new ArrayList<>();
        for (Inscription inscription : inscriptions) {
            resultats.add(new InscriptionProfesseurDto(
                    inscription.getId(),
                    inscription.getCandidat().getId(),
                    inscription.getCandidat().getUser().getLastName(),
                    inscription.getCandidat().getUser().getFirstName(),
                    inscription.getSujet().getId(),
                    inscription.getSujet().getTitre(),
                    inscription.getValider()
            ));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<ResultatDto> listerResultats() {
        Professeur professeur = currentUserService.getProfesseur();
        List<Examiner> examens = examinerRepository.findBySujet_Professeur_IdOrderByIdAsc(professeur.getId());
        List<ResultatDto> resultats = new ArrayList<>();
        for (Examiner examen : examens) {
            if (Boolean.TRUE.equals(examen.getPublier()) && "LP".equalsIgnoreCase(examen.getDecision())) {
                resultats.add(resultatDto(examen));
            }
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public byte[] genererPv(Long sujetId) {
        Professeur professeur = currentUserService.getProfesseur();
        Sujet sujet = sujetRepository.findByIdAndProfesseur_Id(sujetId, professeur.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sujet introuvable."));
        User user = userRepository.findById(professeur.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Compte professeur introuvable."));
        List<Examiner> examens = examinerRepository.findBySujet_IdOrderByIdAsc(sujetId);

        try {
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, sortie);
            document.open();
            document.add(new Paragraph("Procès-verbal de sélection"));
            document.add(new Paragraph("Professeur : " + user.getFirstName() + " " + user.getLastName()));
            document.add(new Paragraph("Sujet : " + sujet.getTitre()));
            document.add(new Paragraph(sujet.getDescription() == null ? "" : sujet.getDescription()));
            document.add(new Paragraph(" "));
            for (Examiner examen : examens) {
                User candidatUser = examen.getCandidat().getUser();
                document.add(new Paragraph(
                        candidatUser.getFirstName() + " " + candidatUser.getLastName()
                                + " — dossier : " + examen.getNoteDossier()
                                + " — oral : " + examen.getNoteEntretien()
                                + " — décision : " + examen.getDecision()
                ));
            }
            document.close();
            return sortie.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Impossible de générer le procès-verbal.", exception);
        }
    }

    private List<SujetDto> convertirSujets(List<Sujet> sujets) {
        List<SujetDto> resultats = new ArrayList<>();
        for (Sujet sujet : sujets) {
            resultats.add(convertirSujet(sujet));
        }
        return resultats;
    }

    private SujetDto convertirSujet(Sujet sujet) {
        User user = userRepository.findById(sujet.getProfesseur().getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Compte professeur introuvable."));
        return dtoMapper.toDto(sujet, user);
    }

    private CommissionDto convertirCommission(Commission commission) {
        List<CommissionMembreDto> membres = new ArrayList<>();
        for (CommissionProfesseurs membre : commissionProfesseursRepository.findByCommission_IdOrderByIdAsc(commission.getId())) {
            Professeur professeur = membre.getProfesseur();
            User user = userRepository.findById(professeur.getUserId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Compte professeur introuvable."));
            membres.add(new CommissionMembreDto(professeur.getId(), user.getLastName(), user.getFirstName()));
        }

        List<SujetDto> sujets = new ArrayList<>();
        List<CommissionCandidatDto> candidats = new ArrayList<>();
        Map<Long, Sujet> sujetsUniques = new LinkedHashMap<>();
        for (Examiner examen : examinerRepository.findByCommission_IdOrderByIdAsc(commission.getId())) {
            Sujet sujet = examen.getSujet();
            sujetsUniques.putIfAbsent(sujet.getId(), sujet);
            User candidatUser = examen.getCandidat().getUser();
            candidats.add(new CommissionCandidatDto(
                    examen.getCandidat().getId(),
                    candidatUser.getLastName(),
                    candidatUser.getFirstName(),
                    candidatUser.getEmail(),
                    sujet.getId(),
                    sujet.getTitre(),
                    examen.getNoteDossier(),
                    examen.getNoteEntretien(),
                    examen.getDecision()
            ));
        }
        for (Sujet sujet : sujetsUniques.values()) {
            sujets.add(convertirSujet(sujet));
        }

        return new CommissionDto(
                commission.getId(),
                commission.getDateCommission(),
                commission.getHeure(),
                commission.getLieu(),
                commission.getLaboratoire().getId(),
                commission.getLaboratoire().getNomLaboratoire(),
                membres,
                sujets,
                candidats
        );
    }

    private CandidatResumeDto resumeCandidat(Candidat candidat, Sujet sujet) {
        User user = candidat.getUser();
        return new CandidatResumeDto(
                candidat.getId(),
                user.getLastName(),
                user.getFirstName(),
                user.getEmail(),
                sujet.getId(),
                sujet.getTitre()
        );
    }

    private ResultatDto resultatDto(Examiner examen) {
        User user = examen.getCandidat().getUser();
        return new ResultatDto(
                examen.getCandidat().getId(),
                user.getLastName(),
                user.getFirstName(),
                examen.getSujet().getId(),
                examen.getSujet().getTitre(),
                examen.getNoteDossier(),
                examen.getNoteEntretien(),
                examen.getDecision()
        );
    }

    private void verifierAccesCandidat(Professeur professeur, Candidat candidat) {
        for (Postuler postulation : postulerRepository.findBySujet_Professeur_IdOrderByIdAsc(professeur.getId())) {
            if (postulation.getCandidat().getId().equals(candidat.getId())) {
                return;
            }
        }
        List<CommissionProfesseurs> commissions =
                commissionProfesseursRepository.findByProfesseur_IdOrderByCommission_DateCommissionAsc(professeur.getId());
        for (CommissionProfesseurs membre : commissions) {
            for (Examiner examen : examinerRepository.findByCommission_IdOrderByIdAsc(membre.getCommission().getId())) {
                if (examen.getCandidat().getId().equals(candidat.getId())) {
                    return;
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce candidat n’est pas dans vos sujets ou commissions.");
    }

}
