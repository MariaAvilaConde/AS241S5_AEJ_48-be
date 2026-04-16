package vallegrande.ia.Implementacion.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vallegrande.ia.Implementacion.dto.PromptRequestDto;
import vallegrande.ia.Implementacion.dto.PromptResponseDto;
import vallegrande.ia.Implementacion.model.PromptEntity;
import vallegrande.ia.Implementacion.repository.ImageRepository;
import vallegrande.ia.Implementacion.service.ImageService;

@Slf4j
@Service
public class ImageServiceImpl implements ImageService {

    private final ImageModel imageModel;
    private final ImageRepository repository;

    @Autowired
    public ImageServiceImpl(ImageModel imageModel, ImageRepository repository) {
        this.imageModel = imageModel;
        this.repository = repository;
    }

    @Override
    @Transactional
    public PromptResponseDto generateImage(PromptRequestDto request) {
        log.info("Generando imagen con Stability AI para el prompt: {}", request.getPrompt());
        
        try {
            // 1. Llamada a Stability AI para generar la imagen
            ImageResponse response = imageModel.call(new ImagePrompt(request.getPrompt()));
            
            // 2. Extraemos el resultado (puede ser URL o Base64)
            String outputData = null;
            if (response.getResult().getOutput().getUrl() != null) {
                outputData = response.getResult().getOutput().getUrl();
            } else if (response.getResult().getOutput().getB64Json() != null) {
                outputData = "data:image/png;base64," + response.getResult().getOutput().getB64Json();
            }

            if (outputData == null) {
                throw new RuntimeException("La API de Stability no devolvió ni URL ni Base64");
            }

            log.info("Imagen generada satisfactoriamente (longitud datos: {})", outputData.length());

            // 3. Persistencia
            PromptEntity entity = new PromptEntity();
            entity.setPrompt(request.getPrompt());
            entity.setResponse(outputData);
            repository.save(entity);

            // 4. Mapeo a respuesta
            PromptResponseDto dto = new PromptResponseDto();
            dto.setResponse(outputData);
            
            return dto;
        } catch (Exception e) {
            log.error("ERROR GENERANDO IMAGEN: {}", e.getMessage());
            throw e; 
        }
    }
}
