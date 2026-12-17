package org.example.edoctora.service;

import org.example.edoctora.dto.auth.GoogleTokenRequest;
import org.example.edoctora.dto.auth.LoginRequest;
import org.example.edoctora.dto.auth.SessionDto;
import org.example.edoctora.dto.auth.UserInfoDto;
import org.example.edoctora.dto.candidat.CandidatInscriptionRequest;
import org.example.edoctora.dto.candidat.CandidatProfilDto;
import org.example.edoctora.dto.publicapi.PaysDto;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.auth.Group;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.auth.UserGroups;
import org.example.edoctora.model.candidat.Candidat;
import org.example.edoctora.model.candidat.Pays;
import org.example.edoctora.repository.auth.GroupRepository;
import org.example.edoctora.repository.auth.UserGroupsRepository;
import org.example.edoctora.repository.auth.UserRepository;
import org.example.edoctora.repository.candidat.CandidatRepository;
import org.example.edoctora.repository.candidat.PaysRepository;
import org.example.edoctora.security.GoogleTokenVerifier;
import org.example.edoctora.security.JwtTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final UserGroupsRepository userGroupsRepository;
    private final CandidatRepository candidatRepository;
    private final PaysRepository paysRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final CurrentUserService currentUserService;
    private final DtoMapper dtoMapper;

    public AuthService(
            UserRepository userRepository,
            GroupRepository groupRepository,
            UserGroupsRepository userGroupsRepository,
            CandidatRepository candidatRepository,
            PaysRepository paysRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            GoogleTokenVerifier googleTokenVerifier,
            CurrentUserService currentUserService,
            DtoMapper dtoMapper) {
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.userGroupsRepository = userGroupsRepository;
        this.candidatRepository = candidatRepository;
        this.paysRepository = paysRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.googleTokenVerifier = googleTokenVerifier;
        this.currentUserService = currentUserService;
        this.dtoMapper = dtoMapper;
    }

    @Transactional
    public CandidatProfilDto inscrireCandidat(CandidatInscriptionRequest request) {
        String email = request.getEmail().trim();
        if (userRepository.existsByEmailIgnoreCase(email)
                || userRepository.existsByUsernameIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette adresse e-mail est déjà utilisée.");
        }
        if (candidatRepository.existsByCneIgnoreCase(request.getCne())
                || candidatRepository.existsByCinIgnoreCase(request.getCin())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Le CNE ou la CIN est déjà associé à un compte.");
        }

        Group groupe = groupRepository.findByNameIgnoreCase("CANDIDAT")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Le groupe CANDIDAT doit exister dans auth_group."
                ));
        Pays pays = paysRepository.findByNomIgnoreCase(request.getPays().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pays inconnu."));

        User user = User.builder()
                .username(email)
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getPrenom() == null ? "" : request.getPrenom().trim())
                .lastName(request.getNom() == null ? "" : request.getNom().trim())
                .isSuperuser(false)
                .isStaff(false)
                .isActive(true)
                .dateJoined(LocalDateTime.now())
                .build();
        user = userRepository.save(user);

        UserGroups membership = UserGroups.builder()
                .user(user)
                .group(groupe)
                .build();
        userGroupsRepository.save(membership);

        Candidat candidat = Candidat.builder()
                .cne(request.getCne().trim())
                .cin(request.getCin().trim())
                .nomCandidatAr(request.getNomCandidatAr())
                .prenomCandidatAr(request.getPrenomCandidatAr())
                .adresse(request.getAdresse())
                .adresseAr(request.getAdresseAr())
                .sexe(request.getSexe())
                .villeDeNaissance(request.getVilleDeNaissance().trim())
                .villeDeNaissanceAr(request.getVilleDeNaissanceAr())
                .ville(request.getVille().trim())
                .dateDeNaissance(request.getDateDeNaissance())
                .telCandidat(request.getTelCandidat())
                .typeDeHandiCape(request.getTypeDeHandiCape())
                .situationFamiliale(request.getSituationFamiliale())
                .pays(pays)
                .user(user)
                .fonctionaire(request.getFonctionaire())
                .build();
        return dtoMapper.toDto(candidatRepository.save(candidat));
    }

    @Transactional(readOnly = true)
    public SessionDto connecterCandidat(LoginRequest request) {
        User user = userRepository.findFirstByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides."));
        if (!Boolean.TRUE.equals(user.getIsActive())
                || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Identifiants invalides.");
        }
        if (!userGroupsRepository.existsByUser_IdAndGroup_NameIgnoreCase(user.getId(), "CANDIDAT")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce compte n’a pas le rôle CANDIDAT.");
        }
        return jwtTokenService.createSession(user);
    }

    @Transactional(readOnly = true)
    public SessionDto connecterGoogle(GoogleTokenRequest request) {
        String email = googleTokenVerifier.getVerifiedEmail(request.getToken());
        User user = userRepository.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Aucun compte eDoctorat n’est associé à cet e-mail."));
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Ce compte est désactivé.");
        }
        if (jwtTokenService.getGroups(user).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Aucun rôle n’est attribué à ce compte.");
        }
        return jwtTokenService.createSession(user);
    }

    @Transactional(readOnly = true)
    public UserInfoDto getUserInfo() {
        User user = currentUserService.getAuthUser();
        List<String> groups = jwtTokenService.getGroups(user);
        return dtoMapper.toDto(user, groups);
    }

    public SessionDto renouveler(String refreshToken) {
        return jwtTokenService.renew(refreshToken);
    }

    @Transactional(readOnly = true)
    public List<PaysDto> listerPays() {
        List<Pays> paysDisponibles = paysRepository.findAllByOrderByNomAsc();
        List<PaysDto> resultats = new ArrayList<>();
        for (Pays pays : paysDisponibles) {
            resultats.add(new PaysDto(pays.getId(), pays.getNom()));
        }
        return resultats;
    }
}
