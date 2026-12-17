package org.example.edoctora.dto.candidat;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class AnnexeUploadRequest {
    @NotBlank
    private String typeAnnexe;

    @NotBlank
    private String titre;

    private MultipartFile fichier;
}
