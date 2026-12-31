'use strict';


/**
 * Creer une evaluation (author, model, metric, value obligatoires)
 *
 * body EvaluationCreate 
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * returns EvaluationView
 **/
exports.createEvaluation = function(body,lang,aPIVersion,acceptLanguage) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "metric" : "metric",
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "author" : {
    "firstName" : "firstName",
    "lastName" : "lastName",
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "id" : "id",
    "title" : "title",
    "picture" : "picture"
  },
  "datasetName" : "datasetName",
  "publishDate" : "publishDate",
  "comment" : "comment",
  "model" : "model",
  "id" : "id",
  "value" : 0.8008281904610115
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Supprimer une evaluation
 *
 * id String 
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * returns IdResponse
 **/
exports.deleteEvaluation = function(id,aPIVersion,acceptLanguage,lang) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "id" : "id"
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Consulter une evaluation (Devoir 3, cible du lien self de la v2)
 *
 * id String 
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * format String Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
 * ifNoneMatch String ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
 * acceptEncoding String Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)
 * returns EvaluationView
 **/
exports.getEvaluation = function(id,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "metric" : "metric",
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "author" : {
    "firstName" : "firstName",
    "lastName" : "lastName",
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "id" : "id",
    "title" : "title",
    "picture" : "picture"
  },
  "datasetName" : "datasetName",
  "publishDate" : "publishDate",
  "comment" : "comment",
  "model" : "model",
  "id" : "id",
  "value" : 0.8008281904610115
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Liste des evaluations (filtres, recherche, tri, pagination)
 * Par defaut : tri par date de creation decroissante. Exemples : `?metric=accuracy,f1&minValue=0.9&sort=-value`, `?dataset=oxford`.
 *
 * q String Recherche dans le nom du jeu de donnees et le commentaire. Ex. : test (optional)
 * metric String Une ou plusieurs metriques separees par des virgules (accuracy, f1, auc, rmse, mae). Ex. : accuracy,f1 (optional)
 * minValue Double Valeur minimale. Ex. : 0.85 (optional)
 * maxValue Double Valeur maximale. Ex. : 1 (optional)
 * dataset String Le nom du jeu de donnees contient ce texte. Ex. : Oxford (optional)
 * author String Id de l'auteur. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
 * model String Id du modele evalue. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
 * publishedAfter date Publiees a partir de cette date (ISO 8601). Ex. : 2026-01-01 (optional)
 * publishedBefore date Publiees jusqu'a cette date (ISO 8601). Ex. : 2026-12-31 (optional)
 * page Integer Numero de page (0 = premiere page). Incompatible avec offset. Ex. : 0 (optional)
 * offset Integer Decalage : nombre d'elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5 (optional)
 * limit Integer Nombre d'elements par page, entre 5 et 50 (20 par defaut). Ex. : 5 (optional)
 * sort String Tri : champs separes par des virgules, prefixe - pour un ordre decroissant (ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name (optional)
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * format String Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
 * ifNoneMatch String ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
 * acceptEncoding String Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)
 * returns PageResponseEvaluationView
 **/
exports.listEvaluations = function(q,metric,minValue,maxValue,dataset,author,model,publishedAfter,publishedBefore,page,offset,limit,sort,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "total" : 6,
  "data" : [ {
    "metric" : "metric",
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "author" : {
      "firstName" : "firstName",
      "lastName" : "lastName",
      "_links" : {
        "key" : {
          "method" : "PATCH",
          "templated" : true,
          "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
          "title" : "Modifier ce modele"
        }
      },
      "id" : "id",
      "title" : "title",
      "picture" : "picture"
    },
    "datasetName" : "datasetName",
    "publishDate" : "publishDate",
    "comment" : "comment",
    "model" : "model",
    "id" : "id",
    "value" : 0.8008281904610115
  }, {
    "metric" : "metric",
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "author" : {
      "firstName" : "firstName",
      "lastName" : "lastName",
      "_links" : {
        "key" : {
          "method" : "PATCH",
          "templated" : true,
          "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
          "title" : "Modifier ce modele"
        }
      },
      "id" : "id",
      "title" : "title",
      "picture" : "picture"
    },
    "datasetName" : "datasetName",
    "publishDate" : "publishDate",
    "comment" : "comment",
    "model" : "model",
    "id" : "id",
    "value" : 0.8008281904610115
  } ],
  "limit" : 5,
  "page" : 1
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}

