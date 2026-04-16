package vallegrande.ia.Implementacion.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document(collection = "image_generations")
public class PromptEntity {

    @Id
    private String id;

    private String prompt;
    private String response;
    private LocalDateTime createdAt = LocalDateTime.now();
}
