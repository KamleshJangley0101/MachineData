														GLOBAL DATA GATEWAY - ECOMMERCE

 Versions:
 Java 	: 1.7
 Maven 	: 3.2.5
 Tomcat : 8.0.21 (Embedded - No need to download)
 ::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::

 Maven configuration updates to bypass proxy:

 update C:\Users\<USER_ID>\.m2\settings.xml with these values
 <?xml version="1.0" encoding="UTF-8"?>
 <settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">
	<proxies>
		<proxy>
		  <active>true</active>
		  <protocol>http</protocol>
		  <host>proxysg.oshkoshglobal.com</host>
		  <port>8080</port>
		  <nonProxyHosts>localhost</nonProxyHosts>
		</proxy>
	</proxies>
 </settings>

 :::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
 Install MQ jars: 
 mvn install:install-file -DgroupId=com.ibm.mq -DartifactId=com.ibm.mqjms -Dversion=7.0.1.3 -Dfile=c:\IBM\MQ\java\lib\com.ibm.mqjms.jar -Dpackaging=jar -Dgenerate-pom=true
 mvn install:install-file -DgroupId=com.ibm.mq -DartifactId=com.ibm.mq.jmqi -Dversion=7.0.1.3 -Dfile=c:\IBM\MQ\java\lib\com.ibm.mq.jmqi.jar -Dpackaging=jar -Dgenerate-pom=true
 mvn install:install-file -DgroupId=com.ibm -DartifactId=disthub2 -Dversion=6.1.0 -Dfile=c:\IBM\MQ\java\lib\dhbcore.jar -Dpackaging=jar -Dgenerate-pom=true

 -- DB2 JAR files
mvn install:install-file -Dfile=db2jcc.jar -DgroupId=com.ibm.db2 -DartifactId=db2jcc -Dversion=10.5 -Dpackaging=jar
mvn install:install-file -Dfile=db2jcc_license_cu.jar -DgroupId=com.ibm.db2 -DartifactId=db2jcc_license -Dversion=10.5 -Dpackaging=jar
mvn install:install-file -Dfile=db2jcc4.jar -DgroupId=com.ibm.db2 -DartifactId=db2jcc4 -Dversion=10.5 -Dpackaging=jar
mvn install:install-file -Dfile=db2java.jar -DgroupId=com.ibm.db2 -DartifactId=db2java -Dversion=10.5 -Dpackaging=jar

 Install DB2 jars:
 TODO:

 How to run the application
 - From MyEclipse
    - Import Gateway Ecommerce Project into Eclipse -> File Import Existing Maven Projects
	- Right-click on project and Maven --> Update Project (Downloads all dependency jars for the project)
	- Run
	- Project starts embedded Tomcat Server and runs the app on port 8082
	- If everything works fine, you should be able see response for URL : http://localhost:8086/ecommerce/status
 - From Command line
 	- Add JAVA_HOME and MAVEN_HOME to environment variables and their bin directories to PATH
	- To update project dependencies, go to project folder, run command: mvn clean install	
    - To run application, run command : mvn spring-boot:run
    
  :::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
  
  Deploy on Websphere (8.5 with Java 7) (DEV/ TEST/ PRODUCTION)
  - From Command line, on project folder, run command : mvn clean package
  - The above command will generate war file under project/target folder with following name `gateway-ecommerce-1.0.0-SNAPSHOT.war` (version and name configured in pom.xml)
  - On Websphere server, add env.properties and logback.xml to a config folder and add it to the classpath
  - NOTE: application.properties file is required only to run the project as Spring Boot App during development

::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
SQLServer:
Account: FLEET_USER
OLESQLSD (DEV): sT47zxCg$^AtKFZL
OLESQLST (TEST): FwK3m%LEW?LQedTk
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::

How to generate api docs for an application 
- From apidocs workspace run following commands to generate apidocs in webapp folder
cd c:\workspaces\stsGatewayDev
c:\workspaces\stsGatewayDev>apidoc -i gateway-machine-data/ -o gateway-apidocs\src\main\webapp\machine
