'use strict';


/**
 * Point d'entree : message, commit deploye, version d'API et (v2) liens vers les collections
 *
 * aPIVersion String Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional)
 * acceptLanguage String Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
 * lang String Langue (prioritaire sur Accept-Language) : fr ou en (optional)
 * format String Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
 * ifNoneMatch String ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
 * acceptEncoding String Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)
 * returns Map
 **/
exports.getRoot = function(aPIVersion,acceptLanguage,lang,format,ifNoneMatch,acceptEncoding) {
  return new Promise(function(resolve, reject) {
    var examples = {};
    examples['application/json'] = {
  "key" : { }
};
    if (Object.keys(examples).length > 0) {
      resolve(examples[Object.keys(examples)[0]]);
    } else {
      resolve();
    }
  });
}

