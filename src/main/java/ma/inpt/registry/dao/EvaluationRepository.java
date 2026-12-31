package ma.inpt.registry.dao;

import ma.inpt.registry.model.Evaluation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

/** Evaluations : filtres, recherche et tri dynamiques (Specification), auteur charge avec elles. */
@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, String>, JpaSpecificationExecutor<Evaluation> {

    @Override
    @EntityGraph(attributePaths = {"author", "model"})
    Page<Evaluation> findAll(Specification<Evaluation> spec, Pageable pageable);
}
