# 1. Pega um Linux levíssimo já com o Java 21
FROM eclipse-temurin:21-jre

# 2. Instala o Ghostscript dentro desse Linux
RUN apt-get update && apt-get install -y --fix-missing ghostscript && rm -rf /var/lib/apt/lists/*
# 3. Define a pasta de trabalho dentro do container
WORKDIR /app

# 4. Copia a nossa API compilada para dentro do container
COPY target/*.jar api-pdf.jar

# 5. Avisa qual porta vamos usar
EXPOSE 9090

# 6. O comando que liga a API
ENTRYPOINT ["java", "-jar", "api-pdf.jar"]