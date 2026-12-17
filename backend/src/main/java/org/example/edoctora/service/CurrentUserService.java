package org.example.edoctora.service;

import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.professeur.Ced;
import org.example.edoctora.model.professeur.Laboratoire;
import org.example.edoctora.model.professeur.Professeur;
import org.example.edoctora.repository.auth.UserRepository;
import org.example.edoctora.repository.candidat.CandidatRepository;
import org.example.edoctora.repository.professeur.CedRepository;
import org.example.edoctora.repository.professeur.LaboratoireRepository;
import org.example.edoctora.repository.professeur.ProfesseurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CurrentUserService {
    private final UserRepository userRepository;
    private final CandidatRepository candidatRepository;
    private final ProfesseurRepository professeurRepository;
    private final LaboratoireRepository laboratoireRepository;
    private final CedRepository cedRepository;

    public CurrentUserService(
            UserRepository userRepository,
            CandidatRepository candidatRepository,
            ProfesseurRepository professeurRepository,
            LaboratoireRepository laboratoireRepository,
            CedRepository cedRepository) {
        this.userRepository = userRepository;
        this.candidatRepository = candidatRepository;
        this.professeurRepository = professeurRepository;
        this.laboratoireRepository = laboratoireRepository;
        this.cedRepository = cedRepository;
    }

    public User getAuthUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (!(principal instanceof Jwt jwt)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session utilisateur invalide.");
        }
        Object userIdClaim = jwt.getClaim("user_id");
        Number userId = userIdClaim instanceof Number number ? number : null;
        if (userId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session utilisateur invalide.");
        }
        return userRepository.findById(userId.intValue())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte introuvable."));
    }

    public Candidat getCandidat() {
        return candidatRepository.findByUser_Id(getAuthUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Profil candidat introuvable."));
    }

    public Professeur getProfesseur() {
        return professeurRepository.findByUserId(getAuthUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Profil professeur introuvable."));
    }

    public Laboratoire getLaboDirige() {
        return laboratoireRepository.findByDirecteur_Id(getProfesseur().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Laboratoire dirigé introuvable."));
    }

    public Ced getCedDirige() {
        return cedRepository.findByDirecteur_Id(getProfesseur().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "CED dirigé introuvable."));
    }
}
