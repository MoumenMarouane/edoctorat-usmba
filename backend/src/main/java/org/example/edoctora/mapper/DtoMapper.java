package org.example.edoctora.mapper;

import org.example.edoctora.dto.auth.UserInfoDto;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.candidat.DiplomeDto;
import org.example.edoctora.dto.candidat.AnnexeDto;
import org.example.edoctora.dto.candidat.InscriptionDto;
import org.example.edoctora.dto.candidat.NotificationDto;
import org.example.edoctora.dto.labo.InscriptionResumeDto;
import org.example.edoctora.dto.professeur.CandidatResumeDto;
import org.example.edoctora.dto.professeur.ResultatDto;
import org.example.edoctora.dto.pole.CalendrierDto;
import org.example.edoctora.dto.publicapi.EtablissementDto;
import org.example.edoctora.dto.publicapi.FormationDoctoraleDto;
import org.example.edoctora.dto.publicapi.LaboratoireDto;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.candidat.Annexe;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Diplome;
import org.example.edoctora.model.candidat.Notification;
import org.example.edoctora.model.candidat.Postuler;
import org.example.edoctora.model.directeur.Calendrier;
import org.example.edoctora.model.professeur.Etablissement;
import org.example.edoctora.model.professeur.FormationDoctorale;
import org.example.edoctora.model.professeur.Examiner;
import org.example.edoctora.model.professeur.Inscription;
import org.example.edoctora.model.professeur.Laboratoire;
import org.example.edoctora.model.professeur.Sujet;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DtoMapper {
    public UserInfoDto toDto(User user, List<String> groups) {
        return new UserInfoDto(
                user.getLastName(),
                user.getFirstName(),
                user.getEmail(),
                groups
        );
    }

    public CandidatProfilDto toDto(Candidat candidat) {
        User user = candidat.getUser();
        return new CandidatProfilDto(
                user.getEmail(),
                user.getLastName(),
                user.getFirstName(),
                candidat.getCne(),
                candidat.getCin(),
                candidat.getNomCandidatAr(),
                candidat.getPrenomCandidatAr(),
                candidat.getAdresse(),
                candidat.getAdresseAr(),
                candidat.getSexe(),
                candidat.getVilleDeNaissance(),
                candidat.getVilleDeNaissanceAr(),
                candidat.getVille(),
                candidat.getDateDeNaissance(),
                candidat.getTypeDeHandiCape(),
                candidat.getAcademie(),
                candidat.getTelCandidat(),
                candidat.getPathCv(),
                candidat.getPathPhoto(),
                candidat.getSituationFamiliale(),
                candidat.getPays().getId(),
                candidat.getPays().getNom(),
                candidat.getFonctionaire()
        );
    }

    public DiplomeDto toDto(Diplome diplome) {
        return new DiplomeDto(
                diplome.getId(),
                diplome.getIntitule(),
                diplome.getType(),
                diplome.getDateCommission(),
                diplome.getMention(),
                diplome.getPays(),
                diplome.getEtablissement(),
                diplome.getSpecialite(),
                diplome.getVille(),
                diplome.getProvince(),
                diplome.getMoyenGenerale()
        );
    }

    public AnnexeDto toDto(Annexe annexe) {
        return new AnnexeDto(
                annexe.getId(),
                annexe.getTypeAnnexe(),
                annexe.getTitre()
        );
    }

    public CalendrierDto toDto(Calendrier calendrier) {
        return new CalendrierDto(
                calendrier.getId(),
                calendrier.getAction(),
                calendrier.getDateDebut(),
                calendrier.getDateFin(),
                calendrier.getPour()
        );
    }

    public EtablissementDto toDto(Etablissement etablissement) {
        return new EtablissementDto(
                etablissement.getIdEtablissement(),
                etablissement.getNomEtablissement()
        );
    }

    public LaboratoireDto toDto(Laboratoire laboratoire) {
        return new LaboratoireDto(
                laboratoire.getId(),
                laboratoire.getNomLaboratoire(),
                laboratoire.getEtablissement().getIdEtablissement()
        );
    }

    public FormationDoctoraleDto toDto(FormationDoctorale formation) {
        return new FormationDoctoraleDto(
                formation.getId(),
                formation.getTitre(),
                formation.getInitiale()
        );
    }

    public SujetDto toDto(Sujet sujet, User user) {
        return new SujetDto(
                sujet.getId(),
                sujet.getTitre(),
                sujet.getDescription(),
                sujet.getFormationDoctorale().getId(),
                sujet.getFormationDoctorale().getTitre(),
                sujet.getProfesseur().getId(),
                user.getLastName(),
                user.getFirstName(),
                sujet.getProfesseur().getLaboId()
        );
    }

    public NotificationDto toDto(Notification notification) {
        String type = notification.getType();
        String message = type;
        if ("ENTRETIEN".equalsIgnoreCase(type)) {
            message = "Vous êtes convoqué à un entretien.";
        } else if ("RESULTAT".equalsIgnoreCase(type)) {
            message = "Un résultat concernant votre candidature est disponible.";
        }
        return new NotificationDto(
                notification.getId(),
                type,
                message,
                notification.getSujet() == null ? null : notification.getSujet().getTitre(),
                notification.getCommission() == null ? null : notification.getCommission().getDateCommission(),
                notification.getCommission() == null ? null : notification.getCommission().getHeure(),
                notification.getCommission() == null ? null : notification.getCommission().getLieu()
        );
    }

    public InscriptionDto toDto(Inscription inscription) {
        return new InscriptionDto(
                inscription.getId(),
                inscription.getSujet().getId(),
                inscription.getSujet().getTitre(),
                inscription.getDateDiposeDossier(),
                inscription.getRemarque(),
                inscription.getValider()
        );
    }

    public InscriptionResumeDto toResumeDto(Inscription inscription) {
        return new InscriptionResumeDto(
                inscription.getId(),
                inscription.getCandidat().getId(),
                inscription.getCandidat().getUser().getLastName(),
                inscription.getCandidat().getUser().getFirstName(),
                inscription.getSujet().getId(),
                inscription.getSujet().getTitre(),
                inscription.getDateDiposeDossier(),
                inscription.getRemarque(),
                inscription.getValider()
        );
    }

    public CandidatResumeDto toDto(Postuler postulation) {
        return new CandidatResumeDto(
                postulation.getCandidat().getId(),
                postulation.getCandidat().getUser().getLastName(),
                postulation.getCandidat().getUser().getFirstName(),
                postulation.getCandidat().getUser().getEmail(),
                postulation.getSujet().getId(),
                postulation.getSujet().getTitre()
        );
    }

    public ResultatDto toDto(Examiner examen) {
        return new ResultatDto(
                examen.getCandidat().getId(),
                examen.getCandidat().getUser().getLastName(),
                examen.getCandidat().getUser().getFirstName(),
                examen.getSujet().getId(),
                examen.getSujet().getTitre(),
                examen.getNoteDossier(),
                examen.getNoteEntretien(),
                examen.getDecision()
        );
    }
}
