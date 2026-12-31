# ml_registry_client.TagsApi

All URIs are relative to */*

Method | HTTP request | Description
------------- | ------------- | -------------
[**list_tag_models**](TagsApi.md#list_tag_models) | **GET** /tags/{name}/models | Modeles associes a un tag (filtres, recherche, tri, pagination)
[**list_tags**](TagsApi.md#list_tags) | **GET** /tags | Liste des tags (recherche, tri, pagination)

# **list_tag_models**
> PageResponseModelPreview list_tag_models(name, q=q, framework=framework, tag=tag, owner=owner, min_downloads=min_downloads, max_downloads=max_downloads, published_after=published_after, published_before=published_before, metric=metric, min_score=min_score, max_score=max_score, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Modeles associes a un tag (filtres, recherche, tri, pagination)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.TagsApi()
name = 'name_example' # str | Nom du tag
q = 'q_example' # str | Recherche dans le nom et la description (insensible a la casse ; plusieurs mots = tous doivent apparaitre). Ex. : classification (optional)
framework = 'framework_example' # str | Un ou plusieurs frameworks separes par des virgules (pytorch, tensorflow, sklearn, xgboost, other). Ex. : pytorch,sklearn (optional)
tag = 'tag_example' # str | Un ou plusieurs tags separes par des virgules (au moins un des tags). Ex. : nlp,vision (optional)
owner = 'owner_example' # str | Id du proprietaire. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
min_downloads = 56 # int | Nombre minimal de telechargements. Ex. : 100 (optional)
max_downloads = 56 # int | Nombre maximal de telechargements. Ex. : 5000 (optional)
published_after = '2013-10-20' # date | Publies a partir de cette date (ISO 8601, incluse). Ex. : 2026-01-01 (optional)
published_before = '2013-10-20' # date | Publies jusqu'a cette date (ISO 8601, incluse). Ex. : 2026-12-31 (optional)
metric = 'metric_example' # str | Filtre par metrique : modeles ayant une evaluation de cette metrique (accuracy, f1, auc, rmse, mae), a combiner avec minScore / maxScore. Ex. : accuracy (optional)
min_score = 1.2 # float | Valeur minimale de la metrique (avec metric). Ex. : 0.9 (optional)
max_score = 1.2 # float | Valeur maximale de la metrique (avec metric), utile pour rmse / mae. Ex. : 0.5 (optional)
page = 56 # int | Numero de page (0 = premiere page). Incompatible avec offset. Ex. : 0 (optional)
offset = 56 # int | Decalage : nombre d'elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5 (optional)
limit = 56 # int | Nombre d'elements par page, entre 5 et 50 (20 par defaut). Ex. : 5 (optional)
sort = 'sort_example' # str | Tri : champs separes par des virgules, prefixe - pour un ordre decroissant (ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name (optional)
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)
format = 'format_example' # str | Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
if_none_match = 'if_none_match_example' # str | ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
accept_encoding = 'accept_encoding_example' # str | Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)

try:
    # Modeles associes a un tag (filtres, recherche, tri, pagination)
    api_response = api_instance.list_tag_models(name, q=q, framework=framework, tag=tag, owner=owner, min_downloads=min_downloads, max_downloads=max_downloads, published_after=published_after, published_before=published_before, metric=metric, min_score=min_score, max_score=max_score, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling TagsApi->list_tag_models: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **name** | **str**| Nom du tag | 
 **q** | **str**| Recherche dans le nom et la description (insensible a la casse ; plusieurs mots &#x3D; tous doivent apparaitre). Ex. : classification | [optional] 
 **framework** | **str**| Un ou plusieurs frameworks separes par des virgules (pytorch, tensorflow, sklearn, xgboost, other). Ex. : pytorch,sklearn | [optional] 
 **tag** | **str**| Un ou plusieurs tags separes par des virgules (au moins un des tags). Ex. : nlp,vision | [optional] 
 **owner** | **str**| Id du proprietaire. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 | [optional] 
 **min_downloads** | **int**| Nombre minimal de telechargements. Ex. : 100 | [optional] 
 **max_downloads** | **int**| Nombre maximal de telechargements. Ex. : 5000 | [optional] 
 **published_after** | **date**| Publies a partir de cette date (ISO 8601, incluse). Ex. : 2026-01-01 | [optional] 
 **published_before** | **date**| Publies jusqu&#x27;a cette date (ISO 8601, incluse). Ex. : 2026-12-31 | [optional] 
 **metric** | **str**| Filtre par metrique : modeles ayant une evaluation de cette metrique (accuracy, f1, auc, rmse, mae), a combiner avec minScore / maxScore. Ex. : accuracy | [optional] 
 **min_score** | **float**| Valeur minimale de la metrique (avec metric). Ex. : 0.9 | [optional] 
 **max_score** | **float**| Valeur maximale de la metrique (avec metric), utile pour rmse / mae. Ex. : 0.5 | [optional] 
 **page** | **int**| Numero de page (0 &#x3D; premiere page). Incompatible avec offset. Ex. : 0 | [optional] 
 **offset** | **int**| Decalage : nombre d&#x27;elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5 | [optional] 
 **limit** | **int**| Nombre d&#x27;elements par page, entre 5 et 50 (20 par defaut). Ex. : 5 | [optional] 
 **sort** | **str**| Tri : champs separes par des virgules, prefixe - pour un ordre decroissant (ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name | [optional] 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 
 **format** | **str**| Raccourci de negociation de contenu (sinon en-tete Accept) | [optional] 
 **if_none_match** | **str**| ETag d&#x27;une reponse precedente : 304 si la representation n&#x27;a pas change | [optional] 
 **accept_encoding** | **str**| Compression acceptee avec coefficients, ex. gzip;q&#x3D;0.5, deflate;q&#x3D;1 | [optional] 

### Return type

[**PageResponseModelPreview**](PageResponseModelPreview.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_tags**
> PageResponseObject list_tags(q=q, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Liste des tags (recherche, tri, pagination)

v1 : tableau de chaines (sujet du Devoir 1). v2 : objets {name, models, _links}. Tri : `name` (defaut), `-name`, `models` ou `-models` (nombre de modeles).

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.TagsApi()
q = 'q_example' # str | Le tag contient ce texte (optional)
page = 56 # int | Numero de page (0 = premiere page). Incompatible avec offset. Ex. : 0 (optional)
offset = 56 # int | Decalage : nombre d'elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5 (optional)
limit = 56 # int | Nombre d'elements par page, entre 5 et 50 (20 par defaut). Ex. : 5 (optional)
sort = 'sort_example' # str | Tri : champs separes par des virgules, prefixe - pour un ordre decroissant (ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name (optional)
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)
format = 'format_example' # str | Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
if_none_match = 'if_none_match_example' # str | ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
accept_encoding = 'accept_encoding_example' # str | Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)

try:
    # Liste des tags (recherche, tri, pagination)
    api_response = api_instance.list_tags(q=q, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling TagsApi->list_tags: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **q** | **str**| Le tag contient ce texte | [optional] 
 **page** | **int**| Numero de page (0 &#x3D; premiere page). Incompatible avec offset. Ex. : 0 | [optional] 
 **offset** | **int**| Decalage : nombre d&#x27;elements a sauter (pagination par decalage). Incompatible avec page. Ex. : 5 | [optional] 
 **limit** | **int**| Nombre d&#x27;elements par page, entre 5 et 50 (20 par defaut). Ex. : 5 | [optional] 
 **sort** | **str**| Tri : champs separes par des virgules, prefixe - pour un ordre decroissant (ex. -downloads,name) ou suffixe :asc / :desc (ex. downloads:desc). Ex. : -downloads,name | [optional] 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 
 **format** | **str**| Raccourci de negociation de contenu (sinon en-tete Accept) | [optional] 
 **if_none_match** | **str**| ETag d&#x27;une reponse precedente : 304 si la representation n&#x27;a pas change | [optional] 
 **accept_encoding** | **str**| Compression acceptee avec coefficients, ex. gzip;q&#x3D;0.5, deflate;q&#x3D;1 | [optional] 

### Return type

[**PageResponseObject**](PageResponseObject.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

