FROM amazoncorretto:17.0.7-alpine
ARG APPLICATION_USER=appuser
RUN adduser --no-create-home -u 1000 -D $APPLICATION_USER

# Configure working directory
RUN mkdir /app && \
    chown -R $APPLICATION_USER /app

COPY script.sh /app/script.sh
RUN chmod +x /app/script.sh
RUN chown 1000:1000 /app/script.sh

USER 1000

COPY --chown=1000:1000 ../target/*.jar /app/app.jar
WORKDIR /app

ENTRYPOINT ["java","-jar","app.jar"]
