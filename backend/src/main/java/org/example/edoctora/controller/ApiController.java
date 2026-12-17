package org.example.edoctora.controller;

import jakarta.validation.Valid;
import org.example.edoctora.dto.auth.GoogleTokenRequest;
import org.example.edoctora.dto.auth.LoginRequest;
import org.example.edoctora.dto.auth.RefreshRequest;
import org.example.edoctora.dto.auth.SessionDto;
import org.example.edoctora.dto.auth.UserInfoDto;
import org.example.edoctora.dto.candidat.AnnexeDto;
import org.example.edoctora.dto.candidat.AnnexeUploadRequest;
import org.example.edoctora.dto.candidat.CandidatFichiersRequest;
import org.example.edoctora.dto.candidat.CandidatInscriptionRequest;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.candidat.CandidatProfilUpdateRequest;
import org.example.edoctora.dto.candidat.DiplomeDto;
import org.example.edoctora.dto.candidat.DiplomeRequest;
import org.example.edoctora.dto.candidat.InscriptionDto;
import org.example.edoctora.dto.candidat.InscriptionRequest;
import org.example.edoctora.dto.candidat.NotificationDto;
import org.example.edoctora.dto.labo.CommissionRequest;
import org.example.edoctora.dto.labo.InscriptionResumeDto;
import org.example.edoctora.dto.labo.SujetPourProfesseurRequest;
import org.example.edoctora.dto.professeur.CandidatResumeDto;
import org.example.edoctora.dto.professeur.CommissionDto;
import org.example.edoctora.dto.professeur.EvaluationRequest;
import org.example.edoctora.dto.professeur.InscriptionProfesseurDto;
import org.example.edoctora.dto.professeur.ResultatDto;
import org.example.edoctora.dto.professeur.SujetRequest;
import org.example.edoctora.dto.pole.CalendrierDto;
import org.example.edoctora.dto.pole.CalendrierUpdateRequest;
import org.example.edoctora.dto.publicapi.EtablissementDto;
import org.example.edoctora.dto.publicapi.FormationDoctoraleDto;
import org.example.edoctora.dto.publicapi.LaboratoireDto;
import org.example.edoctora.dto.publicapi.PageDto;
import org.example.edoctora.dto.publicapi.PaysDto;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.service.AuthService;
import org.example.edoctora.service.CalendrierService;
import org.example.edoctora.service.CatalogueService;
import org.example.edoctora.service.CandidatService;
import org.example.edoctora.service.PoleService;
import org.example.edoctora.service.ProfesseurService;
import org.example.edoctora.service.LaboService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {
    private final AuthService authService;
    private final CandidatService candidatService;
    private final CalendrierService calendrierService;
    private final CatalogueService catalogueService;
    private final PoleService poleService;
    private final ProfesseurService professeurService;
    private final LaboService laboService;

    public ApiController(
            AuthService authService,
            CandidatService candidatService,
            CalendrierService calendrierService,
            CatalogueService catalogueService,
            PoleService poleService,
            ProfesseurService professeurService,
            LaboService laboService) {
        this.authService = authService;
        this.candidatService = candidatService;
        this.calendrierService = calendrierService;
        this.catalogueService = catalogueService;
        this.poleService = poleService;
        this.professeurService = professeurService;
        this.laboService = laboService;
    }

    @PostMapping("/public/auth/candidat")
    @ResponseStatus(HttpStatus.CREATED)
    public CandidatProfilDto inscrireCandidat(@Valid @RequestBody CandidatInscriptionRequest request) {
        return authService.inscrireCandidat(request);
    }

    @PostMapping("/public/auth/candidat/login")
    public SessionDto connecterCandidat(@Valid @RequestBody LoginRequest request) {
        return authService.connecterCandidat(request);
    }

    @PostMapping("/public/auth/google")
    public SessionDto connecterGoogle(@Valid @RequestBody GoogleTokenRequest request) {
        return authService.connecterGoogle(request);
    }

    @PostMapping("/token/refresh/")
    public SessionDto renouvelerSession(@Valid @RequestBody RefreshRequest request) {
        return authService.renouveler(request.getRefresh());
    }

    @GetMapping({"/get-user-info", "/get-user-info/"})
    public UserInfoDto getUserInfo() {
        return authService.getUserInfo();
    }

    @GetMapping("/candidat/profil")
    public CandidatProfilDto getProfilCandidat() {
        return candidatService.getProfil();
    }

    @PutMapping("/candidat/profil")
    public CandidatProfilDto modifierProfilCandidat(
            @Valid @RequestBody CandidatProfilUpdateRequest request) {
        return candidatService.modifierProfil(request);
    }

    @PutMapping(path = "/candidat/profil/fichiers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public CandidatProfilDto enregistrerFichiersCandidat(
            @ModelAttribute CandidatFichiersRequest request) {
        return candidatService.enregistrerFichiers(request);
    }

    @GetMapping("/candidat/diplomes")
    public List<DiplomeDto> listerDiplomes() {
        return candidatService.listerDiplomes();
    }

    @PostMapping("/candidat/diplomes")
    @ResponseStatus(HttpStatus.CREATED)
    public DiplomeDto ajouterDiplome(@Valid @RequestBody DiplomeRequest request) {
        return candidatService.ajouterDiplome(request);
    }

    @PutMapping("/candidat/diplomes/{diplomeId}")
    public DiplomeDto modifierDiplome(
            @PathVariable Long diplomeId,
            @Valid @RequestBody DiplomeRequest request) {
        return candidatService.modifierDiplome(diplomeId, request);
    }

    @GetMapping("/candidat/diplomes/{diplomeId}/annexes")
    public List<AnnexeDto> listerAnnexes(@PathVariable Long diplomeId) {
        return candidatService.listerAnnexes(diplomeId);
    }

    @PostMapping(path = "/candidat/diplomes/{diplomeId}/annexes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AnnexeDto ajouterAnnexe(
            @PathVariable Long diplomeId,
            @Valid @ModelAttribute AnnexeUploadRequest request) {
        return candidatService.ajouterAnnexe(diplomeId, request);
    }

    @GetMapping("/candidat/profil/cv")
    public ResponseEntity<Resource> telechargerCvCandidat() {
        return fichierEnTelechargement(candidatService.getCvCandidat());
    }

    @GetMapping("/candidat/profil/photo")
    public ResponseEntity<Resource> telechargerPhotoCandidat() {
        return fichierEnTelechargement(candidatService.getPhotoCandidat());
    }

    @GetMapping("/candidat/diplomes/{diplomeId}/annexes/{annexeId}/fichier")
    public ResponseEntity<Resource> telechargerAnnexe(
            @PathVariable Long diplomeId,
            @PathVariable Long annexeId) {
        return fichierEnTelechargement(candidatService.getFichierAnnexe(diplomeId, annexeId));
    }

    @GetMapping("/candidat/notifications")
    public List<NotificationDto> listerNotificationsCandidat() {
        return candidatService.listerNotifications();
    }

    @GetMapping("/candidat/inscriptions")
    public List<InscriptionDto> listerInscriptionsCandidat() {
        return candidatService.listerInscriptions();
    }

    @PostMapping("/candidat/inscriptions")
    @ResponseStatus(HttpStatus.CREATED)
    public InscriptionDto inscrireCandidat(@Valid @RequestBody InscriptionRequest request) {
        return candidatService.inscrireDansUnSujet(request);
    }

    @GetMapping("/public/pays")
    public List<PaysDto> listerPays() {
        return authService.listerPays();
    }

    @GetMapping("/public/calendrier")
    public List<CalendrierDto> listerCalendrierPublic() {
        return calendrierService.listerPublic();
    }

    @GetMapping("/public/etablissements")
    public List<EtablissementDto> listerEtablissements() {
        return catalogueService.listerEtablissements();
    }

    @GetMapping("/public/etablissements/{etablissementId}/laboratoires")
    public List<LaboratoireDto> listerLaboratoires(@PathVariable String etablissementId) {
        return catalogueService.listerLaboratoires(etablissementId);
    }

    @GetMapping("/public/laboratoires")
    public List<LaboratoireDto> listerTousLesLaboratoires() {
        return catalogueService.listerTousLesLaboratoires();
    }

    @GetMapping("/public/formations")
    public List<FormationDoctoraleDto> listerFormations() {
        return catalogueService.listerFormations();
    }

    @GetMapping("/public/sujets")
    public PageDto<SujetDto> rechercherSujets(
            @org.springframework.web.bind.annotation.RequestParam(required = false) Long laboratoireId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Long professeurId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String motCle,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int taille) {
        return catalogueService.rechercherSujets(laboratoireId, professeurId, motCle, page, taille);
    }

    @GetMapping("/public/laboratoires/{laboratoireId}/sujets")
    public PageDto<SujetDto> listerSujetsLaboratoire(
            @PathVariable Long laboratoireId,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "0") int page,
            @org.springframework.web.bind.annotation.RequestParam(defaultValue = "20") int taille) {
        return catalogueService.rechercherSujets(laboratoireId, null, null, page, taille);
    }

    @GetMapping("/pole/calendrier")
    public List<CalendrierDto> listerCalendrierPole() {
        return poleService.listerCalendrier();
    }

    @PutMapping("/pole/calendrier/{id}")
    public CalendrierDto modifierCalendrierPole(
            @PathVariable Integer id,
            @Valid @RequestBody CalendrierUpdateRequest request) {
        return poleService.modifierCalendrier(id, request);
    }

    @GetMapping("/pole/candidats")
    public List<CandidatProfilDto> listerCandidatsPole() {
        return poleService.listerCandidats();
    }

    @GetMapping("/pole/sujets")
    public List<SujetDto> listerSujetsPole() {
        return poleService.listerSujets();
    }

    @GetMapping("/pole/resultats")
    public List<ResultatDto> listerResultatsPole() {
        return poleService.listerResultats();
    }

    @PostMapping("/pole/resultats/lp/publication")
    public List<ResultatDto> publierListePrincipale() {
        return poleService.publierListe("LP");
    }

    @PostMapping("/pole/resultats/la/publication")
    public List<ResultatDto> publierListeAttente() {
        return poleService.publierListe("LA");
    }

    @GetMapping("/pole/inscriptions")
    public List<InscriptionResumeDto> listerInscriptionsPole() {
        return poleService.listerInscriptions();
    }

    @GetMapping("/pole/rapport-inscriptions")
    public ResponseEntity<byte[]> telechargerRapportInscriptionsPole() {
        byte[] pdf = poleService.genererRapportInscriptions();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition",
                        ContentDisposition.attachment().filename("rapport-inscriptions.pdf").build().toString())
                .body(pdf);
    }

    @GetMapping("/professeur/sujets")
    public List<SujetDto> listerSujetsProfesseur() {
        return professeurService.listerMesSujets();
    }

    @PostMapping("/professeur/sujets")
    @ResponseStatus(HttpStatus.CREATED)
    public SujetDto proposerSujet(@Valid @RequestBody SujetRequest request) {
        return professeurService.proposerSujet(request);
    }

    @PutMapping("/professeur/sujets/{sujetId}")
    public SujetDto modifierSujet(
            @PathVariable Long sujetId,
            @Valid @RequestBody SujetRequest request) {
        return professeurService.modifierSujet(sujetId, request);
    }

    @DeleteMapping("/professeur/sujets/{sujetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerSujet(@PathVariable Long sujetId) {
        professeurService.supprimerSujet(sujetId);
    }

    @GetMapping("/professeur/candidats")
    public List<CandidatResumeDto> listerCandidatsProfesseur() {
        return professeurService.listerMesCandidats();
    }

    @GetMapping("/professeur/candidats/{candidatId}")
    public CandidatProfilDto consulterCandidat(
            @PathVariable Long candidatId) {
        return professeurService.consulterCandidat(candidatId);
    }

    @GetMapping("/professeur/candidats/{candidatId}/diplomes")
    public List<DiplomeDto> consulterDiplomesCandidat(@PathVariable Long candidatId) {
        return professeurService.consulterDiplomes(candidatId);
    }

    @GetMapping("/professeur/candidats/{candidatId}/cv")
    public ResponseEntity<Resource> telechargerCvCandidat(@PathVariable Long candidatId) {
        return fichierEnTelechargement(professeurService.telechargerCvCandidat(candidatId));
    }

    @GetMapping("/professeur/candidats/{candidatId}/diplomes/{diplomeId}/annexes/{annexeId}/fichier")
    public ResponseEntity<Resource> telechargerAnnexeCandidat(
            @PathVariable Long candidatId,
            @PathVariable Long diplomeId,
            @PathVariable Long annexeId) {
        return fichierEnTelechargement(
                professeurService.telechargerAnnexe(candidatId, diplomeId, annexeId));
    }

    @GetMapping("/professeur/commissions")
    public List<CommissionDto> listerCommissionsProfesseur() {
        return professeurService.listerMesCommissions();
    }

    @PutMapping("/professeur/commissions/{commissionId}/candidats/{candidatId}/evaluation")
    public ResultatDto noterCandidat(
            @PathVariable Long commissionId,
            @PathVariable Long candidatId,
            @Valid @RequestBody EvaluationRequest request) {
        return professeurService.noterCandidat(commissionId, candidatId, request);
    }

    @GetMapping("/professeur/sujets/{sujetId}/pv")
    public ResponseEntity<byte[]> telechargerPvProfesseur(@PathVariable Long sujetId) {
        byte[] pdf = professeurService.genererPv(sujetId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition",
                        ContentDisposition.attachment().filename("pv-sujet-" + sujetId + ".pdf").build().toString())
                .body(pdf);
    }

    @GetMapping("/professeur/inscriptions")
    public List<InscriptionProfesseurDto> listerInscriptionsProfesseur() {
        return professeurService.listerInscriptions();
    }

    @GetMapping("/professeur/resultats")
    public List<ResultatDto> listerResultatsProfesseur() {
        return professeurService.listerResultats();
    }

    @GetMapping("/labo/sujets")
    public List<SujetDto> listerSujetsDuLabo() {
        return laboService.listerSujetsDuLabo();
    }

    @PostMapping("/labo/sujets")
    @ResponseStatus(HttpStatus.CREATED)
    public SujetDto saisirSujetPourProfesseur(@Valid @RequestBody SujetPourProfesseurRequest request) {
        return laboService.saisirSujetPourProfesseur(request);
    }

    @DeleteMapping("/labo/sujets/{sujetId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void retirerSujetDuLabo(@PathVariable Long sujetId) {
        laboService.retirerSujet(sujetId);
    }

    @GetMapping("/labo/candidats")
    public List<CandidatResumeDto> listerCandidatsDuLabo() {
        return laboService.listerCandidatsDuLabo();
    }

    @GetMapping("/labo/candidats/{candidatId}")
    public CandidatProfilDto consulterCandidatDuLabo(@PathVariable Long candidatId) {
        return laboService.consulterCandidat(candidatId);
    }

    @GetMapping("/labo/candidats/{candidatId}/diplomes")
    public List<DiplomeDto> consulterDiplomesDuLabo(@PathVariable Long candidatId) {
        return laboService.consulterDiplomes(candidatId);
    }

    @GetMapping("/labo/candidats/{candidatId}/cv")
    public ResponseEntity<Resource> telechargerCvDuLabo(@PathVariable Long candidatId) {
        return fichierEnTelechargement(laboService.telechargerCv(candidatId));
    }

    @GetMapping("/labo/candidats/{candidatId}/diplomes/{diplomeId}/annexes/{annexeId}/fichier")
    public ResponseEntity<Resource> telechargerAnnexeDuLabo(
            @PathVariable Long candidatId,
            @PathVariable Long diplomeId,
            @PathVariable Long annexeId) {
        return fichierEnTelechargement(laboService.telechargerAnnexe(candidatId, diplomeId, annexeId));
    }

    @GetMapping("/labo/commissions")
    public List<CommissionDto> listerCommissionsDuLabo() {
        return laboService.listerCommissions();
    }

    @PostMapping("/labo/commissions")
    @ResponseStatus(HttpStatus.CREATED)
    public CommissionDto creerCommission(@Valid @RequestBody CommissionRequest request) {
        return laboService.creerCommission(request);
    }

    @PutMapping("/labo/commissions/{commissionId}")
    public CommissionDto modifierCommission(
            @PathVariable Long commissionId,
            @Valid @RequestBody CommissionRequest request) {
        return laboService.modifierCommission(commissionId, request);
    }

    @DeleteMapping("/labo/commissions/{commissionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimerCommission(@PathVariable Long commissionId) {
        laboService.supprimerCommission(commissionId);
    }

    @GetMapping("/labo/resultats")
    public List<ResultatDto> listerResultatsDuLabo() {
        return laboService.listerResultats();
    }

    @GetMapping("/labo/inscriptions")
    public List<InscriptionResumeDto> listerInscriptionsDuLabo() {
        return laboService.listerInscriptions();
    }

    @GetMapping("/labo/pv")
    public ResponseEntity<byte[]> telechargerPvGlobalDuLabo() {
        byte[] pdf = laboService.genererPvGlobal();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header("Content-Disposition",
                        ContentDisposition.attachment().filename("pv-global-laboratoire.pdf").build().toString())
                .body(pdf);
    }

    private ResponseEntity<Resource> fichierEnTelechargement(Path path) {
        String fileName = path.getFileName().toString();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header("Content-Disposition", ContentDisposition.attachment().filename(fileName).build().toString())
                .body(new FileSystemResource(path));
    }
}
