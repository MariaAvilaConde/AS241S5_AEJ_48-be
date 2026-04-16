package vallegrande.ia.Implementacion.service;

import vallegrande.ia.Implementacion.dto.PromptRequestDto;
import vallegrande.ia.Implementacion.dto.PromptResponseDto;

public interface ImageService {
    PromptResponseDto generateImage(PromptRequestDto request);
}
