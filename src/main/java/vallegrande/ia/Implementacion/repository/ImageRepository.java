package vallegrande.ia.Implementacion.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import vallegrande.ia.Implementacion.model.PromptEntity;

@Repository
public interface ImageRepository extends MongoRepository<PromptEntity, String> {
}
