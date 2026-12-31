'use strict';


/**
 * Creer un utilisateur (firstName, lastName, email obligatoires)
 *
 * body UserCreate 
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * returns UserFull
 **/
exports.createUser = function(body,lang,aPIVersion,acceptLanguage) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "firstName" : "firstName",
  "lastName" : "lastName",
  "phone" : "phone",
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "organization" : "organization",
  "dateOfBirth" : "dateOfBirth",
  "location" : {
    "country" : "country",
    "city" : "city",
    "street" : "street",
    "timezone" : "timezone",
    "state" : "state"
  },
  "id" : "id",
  "title" : "title",
  "picture" : "picture",
  "email" : "email",
  "registerDate" : "registerDate"
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Supprimer un utilisateur (ses modeles et evaluations sont supprimes)
 *
 * id String 
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * returns IdResponse
 **/
exports.deleteUser = function(id,aPIVersion,acceptLanguage,lang) {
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
 * Donnees completes d'un utilisateur
 * Reponse conditionnelle (ETag / If-None-Match, Last-Modified / If-Modified-Since).
 *
 * id String 
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * format String Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
 * ifNoneMatch String ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
 * acceptEncoding String Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)
 * returns UserFull
 **/
exports.getUser = function(id,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "firstName" : "firstName",
  "lastName" : "lastName",
  "phone" : "phone",
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "organization" : "organization",
  "dateOfBirth" : "dateOfBirth",
  "location" : {
    "country" : "country",
    "city" : "city",
    "street" : "street",
    "timezone" : "timezone",
    "state" : "state"
  },
  "id" : "id",
  "title" : "title",
  "picture" : "picture",
  "email" : "email",
  "registerDate" : "registerDate"
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Evaluations publiees par un utilisateur (filtres, recherche, tri, pagination)
 *
 * id String Id de l'utilisateur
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
exports.listUserEvaluations = function(id,q,metric,minValue,maxValue,dataset,author,model,publishedAfter,publishedBefore,page,offset,limit,sort,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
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


/**
 * Modeles d'un utilisateur (filtres, recherche, tri, pagination)
 *
 * id String Id de l'utilisateur
 * q String Recherche dans le nom et la description (insensible a la casse ; plusieurs mots = tous doivent apparaitre). Ex. : classification (optional)
 * framework String Un ou plusieurs frameworks separes par des virgules (pytorch, tensorflow, sklearn, xgboost, other). Ex. : pytorch,sklearn (optional)
 * tag String Un ou plusieurs tags separes par des virgules (au moins un des tags). Ex. : nlp,vision (optional)
 * owner String Id du proprietaire. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
 * minDownloads Integer Nombre minimal de telechargements. Ex. : 100 (optional)
 * maxDownloads Integer Nombre maximal de telechargements. Ex. : 5000 (optional)
 * publishedAfter date Publies a partir de cette date (ISO 8601, incluse). Ex. : 2026-01-01 (optional)
 * publishedBefore date Publies jusqu'a cette date (ISO 8601, incluse). Ex. : 2026-12-31 (optional)
 * metric String Filtre par metrique : modeles ayant une evaluation de cette metrique (accuracy, f1, auc, rmse, mae), a combiner avec minScore / maxScore. Ex. : accuracy (optional)
 * minScore Double Valeur minimale de la metrique (avec metric). Ex. : 0.9 (optional)
 * maxScore Double Valeur maximale de la metrique (avec metric), utile pour rmse / mae. Ex. : 0.5 (optional)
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
 * returns PageResponseModelPreview
 **/
exports.listUserModels = function(id,q,framework,tag,owner,minDownloads,maxDownloads,publishedAfter,publishedBefore,metric,minScore,maxScore,page,offset,limit,sort,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "total" : 6,
  "data" : [ {
    "owner" : {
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
    "framework" : "framework",
    "downloads" : 0,
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "name" : "name",
    "publishDate" : "publishDate",
    "description" : "description",
    "id" : "id",
    "version" : "version",
    "tags" : [ "tags", "tags" ]
  }, {
    "owner" : {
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
    "framework" : "framework",
    "downloads" : 0,
    "_links" : {
      "key" : {
        "method" : "PATCH",
        "templated" : true,
        "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
        "title" : "Modifier ce modele"
      }
    },
    "name" : "name",
    "publishDate" : "publishDate",
    "description" : "description",
    "id" : "id",
    "version" : "version",
    "tags" : [ "tags", "tags" ]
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


/**
 * Liste des utilisateurs (filtres, recherche, tri, pagination)
 * Par defaut : tri par date d'inscription decroissante. Exemples : `?q=salma`, `?title=dr,miss&sort=lastName`, `?country=maroc`.
 *
 * q String Recherche dans le prenom, le nom, l'email et l'organisation. Ex. : salma (optional)
 * title String Une ou plusieurs civilites separees par des virgules (mr, miss, dr). Ex. : dr,miss (optional)
 * organization String L'organisation contient ce texte. Ex. : INPT (optional)
 * country String Pays (champ location.country, insensible a la casse). Ex. : Maroc (optional)
 * registeredAfter date Inscrits a partir de cette date (ISO 8601). Ex. : 2026-01-01 (optional)
 * registeredBefore date Inscrits jusqu'a cette date (ISO 8601). Ex. : 2026-12-31 (optional)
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
 * returns PageResponseUserPreview
 **/
exports.listUsers = function(q,title,organization,country,registeredAfter,registeredBefore,page,offset,limit,sort,aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "total" : 0,
  "data" : [ {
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
  }, {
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
  } ],
  "limit" : 1,
  "page" : 6
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}


/**
 * Modifier un utilisateur (champs envoyes seulement, email interdit)
 *
 * body UserUpdate 
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * id String 
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * returns UserFull
 **/
exports.updateUser = function(body,lang,id,aPIVersion,acceptLanguage) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "firstName" : "firstName",
  "lastName" : "lastName",
  "phone" : "phone",
  "_links" : {
    "key" : {
      "method" : "PATCH",
      "templated" : true,
      "href" : "http://localhost:8080/v2/models/65f1c2a9e4b0a1b2c3d4e5f6",
      "title" : "Modifier ce modele"
    }
  },
  "organization" : "organization",
  "dateOfBirth" : "dateOfBirth",
  "location" : {
    "country" : "country",
    "city" : "city",
    "street" : "street",
    "timezone" : "timezone",
    "state" : "state"
  },
  "id" : "id",
  "title" : "title",
  "picture" : "picture",
  "email" : "email",
  "registerDate" : "registerDate"
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}

