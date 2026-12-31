'use strict';

var utils = require('../utils/writer.js');
var Models = require('../service/ModelsService');

module.exports.createModel = function createModel (req, res, next, body, lang, aPIVersion, acceptLanguage) {
  Models.createModel(body, lang, aPIVersion, acceptLanguage)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.deleteModel = function deleteModel (req, res, next, id, aPIVersion, acceptLanguage, lang) {
  Models.deleteModel(id, aPIVersion, acceptLanguage, lang)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.getModel = function getModel (req, res, next, id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Models.getModel(id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listModelEvaluations = function listModelEvaluations (req, res, next, id, q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Models.listModelEvaluations(id, q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listModels = function listModels (req, res, next, q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Models.listModels(q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.updateModel = function updateModel (req, res, next, body, lang, id, aPIVersion, acceptLanguage) {
  Models.updateModel(body, lang, id, aPIVersion, acceptLanguage)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};
