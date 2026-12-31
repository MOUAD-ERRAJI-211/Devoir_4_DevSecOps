package ma.inpt.registry.dao;

import ma.inpt.registry.model.MlModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/**
 * Devoir 3 : les listes passent par des Specification (filtres, recherche, tri dynamiques).
 * Le proprietaire est charge dans la meme requete (EntityGraph) : pas de requete N+1.
 */
@Repository
public interface MlModelRepository extends JpaRepository<MlModel, String>, JpaSpecificationExecutor<MlModel> {

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<MlModel> findAll(Specification<MlModel> spec, Pageable pageable);

    boolean existsByName(String name);
}
