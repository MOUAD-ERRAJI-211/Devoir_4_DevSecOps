// Textes de l'interface en francais et en anglais. Les donnees (messages d'erreur, titres des liens,
// dates) sont traduites par l'API elle-meme grace a l'en-tete Accept-Language.
import { state } from './api.js';

const texts = {
  fr: {
    title: 'Registre de modèles ML', subtitle: 'Application web (Vue 3) qui consomme l’API REST v2',
    search: 'Rechercher (nom, description)…', framework: 'Framework', all: 'Tous', sort: 'Tri',
    sortNew: 'Plus récents', sortDownloads: 'Plus téléchargés', sortName: 'Nom (A → Z)', perPage: 'Par page',
    models: 'modèles', page: 'Page', of: 'sur', prev: '← Précédente', next: 'Suivante →',
    downloads: 'téléchargements', published: 'Publié le', owner: 'Propriétaire', evaluations: 'Évaluations',
    noEval: 'Aucune évaluation pour l’instant.', addEval: 'Ajouter une évaluation', metric: 'Métrique',
    value: 'Valeur', dataset: 'Jeu de données', comment: 'Commentaire', author: 'Auteur', save: 'Enregistrer',
    newModel: 'Publier un modèle', name: 'Nom', version: 'Version', description: 'Description', tags: 'Tags (virgules)',
    create: 'Créer', cancel: 'Annuler', delete: 'Supprimer', back: '← Retour à la liste', csv: 'Exporter en CSV',
    network: 'Réseau : dernière requête', links: 'Liens hypermédia de la ressource', created: 'Modèle créé.',
    deleted: 'Modèle supprimé.', evalAdded: 'Évaluation ajoutée.', confirmDelete: 'Supprimer ce modèle et ses évaluations ?',
  },
  en: {
    title: 'ML Model Registry', subtitle: 'Web application (Vue 3) consuming the REST API v2',
    search: 'Search (name, description)…', framework: 'Framework', all: 'All', sort: 'Sort',
    sortNew: 'Newest', sortDownloads: 'Most downloaded', sortName: 'Name (A → Z)', perPage: 'Per page',
    models: 'models', page: 'Page', of: 'of', prev: '← Previous', next: 'Next →',
    downloads: 'downloads', published: 'Published', owner: 'Owner', evaluations: 'Evaluations',
    noEval: 'No evaluation yet.', addEval: 'Add an evaluation', metric: 'Metric',
    value: 'Value', dataset: 'Dataset', comment: 'Comment', author: 'Author', save: 'Save',
    newModel: 'Publish a model', name: 'Name', version: 'Version', description: 'Description', tags: 'Tags (commas)',
    create: 'Create', cancel: 'Cancel', delete: 'Delete', back: '← Back to the list', csv: 'Export as CSV',
    network: 'Network: last request', links: 'Hypermedia links of the resource', created: 'Model created.',
    deleted: 'Model deleted.', evalAdded: 'Evaluation added.', confirmDelete: 'Delete this model and its evaluations?',
  },
};

export const t = (key) => texts[state.lang][key] ?? key;
