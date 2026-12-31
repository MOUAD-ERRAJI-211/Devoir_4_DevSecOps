package ma.inpt.registry.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.service.TagCount;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Liste des tags distincts avec le nombre de modeles de chacun (Devoir 3 : recherche ?q= et tri ?sort=).
 * Le tri est choisi dans une liste fermee : aucune valeur du client n'est concatenee dans la requete.
 */
@Repository
public class TagQueries {

    private static final Map<String, String> ORDERS = Map.of(
            "name", "t asc",
            "-name", "t desc",
            "models", "count(m) asc, t asc",
            "-models", "count(m) desc, t asc");

    @PersistenceContext
    private EntityManager em;

    public Page<TagCount> find(String q, String sort, Pageable pageable) {
        String order = ORDERS.get(sort == null || sort.isBlank() ? "name" : sort.trim());
        if (order == null) {
            throw new ApiException(ErrorCode.PARAMS_NOT_VALID, "detail.sort", sort, "name, -name, models, -models");
        }
        String where = q == null || q.isBlank() ? "" : " where lower(t) like :q escape '\\'";
        // Faux positif SAST (Semgrep formatted-sql-string, Devoir 4) : "where" et "order" sont des constantes
        // choisies dans une liste fermee (ORDERS) ; la saisie du client passe uniquement par le parametre :q.
        // nosemgrep: java.lang.security.audit.formatted-sql-string.formatted-sql-string
        TypedQuery<Object[]> query = em.createQuery(
                "select t, count(m) from MlModel m join m.tags t" + where + " group by t order by " + order,
                Object[].class);
        TypedQuery<Long> count = em.createQuery(
                "select count(distinct t) from MlModel m join m.tags t" + where, Long.class);
        if (!where.isEmpty()) {
            String like = "%" + q.trim().toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
            query.setParameter("q", like);
            count.setParameter("q", like);
        }
        List<TagCount> content = query.setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList().stream()
                .map(r -> new TagCount((String) r[0], ((Number) r[1]).longValue()))
                .toList();
        return new PageImpl<>(content, pageable, count.getSingleResult());
    }
}
