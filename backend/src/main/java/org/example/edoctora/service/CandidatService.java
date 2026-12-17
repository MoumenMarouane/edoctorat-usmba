package org.example.edoctora.service;

import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.candidat.CandidatProfilUpdateRequest;
import org.example.edoctora.dto.candidat.AnnexeDto;
import org.example.edoctora.dto.candidat.AnnexeUploadRequest;
import org.example.edoctora.dto.candidat.CandidatFichiersRequest;
import org.example.edoctora.dto.candidat.DiplomeDto;
import org.example.edoctora.dto.candidat.DiplomeRequest;
import org.example.edoctora.dto.candidat.InscriptionDto;
import org.example.edoctora.dto.candidat.NotificationDto;
import org.example.edoctora.dto.candidat.InscriptionRequest;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.candidat.Annexe;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Diplome;
import org.example.edoctora.model.candidat.Notification;
import org.example.edoctora.model.candidat.Pays;
import org.example.edoctora.model.professeur.Examiner;
import org.example.edoctora.model.professeur.Inscription;
import org.example.edoctora.model.professeur.Sujet;
import org.example.edoctora.repository.auth.UserRepository;
import org.example.edoctora.repository.candidat.AnnexeRepository;
import org.example.edoctora.repository.candidat.CandidatRepository;
import org.example.edoctora.repository.candidat.DiplomeRepository;
import org.example.edoctora.repository.candidat.NotificationRepository;
import org.example.edoctora.repository.candidat.PaysRepository;
import org.example.edoctora.repository.professeur.ExaminerRepository;
import org.example.edoctora.repository.professeur.InscriptionRepository;
import org.example.edoctora.repository.professeur.SujetRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CandidatService {
    private final CurrentUserService currentUserService;
    private final CandidatRepository candidatRepository;
    private final PaysRepository paysRepository;
    private final UserRepository userRepository;
    private final DiplomeRepository diplomeRepository;
    private final AnnexeRepository annexeRepository;
    private final NotificationRepository notificationRepository;
    private final InscriptionRepository inscriptionRepository;
    private final ExaminerRepository examinerRepository;
    private final SujetRepository sujetRepository;
    private final FileStorageService fileStorageService;
    private final DtoMapper dtoMapper;

    public CandidatService(
            CurrentUserService currentUserService,
            CandidatRepository candidatRepository,
            PaysRepository paysRepository,
            UserRepository userRepository,
            DiplomeRepository diplomeRepository,
            AnnexeRepository annexeRepository,
            NotificationRepository notificationRepository,
            InscriptionRepository inscriptionRepository,
            ExaminerRepository examinerRepository,
            SujetRepository sujetRepository,
            FileStorageService fileStorageService,
            DtoMapper dtoMapper) {
        this.currentUserService = currentUserService;
        this.candidatRepository = candidatRepository;
        this.paysRepository = paysRepository;
        this.userRepository = userRepository;
        this.diplomeRepository = diplomeRepository;
        this.annexeRepository = annexeRepository;
        this.notificationRepository = notificationRepository;
        this.inscriptionRepository = inscriptionRepository;
        this.examinerRepository = examinerRepository;
        this.sujetRepository = sujetRepository;
        this.fileStorageService = fileStorageService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public CandidatProfilDto getProfil() {
        return dtoMapper.toDto(currentUserService.getCandidat());
    }

    @Transactional
    public CandidatProfilDto modifierProfil(CandidatProfilUpdateRequest request) {
        Candidat candidat = currentUserService.getCandidat();
        Pays pays = paysRepository.findById(request.getPaysId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pays inconnu."));
        User user = candidat.getUser();
        user.setFirstName(request.getPrenom().trim());
        user.setLastName(request.getNom().trim());
        userRepository.save(user);

        candidat.setNomCandidatAr(request.getNomCandidatAr());
        candidat.setPrenomCandidatAr(request.getPrenomCandidatAr());
        candidat.setAdresse(request.getAdresse());
        candidat.setAdresseAr(request.getAdresseAr());
        candidat.setSexe(request.getSexe());
        candidat.setVilleDeNaissance(request.getVilleDeNaissance().trim());
        candidat.setVilleDeNaissanceAr(request.getVilleDeNaissanceAr());
        candidat.setVille(request.getVille().trim());
        candidat.setDateDeNaissance(request.getDateDeNaissance());
        candidat.setTypeDeHandiCape(request.getTypeDeHandiCape());
        candidat.setAcademie(request.getAcademie());
        candidat.setTelCandidat(request.getTelCandidat());
        candidat.setSituationFamiliale(request.getSituationFamiliale());
        candidat.setPays(pays);
        candidat.setFonctionaire(request.getFonctionaire());
        return dtoMapper.toDto(candidatRepository.save(candidat));
    }

    @Transactional(readOnly = true)
    public List<DiplomeDto> listerDiplomes() {
        Candidat candidat = currentUserService.getCandidat();
        List<Diplome> diplomes = diplomeRepository.findByCandidat_IdOrderByDateCommissionDesc(candidat.getId());
        List<DiplomeDto> resultats = new ArrayList<>();
        for (Diplome diplome : diplomes) {
            resultats.add(dtoMapper.toDto(diplome));
        }
        return resultats;
    }

    @Transactional
    public DiplomeDto ajouterDiplome(DiplomeRequest request) {
        Candidat candidat = currentUserService.getCandidat();
        Diplome diplome = new Diplome();
        appliquerDiplome(diplome, request);
        diplome.setCandidat(candidat);
        return dtoMapper.toDto(diplomeRepository.save(diplome));
    }

    @Transactional
    public DiplomeDto modifierDiplome(Long diplomeId, DiplomeRequest request) {
        Candidat candidat = currentUserService.getCandidat();
        Diplome diplome = diplomeRepository.findByIdAndCandidat_Id(diplomeId, candidat.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Diplôme introuvable."));
        appliquerDiplome(diplome, request);
        return dtoMapper.toDto(diplomeRepository.save(diplome));
    }

    @Transactional(readOnly = true)
    public List<AnnexeDto> listerAnnexes(Long diplomeId) {
        getDiplomeDuCandidat(diplomeId);
        List<Annexe> annexes = annexeRepository.findByDiplome_Id(diplomeId);
        List<AnnexeDto> resultats = new ArrayList<>();
        for (Annexe annexe : annexes) {
            resultats.add(dtoMapper.toDto(annexe));
        }
        return resultats;
    }

    @Transactional
    public AnnexeDto ajouterAnnexe(Long diplomeId, AnnexeUploadRequest request) {
        Diplome diplome = getDiplomeDuCandidat(diplomeId);
        MultipartFile fichier = request.getFichier();
        String path = fileStorageService.store(fichier);
        Annexe annexe = Annexe.builder()
                .typeAnnexe(request.getTypeAnnexe().trim())
                .titre(request.getTitre().trim())
                .pathFile(path)
                .diplome(diplome)
                .build();
        return dtoMapper.toDto(annexeRepository.save(annexe));
    }

    @Transactional
    public CandidatProfilDto enregistrerFichiers(CandidatFichiersRequest request) {
        Candidat candidat = currentUserService.getCandidat();
        if (isEmpty(request.getCv()) && isEmpty(request.getPhoto())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sélectionnez un CV ou une photo.");
        }
        if (!isEmpty(request.getCv())) {
            candidat.setPathCv(fileStorageService.store(request.getCv()));
        }
        if (!isEmpty(request.getPhoto())) {
            candidat.setPathPhoto(fileStorageService.store(request.getPhoto()));
        }
        return dtoMapper.toDto(candidatRepository.save(candidat));
    }

    @Transactional(readOnly = true)
    public Path getCvCandidat() {
        return fileStorageService.getPath(currentUserService.getCandidat().getPathCv());
    }

    @Transactional(readOnly = true)
    public Path getPhotoCandidat() {
        return fileStorageService.getPath(currentUserService.getCandidat().getPathPhoto());
    }

    @Transactional(readOnly = true)
    public Path getFichierAnnexe(Long diplomeId, Long annexeId) {
        getDiplomeDuCandidat(diplomeId);
        Annexe annexe = annexeRepository.findByIdAndDiplome_Id(annexeId, diplomeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pièce jointe introuvable."));
        return fileStorageService.getPath(annexe.getPathFile());
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listerNotifications() {
        Candidat candidat = currentUserService.getCandidat();
        List<Notification> notifications =
                notificationRepository.findByCandidat_IdOrderByIdDesc(candidat.getId());
        List<NotificationDto> resultats = new ArrayList<>();
        for (Notification notification : notifications) {
            resultats.add(dtoMapper.toDto(notification));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<InscriptionDto> listerInscriptions() {
        Candidat candidat = currentUserService.getCandidat();
        List<Inscription> inscriptions =
                inscriptionRepository.findByCandidat_IdOrderByDateDiposeDossierDesc(candidat.getId());
        List<InscriptionDto> resultats = new ArrayList<>();
        for (Inscription inscription : inscriptions) {
            resultats.add(dtoMapper.toDto(inscription));
        }
        return resultats;
    }

    @Transactional
    public InscriptionDto inscrireDansUnSujet(InscriptionRequest request) {
        Candidat candidat = currentUserService.getCandidat();
        if (inscriptionRepository.existsByCandidat_Id(candidat.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Une seule inscription est autorisée.");
        }

        Sujet sujet = sujetRepository.findById(request.getSujetId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sujet introuvable."));
        List<Examiner> resultatsPublies =
                examinerRepository.findByCandidat_IdAndPublierTrueOrderByIdAsc(candidat.getId());
        Examiner admission = null;
        for (Examiner resultat : resultatsPublies) {
            if (resultat.getSujet().getId().equals(sujet.getId())
                    && "LP".equalsIgnoreCase(resultat.getDecision())
                    && Boolean.TRUE.equals(resultat.getValider())) {
                admission = resultat;
                break;
            }
        }
        if (admission == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce sujet n’est pas publié en liste principale pour votre compte.");
        }

        Inscription inscription = Inscription.builder()
                .dateDiposeDossier(java.time.LocalDate.now())
                .valider(false)
                .candidat(candidat)
                .sujet(sujet)
                .build();
        Inscription enregistree = inscriptionRepository.save(inscription);

        Set<Long> sujetsDeplaces = new HashSet<>();
        for (Examiner resultat : resultatsPublies) {
            if (!resultat.getSujet().getId().equals(sujet.getId())
                    && "LP".equalsIgnoreCase(resultat.getDecision())) {
                resultat.setDecision("LA");
                examinerRepository.save(resultat);
                if (sujetsDeplaces.add(resultat.getSujet().getId())) {
                    notificationRepository.save(Notification.builder()
                            .type("RESULTAT")
                            .candidat(candidat)
                            .commission(resultat.getCommission())
                            .sujet(resultat.getSujet())
                            .build());
                }
            }
        }
        return dtoMapper.toDto(enregistree);
    }

    private Diplome getDiplomeDuCandidat(Long diplomeId) {
        Candidat candidat = currentUserService.getCandidat();
        return diplomeRepository.findByIdAndCandidat_Id(diplomeId, candidat.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Diplôme introuvable."));
    }

    private void appliquerDiplome(Diplome diplome, DiplomeRequest request) {
        diplome.setIntitule(request.getIntitule().trim());
        diplome.setType(request.getType());
        diplome.setDateCommission(request.getDateCommission());
        diplome.setMention(request.getMention().trim());
        diplome.setPays(request.getPays().trim());
        diplome.setEtablissement(request.getEtablissement().trim());
        diplome.setSpecialite(request.getSpecialite());
        diplome.setVille(request.getVille().trim());
        diplome.setProvince(request.getProvince().trim());
        diplome.setMoyenGenerale(request.getMoyenGenerale());
    }

    private boolean isEmpty(MultipartFile file) {
        return file == null || file.isEmpty();
    }
}
