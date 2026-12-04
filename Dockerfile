# Packages the jar Maven already built and tested into an image. Nothing is compiled here, so you ship exactly what was tested.
# Build the jar first with ./mvnw clean package (CI does this in the build job).

# Stage 1: splits the jar into layers. This stage isn't part of the final image.
# Starts from Java 21 (JRE only) on Ubuntu 26.04 ("resolute"), and names this stage "extract".
FROM eclipse-temurin:21-jre-resolute AS extract
# Sets the folder the next commands run in (Docker creates it).
WORKDIR /workspace

# Copies the built jar in as application.jar (fails if target/ has none).
# Build with "clean package", so target/ holds only one jar and Docker can't pick an old one.
COPY target/*.jar application.jar

# Runs the jar in Spring Boot's "tools" mode to split it into folders under extracted/ (libraries, loader, snapshots, your code).
# This lets a new version ship only the small folder with your code.
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

# Stage 2: the image that runs. It has only Java (JRE) and the app, no JDK, Maven or source code, so it's smaller and safer.
# Starts from the same Java 21 base image.
FROM eclipse-temurin:21-jre-resolute
# Sets the folder the app runs from (Docker creates it).
WORKDIR /application

# Creates a system group and user named "spring" with no home folder, so the app doesn't have to run as root.
RUN groupadd --system spring && useradd --system --gid spring --no-create-home spring
# Switches to that user for everything after this, so someone who breaks into the app doesn't get root.
USER spring

# The next 4 lines copy the folders from stage 1, from least to most often changed, so a code change only rebuilds and uploads the last one.
# Copies the libraries (the biggest folder, rarely changes).
COPY --from=extract /workspace/extracted/dependencies/ ./
# Copies Spring Boot's loader (empty for this jar).
COPY --from=extract /workspace/extracted/spring-boot-loader/ ./
# Copies SNAPSHOT libraries (empty, you have none).
COPY --from=extract /workspace/extracted/snapshot-dependencies/ ./
# Copies your code, packed in a small application.jar that points to the libraries (changes most often).
COPY --from=extract /workspace/extracted/application/ ./

# Documents that the app listens on port 8080. It doesn't open the port by itself (compose.yaml does that).
EXPOSE 8080
# Starts the app when the container starts. This form makes Java the main process, so Docker can stop it cleanly.
ENTRYPOINT ["java", "-jar", "application.jar"]
