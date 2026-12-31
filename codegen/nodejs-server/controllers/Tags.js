'use strict';

var utils = require('../utils/writer.js');
var Tags = require('../service/TagsService');

module.exports.listTagModels = function listTagModels (req, res, next, name, q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Tags.listTagModels(name, q, framework, tag, owner, minDownloads, maxDownloads, publishedAfter, publishedBefore, metric, minScore, maxScore, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};

module.exports.listTags = function listTags (req, res, next, q, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding) {
  Tags.listTags(q, page, offset, limit, sort, aPIVersion, acceptLanguage, lang, format, ifNoneMatch, acceptEncoding)
    .then(function (response) {
      utils.writeJson(res, response);
    })
    .catch(function (response) {
      utils.writeJson(res, response);
    });
};
