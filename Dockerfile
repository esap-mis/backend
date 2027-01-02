FROM eclipse-temurin:25 AS app-build
ENV RELEASE=25

WORKDIR /opt/build
COPY ./build/libs/*.jar ./application.jar

# Извлекаем слои
RUN java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:25-jre

ARG BUILD_PATH=/opt/build
WORKDIR /opt/workspace

# Копируем слои из билд-стейджа
COPY --from=app-build $BUILD_PATH/extracted/spring-boot-loader/ ./
COPY --from=app-build $BUILD_PATH/extracted/dependencies/ ./
COPY --from=app-build $BUILD_PATH/extracted/snapshot-dependencies/ ./
COPY --from=app-build $BUILD_PATH/extracted/application/ ./

# Используем официальный способ запуска
ENTRYPOINT ["java", "-jar", "application.jar"]

EXPOSE 5432
EXPOSE 8080