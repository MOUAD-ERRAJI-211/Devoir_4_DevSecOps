# ml_registry_client.UsersApi

All URIs are relative to */*

Method | HTTP request | Description
------------- | ------------- | -------------
[**create_user**](UsersApi.md#create_user) | **POST** /users | Creer un utilisateur (firstName, lastName, email obligatoires)
[**delete_user**](UsersApi.md#delete_user) | **DELETE** /users/{id} | Supprimer un utilisateur (ses modeles et evaluations sont supprimes)
[**get_user**](UsersApi.md#get_user) | **GET** /users/{id} | Donnees completes d&#x27;un utilisateur
[**list_user_evaluations**](UsersApi.md#list_user_evaluations) | **GET** /users/{id}/evaluations | Evaluations publiees par un utilisateur (filtres, recherche, tri, pagination)
[**list_user_models**](UsersApi.md#list_user_models) | **GET** /users/{id}/models | Modeles d&#x27;un utilisateur (filtres, recherche, tri, pagination)
[**list_users**](UsersApi.md#list_users) | **GET** /users | Liste des utilisateurs (filtres, recherche, tri, pagination)
[**update_user**](UsersApi.md#update_user) | **PATCH** /users/{id} | Modifier un utilisateur (champs envoyes seulement, email interdit)

# **create_user**
> UserFull create_user(body, api_version=api_version, accept_language=accept_language, lang=lang)

Creer un utilisateur (firstName, lastName, email obligatoires)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
body = ml_registry_client.UserCreate() # UserCreate | 
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)

try:
    # Creer un utilisateur (firstName, lastName, email obligatoires)
    api_response = api_instance.create_user(body, api_version=api_version, accept_language=accept_language, lang=lang)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->create_user: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**UserCreate**](UserCreate.md)|  | 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 

### Return type

[**UserFull**](UserFull.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **delete_user**
> IdResponse delete_user(id, api_version=api_version, accept_language=accept_language, lang=lang)

Supprimer un utilisateur (ses modeles et evaluations sont supprimes)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
id = 'id_example' # str | 
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)

try:
    # Supprimer un utilisateur (ses modeles et evaluations sont supprimes)
    api_response = api_instance.delete_user(id, api_version=api_version, accept_language=accept_language, lang=lang)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->delete_user: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 

### Return type

[**IdResponse**](IdResponse.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **get_user**
> UserFull get_user(id, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Donnees completes d'un utilisateur

Reponse conditionnelle (ETag / If-None-Match, Last-Modified / If-Modified-Since).

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
id = 'id_example' # str | 
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)
format = 'format_example' # str | Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
if_none_match = 'if_none_match_example' # str | ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
accept_encoding = 'accept_encoding_example' # str | Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)

try:
    # Donnees completes d'un utilisateur
    api_response = api_instance.get_user(id, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->get_user: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**|  | 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 
 **format** | **str**| Raccourci de negociation de contenu (sinon en-tete Accept) | [optional] 
 **if_none_match** | **str**| ETag d&#x27;une reponse precedente : 304 si la representation n&#x27;a pas change | [optional] 
 **accept_encoding** | **str**| Compression acceptee avec coefficients, ex. gzip;q&#x3D;0.5, deflate;q&#x3D;1 | [optional] 

### Return type

[**UserFull**](UserFull.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_user_evaluations**
> PageResponseEvaluationView list_user_evaluations(id, q=q, metric=metric, min_value=min_value, max_value=max_value, dataset=dataset, author=author, model=model, published_after=published_after, published_before=published_before, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Evaluations publiees par un utilisateur (filtres, recherche, tri, pagination)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
id = 'id_example' # str | Id de l'utilisateur
q = 'q_example' # str | Recherche dans le nom du jeu de donnees et le commentaire. Ex. : test (optional)
metric = 'metric_example' # str | Une ou plusieurs metriques separees par des virgules (accuracy, f1, auc, rmse, mae). Ex. : accuracy,f1 (optional)
min_value = 1.2 # float | Valeur minimale. Ex. : 0.85 (optional)
max_value = 1.2 # float | Valeur maximale. Ex. : 1 (optional)
dataset = 'dataset_example' # str | Le nom du jeu de donnees contient ce texte. Ex. : Oxford (optional)
author = 'author_example' # str | Id de l'auteur. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
model = 'model_example' # str | Id du modele evalue. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 (optional)
published_after = '2013-10-20' # date | Publiees a partir de cette date (ISO 8601). Ex. : 2026-01-01 (optional)
published_before = '2013-10-20' # date | Publiees jusqu'a cette date (ISO 8601). Ex. : 2026-12-31 (optional)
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
    # Evaluations publiees par un utilisateur (filtres, recherche, tri, pagination)
    api_response = api_instance.list_user_evaluations(id, q=q, metric=metric, min_value=min_value, max_value=max_value, dataset=dataset, author=author, model=model, published_after=published_after, published_before=published_before, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->list_user_evaluations: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**| Id de l&#x27;utilisateur | 
 **q** | **str**| Recherche dans le nom du jeu de donnees et le commentaire. Ex. : test | [optional] 
 **metric** | **str**| Une ou plusieurs metriques separees par des virgules (accuracy, f1, auc, rmse, mae). Ex. : accuracy,f1 | [optional] 
 **min_value** | **float**| Valeur minimale. Ex. : 0.85 | [optional] 
 **max_value** | **float**| Valeur maximale. Ex. : 1 | [optional] 
 **dataset** | **str**| Le nom du jeu de donnees contient ce texte. Ex. : Oxford | [optional] 
 **author** | **str**| Id de l&#x27;auteur. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 | [optional] 
 **model** | **str**| Id du modele evalue. Ex. : 65f1c2a9e4b0a1b2c3d4e5f6 | [optional] 
 **published_after** | **date**| Publiees a partir de cette date (ISO 8601). Ex. : 2026-01-01 | [optional] 
 **published_before** | **date**| Publiees jusqu&#x27;a cette date (ISO 8601). Ex. : 2026-12-31 | [optional] 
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

[**PageResponseEvaluationView**](PageResponseEvaluationView.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **list_user_models**
> PageResponseModelPreview list_user_models(id, q=q, framework=framework, tag=tag, owner=owner, min_downloads=min_downloads, max_downloads=max_downloads, published_after=published_after, published_before=published_before, metric=metric, min_score=min_score, max_score=max_score, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Modeles d'un utilisateur (filtres, recherche, tri, pagination)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
id = 'id_example' # str | Id de l'utilisateur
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
    # Modeles d'un utilisateur (filtres, recherche, tri, pagination)
    api_response = api_instance.list_user_models(id, q=q, framework=framework, tag=tag, owner=owner, min_downloads=min_downloads, max_downloads=max_downloads, published_after=published_after, published_before=published_before, metric=metric, min_score=min_score, max_score=max_score, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->list_user_models: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **id** | **str**| Id de l&#x27;utilisateur | 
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

# **list_users**
> PageResponseUserPreview list_users(q=q, title=title, organization=organization, country=country, registered_after=registered_after, registered_before=registered_before, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Liste des utilisateurs (filtres, recherche, tri, pagination)

Par defaut : tri par date d'inscription decroissante. Exemples : `?q=salma`, `?title=dr,miss&sort=lastName`, `?country=maroc`.

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
q = 'q_example' # str | Recherche dans le prenom, le nom, l'email et l'organisation. Ex. : salma (optional)
title = 'title_example' # str | Une ou plusieurs civilites separees par des virgules (mr, miss, dr). Ex. : dr,miss (optional)
organization = 'organization_example' # str | L'organisation contient ce texte. Ex. : INPT (optional)
country = 'country_example' # str | Pays (champ location.country, insensible a la casse). Ex. : Maroc (optional)
registered_after = '2013-10-20' # date | Inscrits a partir de cette date (ISO 8601). Ex. : 2026-01-01 (optional)
registered_before = '2013-10-20' # date | Inscrits jusqu'a cette date (ISO 8601). Ex. : 2026-12-31 (optional)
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
    # Liste des utilisateurs (filtres, recherche, tri, pagination)
    api_response = api_instance.list_users(q=q, title=title, organization=organization, country=country, registered_after=registered_after, registered_before=registered_before, page=page, offset=offset, limit=limit, sort=sort, api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->list_users: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **q** | **str**| Recherche dans le prenom, le nom, l&#x27;email et l&#x27;organisation. Ex. : salma | [optional] 
 **title** | **str**| Une ou plusieurs civilites separees par des virgules (mr, miss, dr). Ex. : dr,miss | [optional] 
 **organization** | **str**| L&#x27;organisation contient ce texte. Ex. : INPT | [optional] 
 **country** | **str**| Pays (champ location.country, insensible a la casse). Ex. : Maroc | [optional] 
 **registered_after** | **date**| Inscrits a partir de cette date (ISO 8601). Ex. : 2026-01-01 | [optional] 
 **registered_before** | **date**| Inscrits jusqu&#x27;a cette date (ISO 8601). Ex. : 2026-12-31 | [optional] 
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

[**PageResponseUserPreview**](PageResponseUserPreview.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

# **update_user**
> UserFull update_user(body, id, api_version=api_version, accept_language=accept_language, lang=lang)

Modifier un utilisateur (champs envoyes seulement, email interdit)

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.UsersApi()
body = ml_registry_client.UserUpdate() # UserUpdate | 
id = 'id_example' # str | 
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)

try:
    # Modifier un utilisateur (champs envoyes seulement, email interdit)
    api_response = api_instance.update_user(body, id, api_version=api_version, accept_language=accept_language, lang=lang)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling UsersApi->update_user: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **body** | [**UserUpdate**](UserUpdate.md)|  | 
 **id** | **str**|  | 
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 

### Return type

[**UserFull**](UserFull.md)

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: application/json
 - **Accept**: application/json, application/xml, text/csv

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

