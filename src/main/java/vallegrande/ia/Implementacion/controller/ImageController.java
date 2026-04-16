package vallegrande.ia.Implementacion.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vallegrande.ia.Implementacion.dto.PromptRequestDto;
import vallegrande.ia.Implementacion.service.ImageService;

@RestController
@RequestMapping("/api/v1/images")
public class ImageController {

    private final ImageService imageService;

    @Autowired
    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateImage(@RequestBody PromptRequestDto request) {
        try {
            return ResponseEntity.ok(imageService.generateImage(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("ERROR DESDE EL SERVICIO: IR A LOGS PARA DETALLES");
        }
    }
}
