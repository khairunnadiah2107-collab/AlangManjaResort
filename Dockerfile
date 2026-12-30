# Demo deployment: Tomcat 9 with a PostgreSQL (Neon) database. Set DATABASE_URL in Render.
FROM tomcat:9.0-jdk8-temurin

ENV M2=https://repo1.maven.org/maven2
ADD $M2/org/postgresql/postgresql/42.7.4/postgresql-42.7.4.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/postgresql.jar
ADD $M2/javax/servlet/jstl/1.2/jstl-1.2.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/jstl-1.2.jar

COPY web/ /usr/local/tomcat/webapps/ROOT/
COPY src/java/ /tmp/src/
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
 && javac -encoding UTF-8 -cp /usr/local/tomcat/lib/servlet-api.jar -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes $(find /tmp/src -name '*.java') \
 && cp /tmp/src/schema-postgres.sql /usr/local/tomcat/webapps/ROOT/WEB-INF/classes/

CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && exec catalina.sh run"]
