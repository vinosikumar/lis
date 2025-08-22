@echo off
mvn clean verify sonar:sonar ^
  -Dsonar.projectKey=Testbase_service ^
  -Dsonar.projectName='Testbase_service' ^
  -Dsonar.host.url=https://sonarqube-server.inside10d.com ^
  -Dsonar.token=sqp_517156040d55b032f348156376635db503d3b902