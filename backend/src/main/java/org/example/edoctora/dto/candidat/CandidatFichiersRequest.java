package org.example.edoctora.dto.candidat;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class CandidatFichiersRequest {
    private MultipartFile cv;
    private MultipartFile photo;
}
