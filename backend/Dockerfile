FROM maven:3.8.8-eclipse-temurin-8 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -B -Dmaven.test.skip=true package && mvn -B dependency:copy -Dartifact=mysql:mysql-connector-java:5.1.45 -DoutputDirectory=/build/lib

FROM tomcat:8.5-jre8-temurin-jammy
COPY --from=build /build/lib/mysql-connector-java-5.1.45.jar /usr/local/tomcat/lib/
COPY docker/Eatsily.xml /usr/local/tomcat/conf/Catalina/localhost/Eatsily.xml
COPY --from=build /build/target/Eatsily.war /usr/local/tomcat/webapps/Eatsily.war
COPY db/seed-images/*.jpg /opt/eatsily/seed-images/
EXPOSE 8080
CMD ["sh", "-c", "mkdir -p /root/.eatsily/uploads && cp -n /opt/eatsily/seed-images/* /root/.eatsily/uploads/ ; exec catalina.sh run"]

