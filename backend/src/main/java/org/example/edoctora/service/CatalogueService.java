package org.example.edoctora.service;

import jakarta.persistence.criteria.Predicate;
import org.example.edoctora.dto.publicapi.EtablissementDto;
import org.example.edoctora.dto.publicapi.FormationDoctoraleDto;
import org.example.edoctora.dto.publicapi.LaboratoireDto;
import org.example.edoctora.dto.publicapi.PageDto;
import org.example.edoctora.dto.publicapi.SujetDto;
import org.example.edoctora.mapper.DtoMapper;
import org.example.edoctora.model.auth.User;
import org.example.edoctora.model.professeur.Etablissement;
import org.example.edoctora.model.professeur.FormationDoctorale;
import org.example.edoctora.model.professeur.Laboratoire;
import org.example.edoctora.model.professeur.Sujet;
import org.example.edoctora.repository.auth.UserRepository;
import org.example.edoctora.repository.professeur.EtablissementRepository;
import org.example.edoctora.repository.professeur.FormationDoctoraleRepository;
import org.example.edoctora.repository.professeur.LaboratoireRepository;
import org.example.edoctora.repository.professeur.SujetRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class CatalogueService {
    private final EtablissementRepository etablissementRepository;
    private final LaboratoireRepository laboratoireRepository;
    private final FormationDoctoraleRepository formationRepository;
    private final SujetRepository sujetRepository;
    private final UserRepository userRepository;
    private final DtoMapper dtoMapper;

    public CatalogueService(
            EtablissementRepository etablissementRepository,
            LaboratoireRepository laboratoireRepository,
            FormationDoctoraleRepository formationRepository,
            SujetRepository sujetRepository,
            UserRepository userRepository,
            DtoMapper dtoMapper) {
        this.etablissementRepository = etablissementRepository;
        this.laboratoireRepository = laboratoireRepository;
        this.formationRepository = formationRepository;
        this.sujetRepository = sujetRepository;
        this.userRepository = userRepository;
        this.dtoMapper = dtoMapper;
    }

    @Transactional(readOnly = true)
    public List<EtablissementDto> listerEtablissements() {
        List<Etablissement> etablissements = etablissementRepository.findAllByOrderByNomEtablissementAsc();
        List<EtablissementDto> resultats = new ArrayList<>();
        for (Etablissement etablissement : etablissements) {
            resultats.add(dtoMapper.toDto(etablissement));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<LaboratoireDto> listerLaboratoires(String etablissementId) {
        List<Laboratoire> laboratoires =
                laboratoireRepository.findByEtablissement_IdEtablissementOrderByNomLaboratoireAsc(etablissementId);
        List<LaboratoireDto> resultats = new ArrayList<>();
        for (Laboratoire laboratoire : laboratoires) {
            resultats.add(dtoMapper.toDto(laboratoire));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<LaboratoireDto> listerTousLesLaboratoires() {
        List<LaboratoireDto> resultats = new ArrayList<>();
        for (Laboratoire laboratoire : laboratoireRepository.findAllByOrderByNomLaboratoireAsc()) {
            resultats.add(dtoMapper.toDto(laboratoire));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public List<FormationDoctoraleDto> listerFormations() {
        List<FormationDoctorale> formations = formationRepository.findAllByOrderByTitreAsc();
        List<FormationDoctoraleDto> resultats = new ArrayList<>();
        for (FormationDoctorale formation : formations) {
            resultats.add(dtoMapper.toDto(formation));
        }
        return resultats;
    }

    @Transactional(readOnly = true)
    public PageDto<SujetDto> rechercherSujets(
            Long laboratoireId,
            Long professeurId,
            String motCle,
            int page,
            int taille) {
        if (page < 0 || taille < 1 || taille > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La pagination est invalide.");
        }

        Specification<Sujet> specification = (root, query, builder) -> {
            List<Predicate> criteres = new ArrayList<>();
            criteres.add(builder.isTrue(root.get("publier")));
            if (laboratoireId != null) {
                criteres.add(builder.equal(root.get("professeur").get("laboId"), laboratoireId));
            }
            if (professeurId != null) {
                criteres.add(builder.equal(root.get("professeur").get("id"), professeurId));
            }
            if (motCle != null && !motCle.isBlank()) {
                String recherche = "%" + motCle.trim().toLowerCase() + "%";
                criteres.add(builder.or(
                        builder.like(builder.lower(root.get("titre")), recherche),
                        builder.like(builder.lower(root.get("description")), recherche)
                ));
            }
            return builder.and(criteres.toArray(Predicate[]::new));
        };

        Page<Sujet> sujets = sujetRepository.findAll(
                specification,
                PageRequest.of(page, taille, Sort.by("id").ascending())
        );
        List<SujetDto> resultats = new ArrayList<>();
        for (Sujet sujet : sujets.getContent()) {
            User user = userRepository.findById(sujet.getProfesseur().getUserId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Compte professeur introuvable."));
            resultats.add(dtoMapper.toDto(sujet, user));
        }
        return new PageDto<>(
                resultats,
                sujets.getNumber(),
                sujets.getSize(),
                sujets.getTotalElements(),
                sujets.getTotalPages()
        );
    }
}
