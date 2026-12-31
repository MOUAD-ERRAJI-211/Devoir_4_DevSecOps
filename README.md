# Registre de modèles ML : API REST v2 (Devoir 3) et pipeline CI/CD (Devoir 2)

API REST d'un registre de modèles de Machine Learning (Java 17 / Spring Boot 4), enrichie au Devoir 3 et construite puis déployée automatiquement par le pipeline GitHub Actions du Devoir 2 à chaque push sur `main`.

- **Binôme :** Mouad Erraji, Abdelaziz Lahder (Master Data et IA, INPT, 2026-2027)
- **Module :** Développement d'APIs et SDLC (Prof. Driss Allaki)
- **Rapports :** [`REST_API_V2_ERRAJI_LAHDER.pdf`](REST_API_V2_ERRAJI_LAHDER.pdf) (Devoir 3), [`CICD_ERRAJI_LAHDER.pdf`](CICD_ERRAJI_LAHDER.pdf) (Devoir 2)
- **Image :** `ghcr.io/mouad-erraji-211/devoir_2_pipeline_ci-cd`

## Devoir 3 : amélioration de l'API REST

| Fonctionnalité | Mise en œuvre | Essai |
|---|---|---|
| Pagination, tri, filtres, recherche | `page`/`limit` ou `offset`/`limit`, `sort=-downloads,name` ou `downloads:desc`, filtres par ressource (JPA Specifications), `q=` ; en-têtes `X-Total-Count` et `Link` | `GET /models?framework=pytorch&minDownloads=1000&sort=-downloads&page=0&limit=5` |
| Versionnement (2 techniques) | chemin `/v1`, `/v2` et en-tête `API-Version` ; sans version : v1 (contrat du Devoir 1) | `GET /v2/models`, `GET /models` + `API-Version: 2` |
| Négociation de contenu | JSON, XML, CSV avec coefficients `q` (`Accept`), raccourci `?format=` ; 406 sinon | `Accept: text/csv;q=0.5, application/xml;q=0.9` |
| CORS | origines de `app.cors.allowed-origins` (variable `CORS_ALLOWED_ORIGINS`), en-têtes exposés | preflight depuis `http://localhost:5173` |
| Cache | `Cache-Control`, `Expires`, `ETag` faible, `Last-Modified`, `Vary` ; 304 sur `If-None-Match` / `If-Modified-Since` ; `no-store` sur les écritures | `GET /models/{id}` puis `If-None-Match` |
| Compression | gzip et deflate selon `Accept-Encoding` et ses coefficients | `Accept-Encoding: gzip;q=0.5, deflate;q=1` |
| i18n et dates | `?lang=` ou `Accept-Language` (fr / en) : messages, titres de liens, en-têtes CSV, format des dates | `GET /models/{id}?lang=fr` |
| HATEOAS (niveau 3) | `_links` (href, verbe, titre) sur chaque ressource v2, point d'entrée `/v2/` | `GET /v2/` |
| Documentation | Swagger UI sur `/docs`, spécification OpenAPI 3.0 dans [`docs/openapi.json`](docs/openapi.json) | http://localhost:8080/docs |
| Swagger Codegen | serveur Node.js généré dans [`codegen/nodejs-server`](codegen/nodejs-server) | voir ci-dessous |
| Bonus : application web | Vue 3 + Vite dans [`web/`](web), consomme la v2 en suivant les liens | voir ci-dessous |
| Bonus : GraphQL | `/graphql` (requêtes, mutations, abonnements WebSocket), GraphiQL sur `/graphiql`, client dans [`graphql-client/`](graphql-client) | voir ci-dessous |

### Essayer

```bash
./mvnw spring-boot:run                      # API sur http://localhost:8080 (H2, données de démonstration)

# collection Postman : postman/ML_Model_Registry_v2.postman_collection.json
npx newman run postman/ML_Model_Registry_v2.postman_collection.json -e postman/Devoir3_Local.postman_environment.json

# application web (bonus)
cd web && npm install && npm run dev        # http://localhost:5173

# client GraphQL (bonus)
cd graphql-client && npm install
npm run demo                                # requête, mutations, abonnements
npm run fetching                            # sur- et sous-récupération REST comparées à GraphQL

# Swagger Codegen : serveur Node.js généré depuis la spécification
java -jar swagger-codegen-cli-3.0.86.jar generate -i docs/openapi.json -l nodejs-server -o codegen/nodejs-server
cd codegen/nodejs-server && npm start       # http://localhost:8083/docs
```

Avec l'API déployée par le pipeline, remplacer 8080 par 8090 (environnement Postman `Devoir3_Deploye`, `API=http://localhost:8090 npm run demo`).

# Devoir 2 : pipeline CI/CD

## Pipeline (`.github/workflows/ci-cd.yml`)

```
push sur main ──> 1. Build ──> 2. Packaging ──> 3. Déploiement
                  (ubuntu)      (ubuntu)          (runner auto-hébergé + Docker)
```

| Job | Rôle |
|---|---|
| **Build** | Java 17 + cache Maven, `./mvnw -B verify` : compilation, 24 tests JUnit (Devoirs 1 et 3), jar. Un échec arrête le pipeline. |
| **Packaging** | Image Docker (Dockerfile multi-étapes) poussée sur GitHub Container Registry avec les tags `sha-<7 caractères>`, `<sha complet>` et `latest`. |
| **Déploiement** | Sur un runner auto-hébergé (PC Windows avec Docker Desktop) : `docker compose pull` puis `up --wait` de l'API et de PostgreSQL, puis vérification que `GET /` renvoie la version du commit. |

## Secrets

Aucun mot de passe, jeton ou clé dans le dépôt :

| Secret | Usage |
|---|---|
| `GITHUB_TOKEN` | fourni automatiquement par GitHub Actions : push (packaging) et pull (déploiement) de l'image sur ghcr.io |
| `POSTGRES_PASSWORD` | secret du dépôt (*Settings → Secrets and variables → Actions*) : mot de passe de la base, passé à Docker Compose |

## Fichiers

| Fichier | Contenu |
|---|---|
| `Dockerfile` | build Maven (JDK 17) puis image d'exécution `eclipse-temurin:17-jre`, utilisateur non-root, HEALTHCHECK, version = commit (`GIT_SHA`) |
| `docker-compose.yml` | services `db` (postgres:16, volume, healthcheck) et `api` (image du registre, port 8090) |
| `src/main/resources/application-prod.properties` | profil `prod` : connexion PostgreSQL à partir des variables d'environnement |

## Installer le runner auto-hébergé

*Settings → Actions → Runners → New self-hosted runner* (Windows x64), puis dans `C:\actions-runner` :

```powershell
.\config.cmd --url https://github.com/MOUAD-ERRAJI-211/Devoir_2_Pipeline_CI-CD --token <jeton affiché par GitHub> --labels docker
.\run.cmd
```

Docker Desktop doit être démarré. Le job de déploiement cible `runs-on: [self-hosted, windows, docker]`.

## Vérifier le déploiement

```bash
curl http://localhost:8090/
# {"message":"ML Model Registry API","version":"<sha du commit>","docs":"/docs"}
docker compose -p mlregistry ps
```

L'API déployée est celle du Devoir 3 : routes `/users`, `/models`, `/evaluations`, `/tags` en v1 et en v2, GraphQL sur `/graphql`, Swagger sur `/docs`.

## Lancer en local sans Docker

```bash
./mvnw spring-boot:run      # base H2 en mémoire, http://localhost:8080
./mvnw test
```

<!-- demo Devoir 4 : push de documentation seule -->
