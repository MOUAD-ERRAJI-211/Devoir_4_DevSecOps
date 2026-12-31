'use strict';

var utils = require('../utils/writer.js');
var Evaluations = require('../service/EvaluationsService');

module.exports.createEvaluation = function createEvaluation (req, res, next, body, lang, aPIVersion, acceptLanguage) {
  Evaluations.createEvaluation(body, lang, aPIVersion, acceptLanguage)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.deleteEvaluation = function deleteEvaluation (req, res, next, id, aPIVersion, acceptLanguage, lang) {
  Evaluations.deleteEvaluation(id, aPIVersion, acceptLanguage, lang)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.getEvaluation = function getEvaluation (req, res, next, id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Evaluations.getEvaluation(id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listEvaluations = function listEvaluations (req, res, next, q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Evaluations.listEvaluations(q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};
