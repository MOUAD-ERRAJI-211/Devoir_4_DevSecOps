'use strict';

var utils = require('../utils/writer.js');
var Racine = require('../service/RacineService');

module.exports.getRoot = function getRoot (req, res, next, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Racine.getRoot(aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};
