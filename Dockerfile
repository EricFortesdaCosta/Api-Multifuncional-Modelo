# Etapa 1: Usar uma imagem base do Java 17 otimizada para produção.
FROM eclipse-temurin:17-jre-jammy

# Etapa 2: Definir o diretório de trabalho dentro do contêiner.
WORKDIR /app

# Etapa 3: Copiar o JAR "gordo" que contém TUDO (código, dependências e a chave).
# O nome do JAR deve corresponder ao que está na sua pasta 'target'.
COPY target/api-Mercato-*.jar app.jar

# Etapa 4: Expor a porta que a aplicação usa.
EXPOSE 8080

# Etapa 5: O comando para iniciar a API.
CMD ["java", "-jar", "app.jar"]
