'use strict';

var utils = require('../utils/writer.js');
var Users = require('../service/UsersService');

module.exports.createUser = function createUser (req, res, next, body, lang, aPIVersion, acceptLanguage) {
  Users.createUser(body, lang, aPIVersion, acceptLanguage)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.deleteUser = function deleteUser (req, res, next, id, aPIVersion, acceptLanguage, lang) {
  Users.deleteUser(id, aPIVersion, acceptLanguage, lang)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.getUser = function getUser (req, res, next, id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Users.getUser(id, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listUserEvaluations = function listUserEvaluations (req, res, next, id, q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Users.listUserEvaluations(id, q, metric, minValue, maxValue, dataset, author, model, publishedAfter, publishedBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listUserModels = function listUserModels (req, res, next, id, q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Users.listUserModels(id, q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listUsers = function listUsers (req, res, next, q, title, organization, country, registeredAfter, registeredBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Users.listUsers(q, title, organization, country, registeredAfter, registeredBefore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.updateUser = function updateUser (req, res, next, body, lang, id, aPIVersion, acceptLanguage) {
  Users.updateUser(body, lang, id, aPIVersion, acceptLanguage)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};
