package ma.inpt.registry.service;

import ma.inpt.registry.dao.MlModelRepository;
import ma.inpt.registry.dao.TagQueries;
import ma.inpt.registry.dao.UserRepository;
import ma.inpt.registry.dto.ModelCreate;
import ma.inpt.registry.dto.ModelUpdate;
import ma.inpt.registry.dto.Views.IdResponse;
import ma.inpt.registry.dto.Views.ModelFull;
import ma.inpt.registry.dto.Views.ModelPreview;
import ma.inpt.registry.dto.Views.PageResponse;
import ma.inpt.registry.error.ApiException;
import ma.inpt.registry.error.ErrorCode;
import ma.inpt.registry.model.MlModel;
import ma.inpt.registry.model.User;
import ma.inpt.registry.query.ModelFilter;
import ma.inpt.registry.query.PageParams;
import ma.inpt.registry.query.SortSpec;
import ma.inpt.registry.query.Specs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class ModelService {

    @Autowired
    private MlModelRepository modelRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TagQueries tagQueries;

    @Autowired
    private ApplicationEventPublisher events;

    /** Liste des modeles : filtres, recherche, tri et pagination (Devoir 3). */
    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> list(ModelFilter filter, PageParams paging) {
        return Paging.toResponse(
                modelRepository.findAll(Specs.models(filter, null, null), Paging.of(paging, SortSpec.MODELS)),
                Mapper::modelPreview);
    }

    /** Pour GraphQL : la meme liste, avec les donnees completes de chaque modele. */
    @Transactional(readOnly = true)
    public PageResponse<ModelFull> listFull(ModelFilter filter, String fixedOwner, PageParams paging) {
        return Paging.toResponse(
                modelRepository.findAll(Specs.models(filter, fixedOwner, null), Paging.of(paging, SortSpec.MODELS)),
                Mapper::modelFull);
    }

    /** Pour GraphQL (chargement par lot) : modeles complets indexes par id, en une requete. */
    @Transactional(readOnly = true)
    public java.util.Map<String, ModelFull> fullByIds(java.util.Collection<String> ids) {
        java.util.Map<String, ModelFull> out = new java.util.HashMap<>();
        modelRepository.findAllById(ids).forEach(m -> out.put(m.getId(), Mapper.modelFull(m)));
        return out;
    }

    /** Modeles d'un utilisateur (memes options que la liste). */
    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> byOwner(String ownerId, ModelFilter filter, PageParams paging) {
        Paging.checkId(ownerId);
        if (!userRepository.existsById(ownerId)) {
            throw new ApiException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        return Paging.toResponse(
                modelRepository.findAll(Specs.models(filter, ownerId, null), Paging.of(paging, SortSpec.MODELS)),
                Mapper::modelPreview);
    }

    /** Un tag inconnu renvoie une liste vide (pas de 404) : un tag n'existe que par ses modeles. */
    @Transactional(readOnly = true)
    public PageResponse<ModelPreview> byTag(String tag, ModelFilter filter, PageParams paging) {
        String clean = tag.trim().toLowerCase(Locale.ROOT);
        return Paging.toResponse(
                modelRepository.findAll(Specs.models(filter, null, clean), Paging.of(paging, SortSpec.MODELS)),
                Mapper::modelPreview);
    }

    @Transactional(readOnly = true)
    public ModelFull get(String id) {
        return Mapper.modelFull(find(id));
    }

    /** Le modele et sa date de derniere modification (Last-Modified, Devoir 3). */
    @Transactional(readOnly = true)
    public Timestamped<ModelFull> getWithDate(String id) {
        MlModel m = find(id);
        return new Timestamped<>(Mapper.modelFull(m), m.getLastModified());
    }

    @Transactional
    public ModelFull create(ModelCreate body) {
        // owner vient du corps : s'il n'existe pas, c'est le corps qui est invalide
        User owner = userRepository.findById(body.owner())
                .orElseThrow(() -> new ApiException(ErrorCode.BODY_NOT_VALID, "detail.owner.unknown"));
        MlModel m = new MlModel();
        m.setName(body.name());
        m.setDescription(body.description());
        m.setFramework(body.framework());
        m.setVersion(body.version());
        m.setArtifactUrl(body.artifactUrl());
        m.setDownloads(body.downloads() == null ? 0 : body.downloads());
        m.setTags(body.tags() == null ? List.of() : body.tags());
        m.setOwner(owner);
        MlModel saved = modelRepository.save(m);
        events.publishEvent(new RegistryEvent.ModelPublished(saved.getId()));
        return Mapper.modelFull(saved);
    }

    @Transactional
    public ModelFull update(String id, ModelUpdate body) {
        MlModel m = find(id);
        if (body.name() != null) m.setName(body.name());
        if (body.description() != null) m.setDescription(body.description());
        if (body.framework() != null) m.setFramework(body.framework());
        if (body.version() != null) m.setVersion(body.version());
        if (body.artifactUrl() != null) m.setArtifactUrl(body.artifactUrl());
        if (body.downloads() != null) m.setDownloads(body.downloads());
        if (body.tags() != null) m.setTags(body.tags());
        m.touch();
        return Mapper.modelFull(m);
    }

    /** Les evaluations du modele sont supprimees avec lui (ON DELETE CASCADE). */
    @Transactional
    public IdResponse delete(String id) {
        modelRepository.delete(find(id));
        return new IdResponse(id);
    }

    /** Tags distincts avec leur nombre de modeles : recherche (q) et tri (sort). */
    @Transactional(readOnly = true)
    public PageResponse<Object> tags(String q, PageParams paging) {
        String sort = paging == null ? null : paging.sort();
        return Paging.toResponse(tagQueries.find(q, sort, Paging.unsorted(paging)), Mapper::tag);
    }

    /** Pour GraphQL : les tags et leur nombre de modeles. */
    @Transactional(readOnly = true)
    public List<TagCount> tagCounts(String q) {
        return tagQueries.find(q, "name", Paging.unsorted(new PageParams(0, null, Paging.MAX_LIMIT, null))).getContent();
    }

    MlModel find(String id) {
        Paging.checkId(id);
        return modelRepository.findById(id).orElseThrow(() -> new ApiException(ErrorCode.RESOURCE_NOT_FOUND));
    }
}
