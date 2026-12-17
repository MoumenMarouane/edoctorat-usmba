package org.example.edoctora.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.candidat.DiplomeDto;
import org.example.edoctora.dto.labo.CommissionRequest;
import org.example.edoctora.dto.labo.InscriptionResumeDto;
import org.example.edoctora.dto.professeur.CandidatResumeDto;
import org.example.edoctora.dto.professeur.CommissionCandidatDto;
import org.example.edoctora.dto.professeur.CommissionDto;
import org.example.edoctora.dto.professeur.CommissionMembreDto;
import org.example.edoctora.dto.professeur.ResultatDto;
import org.example.edoctora.dto.labo.SujetPourProfesseurRequest;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.candidat.Annexe;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Postuler;
import org.example.edoctora.model.professeur.Commission;
import org.example.edoctora.model.professeur.CommissionProfesseurs;
import org.example.edoctora.model.professeur.Examiner;
import org.example.edoctora.model.professeur.FormationDoctorale;
import org.example.edoctora.model.professeur.Inscription;
import org.example.edoctora.model.professeur.Laboratoire;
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
import org.example.edoctora.repository.professeur.ProfesseurRepository;
import org.example.edoctora.repository.professeur.SujetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class LaboService {
    private final CurrentUserService currentUserService;
    private final CalendrierService calendrierService;
    private final DtoMapper dtoMapper;
    private final SujetRepository sujetRepository;
    private final ProfesseurRepository professeurRepository;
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

    public LaboService(
            CurrentUserService currentUserService,
            CalendrierService calendrierService,
            DtoMapper dtoMapper,
            SujetRepository sujetRepository,
            ProfesseurRepository professeurRepository,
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
        this.professeurRepository = professeurRepository;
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
    public List<SujetDto> listerSujetsDuLabo() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        return convertirSujets(sujetRepository.findByProfesseur_LaboIdOrderByIdAsc(laboratoire.getId()));
    }

    @Transactional
    public SujetDto saisirSujetPourProfesseur(SujetPourProfesseurRequest request) {
        calendrierService.verifierOuvert("PROPOSER_SUJET");
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Professeur professeur = professeurRepository.findById(request.getProfesseurId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professeur introuvable."));
        if (!Objects.equals(professeur.getLaboId(), laboratoire.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce professeur n’appartient pas à votre laboratoire.");
        }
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
    public void retirerSujet(Long sujetId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Sujet sujet = sujetRepository.findById(sujetId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sujet introuvable."));
        if (!Objects.equals(sujet.getProfesseur().getLaboId(), laboratoire.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce sujet n’appartient pas à votre laboratoire.");
        }
        if (postulerRepository.existsBySujet_Id(sujetId)
                || examinerRepository.existsBySujet_Id(sujetId)
                || inscriptionRepository.existsBySujet_Id(sujetId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ce sujet est déjà associé à un dossier.");
        }
        sujetRepository.delete(sujet);
    }

    @Transactional(readOnly = true)
    public List<CandidatResumeDto> listerCandidatsDuLabo() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Postuler> postulations =
                postulerRepository.findBySujet_Professeur_LaboIdOrderByIdAsc(laboratoire.getId());
        List<CandidatResumeDto> resultats = new ArrayList<>();
        for (Postuler postulation : postulations) {
            resultats.add(dtoMapper.toDto(postulation));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public CandidatProfilDto consulterCandidat(Long candidatId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Candidat candidat = getCandidatDuLabo(candidatId, laboratoire.getId());
        return dtoMapper.toDto(candidat);
    }

    @Transactional(readOnly = true)
    public List<DiplomeDto> consulterDiplomes(Long candidatId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        getCandidatDuLabo(candidatId, laboratoire.getId());
        List<DiplomeDto> resultats = new ArrayList<>();
        for (var diplome : diplomeRepository.findByCandidat_IdOrderByDateCommissionDesc(candidatId)) {
            resultats.add(dtoMapper.toDto(diplome));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public Path telechargerCv(Long candidatId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Candidat candidat = getCandidatDuLabo(candidatId, laboratoire.getId());
        return fileStorageService.getPath(candidat.getPathCv());
    }

    @Transactional(readOnly = true)
    public Path telechargerAnnexe(Long candidatId, Long diplomeId, Long annexeId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        getCandidatDuLabo(candidatId, laboratoire.getId());
        var diplome = diplomeRepository.findByIdAndCandidat_Id(diplomeId, candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Diplôme introuvable."));
        Annexe annexe = annexeRepository.findByIdAndDiplome_Id(annexeId, diplome.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce jointe introuvable."));
        return fileStorageService.getPath(annexe.getPathFile());
    }

    @Transactional(readOnly = true)
    public List<CommissionDto> listerCommissions() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Commission> commissions =
                commissionRepository.findByLaboratoire_IdOrderByDateCommissionAscHeureAsc(laboratoire.getId());
        List<CommissionDto> resultats = new ArrayList<>();
        for (Commission commission : commissions) {
            resultats.add(convertirCommission(commission));
        }
        return resultats;
    }

    @Transactional
    public CommissionDto creerCommission(CommissionRequest request) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Professeur> professeurs = verifierProfesseursCommission(request.getProfesseurIds(), laboratoire);
        Commission commission = Commission.builder()
                .dateCommission(request.getDateCommission())
                .heure(request.getHeure())
                .lieu(request.getLieu().trim())
                .laboratoire(laboratoire)
                .build();
        commission = commissionRepository.save(commission);
        enregistrerMembres(commission, professeurs);
        return convertirCommission(commission);
    }

    @Transactional
    public CommissionDto modifierCommission(Long commissionId, CommissionRequest request) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Commission commission = commissionRepository.findByIdAndLaboratoire_Id(commissionId, laboratoire.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commission introuvable."));
        List<Professeur> professeurs = verifierProfesseursCommission(request.getProfesseurIds(), laboratoire);
        commission.setDateCommission(request.getDateCommission());
        commission.setHeure(request.getHeure());
        commission.setLieu(request.getLieu().trim());
        commissionRepository.save(commission);
        commissionProfesseursRepository.deleteByCommission_Id(commissionId);
        enregistrerMembres(commission, professeurs);
        return convertirCommission(commission);
    }

    @Transactional
    public void supprimerCommission(Long commissionId) {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        Commission commission = commissionRepository.findByIdAndLaboratoire_Id(commissionId, laboratoire.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commission introuvable."));
        if (!examinerRepository.findByCommission_IdOrderByIdAsc(commissionId).isEmpty()
                || notificationRepository.existsByCommission_Id(commissionId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette commission contient déjà des évaluations ou notifications.");
        }
        commissionProfesseursRepository.deleteByCommission_Id(commissionId);
        commissionRepository.delete(commission);
    }

    @Transactional(readOnly = true)
    public List<ResultatDto> listerResultats() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Examiner> examens = examinerRepository.findBySujet_Professeur_LaboIdOrderByIdAsc(laboratoire.getId());
        List<ResultatDto> resultats = new ArrayList<>();
        for (Examiner examen : examens) {
            if (Boolean.TRUE.equals(examen.getPublier())) {
                resultats.add(dtoMapper.toDto(examen));
            }
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<InscriptionResumeDto> listerInscriptions() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Inscription> inscriptions =
                inscriptionRepository.findBySujet_Professeur_LaboIdOrderByIdAsc(laboratoire.getId());
        List<InscriptionResumeDto> resultats = new ArrayList<>();
        for (Inscription inscription : inscriptions) {
            resultats.add(dtoMapper.toResumeDto(inscription));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public byte[] genererPvGlobal() {
        Laboratoire laboratoire = currentUserService.getLaboDirige();
        List<Commission> commissions =
                commissionRepository.findByLaboratoire_IdOrderByDateCommissionAscHeureAsc(laboratoire.getId());
        try {
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, sortie);
            document.open();
            document.add(new Paragraph("Procès-verbal global du laboratoire"));
            document.add(new Paragraph(laboratoire.getNomLaboratoire()));
            for (Commission commission : commissions) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph(
                        "Commission du " + commission.getDateCommission()
                                + " à " + commission.getHeure() + " — " + commission.getLieu()
                ));
                for (Examiner examen : examinerRepository.findByCommission_IdOrderByIdAsc(commission.getId())) {
                    if (Objects.equals(examen.getSujet().getProfesseur().getLaboId(), laboratoire.getId())) {
                        User user = examen.getCandidat().getUser();
                        document.add(new Paragraph(
                                examen.getSujet().getTitre() + " — "
                                        + user.getFirstName() + " " + user.getLastName()
                                        + " — dossier : " + examen.getNoteDossier()
                                        + " — oral : " + examen.getNoteEntretien()
                                        + " — décision : " + examen.getDecision()
                        ));
                    }
                }
            }
            document.close();
            return sortie.toByteArray();
        } catch (DocumentException exception) {
            throw new IllegalStateException("Impossible de générer le procès-verbal global.", exception);
        }
    }

    private List<Professeur> verifierProfesseursCommission(List<Long> professeurIds, Laboratoire laboratoire) {
        Set<Long> identifiants = new HashSet<>(professeurIds);
        if (identifiants.size() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Une commission doit comprendre au moins trois professeurs distincts.");
        }

        List<Professeur> professeurs = new ArrayList<>();
        boolean externe = false;
        for (Long professeurId : identifiants) {
            Professeur professeur = professeurRepository.findById(professeurId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un professeur de la commission est introuvable."));
            if (!Objects.equals(professeur.getLaboId(), laboratoire.getId())) {
                externe = true;
            }
            professeurs.add(professeur);
        }
        if (!externe) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La commission doit comprendre au moins un professeur externe au laboratoire.");
        }
        return professeurs;
    }

    private void enregistrerMembres(Commission commission, List<Professeur> professeurs) {
        for (Professeur professeur : professeurs) {
            commissionProfesseursRepository.save(CommissionProfesseurs.builder()
                    .commission(commission)
                    .professeur(professeur)
                    .build());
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
            User user = examen.getCandidat().getUser();
            candidats.add(new CommissionCandidatDto(
                    examen.getCandidat().getId(),
                    user.getLastName(),
                    user.getFirstName(),
                    user.getEmail(),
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

    private Candidat getCandidatDuLabo(Long candidatId, Long laboratoireId) {
        Candidat candidat = candidatRepository.findById(candidatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Candidat introuvable."));
        for (Postuler postulation : postulerRepository.findBySujet_Professeur_LaboIdOrderByIdAsc(laboratoireId)) {
            if (postulation.getCandidat().getId().equals(candidatId)) {
                return candidat;
            }
        }
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce candidat n’a pas postulé à un sujet de votre laboratoire.");
    }
}
