# Image de l'API "registre de modeles ML" (Spring Boot, Java 17)
# Construction en deux etapes : un JDK + Maven pour compiler, puis un simple JRE pour executer.

# ---------- 1. Build : compile le projet et produit le jar ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
# Les dependances d'abord : cette couche reste en cache tant que pom.xml ne change pas
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Les tests ont deja ete executes par le job "build" du pipeline
RUN mvn -B -q -DskipTests package

# ---------- 2. Execution : image legere avec seulement le JRE et le jar ----------
# Devoir 4 : base Alpine au lieu d'Ubuntu. Le scan Trivy de l'image Ubuntu (eclipse-temurin:17-jre)
# trouvait 240 vulnerabilites de l'OS dont 165 au-dessus du seuil CVSS 5 ; la base Alpine n'en a aucune
# et l'image passe de 705 Mo a 416 Mo. "apk upgrade" applique les correctifs publies depuis la base.
FROM eclipse-temurin:17-jre-alpine
# Commit d'origine, passe par le pipeline (--build-arg GIT_SHA=...) et affiche sur GET /
ARG GIT_SHA=dev
ENV APP_VERSION=${GIT_SHA} \
    SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"
LABEL org.opencontainers.image.revision=${GIT_SHA}

# hadolint ignore=DL3018
RUN apk upgrade --no-cache \
 && addgroup -S -g 1001 appuser \
 && adduser -S -u 1001 -G appuser appuser

WORKDIR /app
COPY --from=build /build/target/ml-model-registry-*.jar app.jar
# Utilisateur non-root
USER appuser

EXPOSE 8080
HEALTHCHECK --interval=15s --timeout=5s --start-period=40s --retries=5 \
    CMD wget -q -O /dev/null http://127.0.0.1:8080/ || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
