# ml_registry_client.RacineApi

All URIs are relative to */*

Method | HTTP request | Description
------------- | ------------- | -------------
[**get_root**](RacineApi.md#get_root) | **GET** / | Point d&#x27;entree : message, commit deploye, version d&#x27;API et (v2) liens vers les collections

# **get_root**
> dict(str, object) get_root(api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)

Point d'entree : message, commit deploye, version d'API et (v2) liens vers les collections

### Example
```python
from __future__ import print_function
import time
import ml_registry_client
from ml_registry_client.rest import ApiException
from pprint import pprint

# create an instance of the API class
api_instance = ml_registry_client.RacineApi()
api_version = '1' # str | Version de l'API (technique 2). Ignore si l'URL commence par /v1 ou /v2. (optional) (default to 1)
accept_language = 'accept_language_example' # str | Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q=0.5) (optional)
lang = 'lang_example' # str | Langue (prioritaire sur Accept-Language) : fr ou en (optional)
format = 'format_example' # str | Raccourci de negociation de contenu (sinon en-tete Accept) (optional)
if_none_match = 'if_none_match_example' # str | ETag d'une reponse precedente : 304 si la representation n'a pas change (optional)
accept_encoding = 'accept_encoding_example' # str | Compression acceptee avec coefficients, ex. gzip;q=0.5, deflate;q=1 (optional)

try:
    # Point d'entree : message, commit deploye, version d'API et (v2) liens vers les collections
    api_response = api_instance.get_root(api_version=api_version, accept_language=accept_language, lang=lang, format=format, if_none_match=if_none_match, accept_encoding=accept_encoding)
    pprint(api_response)
except ApiException as e:
    print("Exception when calling RacineApi->get_root: %s\n" % e)
```

### Parameters

Name | Type | Description  | Notes
------------- | ------------- | ------------- | -------------
 **api_version** | **str**| Version de l&#x27;API (technique 2). Ignore si l&#x27;URL commence par /v1 ou /v2. | [optional] [default to 1]
 **accept_language** | **str**| Langue des messages et des dates, coefficients q acceptes (ex. fr, en;q&#x3D;0.5) | [optional] 
 **lang** | **str**| Langue (prioritaire sur Accept-Language) : fr ou en | [optional] 
 **format** | **str**| Raccourci de negociation de contenu (sinon en-tete Accept) | [optional] 
 **if_none_match** | **str**| ETag d&#x27;une reponse precedente : 304 si la representation n&#x27;a pas change | [optional] 
 **accept_encoding** | **str**| Compression acceptee avec coefficients, ex. gzip;q&#x3D;0.5, deflate;q&#x3D;1 | [optional] 

### Return type

**dict(str, object)**

### Authorization

No authorization required

### HTTP request headers

 - **Content-Type**: Not defined
 - **Accept**: application/json, application/xml

[[Back to top]](#) [[Back to API list]](../README.md#documentation-for-api-endpoints) [[Back to Model list]](../README.md#documentation-for-models) [[Back to README]](../README.md)

