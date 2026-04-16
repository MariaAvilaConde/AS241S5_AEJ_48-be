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

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

@Slf4j
@Service
public class ImageServiceImpl implements ImageService {

    private final ImageModel imageModel;
    private final ImageRepository repository;
    private static final String OUTPUT_DIRECTORY = "generated_images";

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
            String rawBase64 = null;

            if (response.getResult().getOutput().getUrl() != null) {
                outputData = response.getResult().getOutput().getUrl();
            } else if (response.getResult().getOutput().getB64Json() != null) {
                rawBase64 = response.getResult().getOutput().getB64Json();
                outputData = "data:image/png;base64," + rawBase64;
            }

            if (outputData == null) {
                throw new RuntimeException("La API de Stability no devolvió ni URL ni Base64");
            }

            // 3. Guardado Automático en Disco Local
            if (rawBase64 != null) {
                saveImageToDisk(rawBase64, request.getPrompt());
            }

            log.info("Imagen generada satisfactoriamente (longitud datos: {})", outputData.length());

            // 4. Persistencia en Base de Datos (MongoAtlas)
            PromptEntity entity = new PromptEntity();
            entity.setPrompt(request.getPrompt());
            entity.setResponse(outputData);
            repository.save(entity);

            // 5. Mapeo a respuesta
            PromptResponseDto dto = new PromptResponseDto();
            dto.setResponse(outputData);
            
            return dto;
        } catch (Exception e) {
            log.error("ERROR GENERANDO IMAGEN: {}", e.getMessage());
            throw e; 
        }
    }

    /**
     * Guarda la imagen en el sistema de archivos local.
     */
    private void saveImageToDisk(String base64Data, String prompt) {
        try {
            // Asegurar que el directorio existe
            Path directoryPath = Paths.get(OUTPUT_DIRECTORY);
            if (!Files.exists(directoryPath)) {
                Files.createDirectories(directoryPath);
            }

            // Generar nombre de archivo único
            String timestamp = String.valueOf(System.currentTimeMillis());
            String cleanPrompt = prompt.replaceAll("[^a-zA-Z0-9]", "_");
            if (cleanPrompt.length() > 30) cleanPrompt = cleanPrompt.substring(0, 30);
            String fileName = String.format("gen_%s_%s.png", timestamp, cleanPrompt);
            Path filePath = directoryPath.resolve(fileName);

            // Decodificar y guardar
            byte[] imageBytes = Base64.getDecoder().decode(base64Data);
            Files.write(filePath, imageBytes);

            log.info("[ALMACENAMIENTO] Imagen guardada localmente en: {}", filePath.toAbsolutePath());
        } catch (Exception e) {
            log.error("[ALMACENAMIENTO] Error guardando imagen en disco: {}", e.getMessage());
        }
    }
}
