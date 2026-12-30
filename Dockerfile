# Demo deployment: Tomcat 9 and Java DB (Derby) in one container. Data is reset whenever the container restarts.
FROM tomcat:9.0-jdk8-temurin

ENV M2=https://repo1.maven.org/maven2 DERBY=10.14.2.0
RUN mkdir -p /opt/derby /opt/app /tmp/classes /usr/local/tomcat/webapps/ROOT/WEB-INF/lib
ADD $M2/org/apache/derby/derby/$DERBY/derby-$DERBY.jar /opt/derby/derby.jar
ADD $M2/org/apache/derby/derbynet/$DERBY/derbynet-$DERBY.jar /opt/derby/derbynet.jar
ADD $M2/org/apache/derby/derbyclient/$DERBY/derbyclient-$DERBY.jar /opt/derby/derbyclient.jar
ADD $M2/org/apache/derby/derbytools/$DERBY/derbytools-$DERBY.jar /opt/derby/derbytools.jar
ADD $M2/javax/servlet/jstl/1.2/jstl-1.2.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/jstl-1.2.jar

COPY web/ /usr/local/tomcat/webapps/ROOT/
COPY src/java/ /tmp/src/
RUN mkdir -p /usr/local/tomcat/webapps/ROOT/WEB-INF/classes \
 && javac -encoding UTF-8 -cp /usr/local/tomcat/lib/servlet-api.jar -d /usr/local/tomcat/webapps/ROOT/WEB-INF/classes $(find /tmp/src -name '*.java') \
 && cp /opt/derby/derbyclient.jar /usr/local/tomcat/webapps/ROOT/WEB-INF/lib/

COPY database.sql /opt/app/
COPY docker/start.sh /opt/app/
RUN sed -i 's/\r$//' /opt/app/start.sh

CMD ["sh", "/opt/app/start.sh"]
