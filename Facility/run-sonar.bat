@echo off
mvn clean verify sonar:sonar ^
  -Dsonar.projectKey=Facility_Service ^
  -Dsonar.projectName=Facility_Service ^
  -Dsonar.host.url=https://sonarqube-server.inside10d.com ^
  -Dsonar.token=sqp_83dc73bdf455a9e5bd3b8c6aee1662159fac81a9
