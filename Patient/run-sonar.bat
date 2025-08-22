@echo off
mvn clean verify sonar:sonar ^
  -Dsonar.projectKey=PatientService ^
  -Dsonar.projectName=PatientService ^
  -Dsonar.host.url=https://sonarqube-server.inside10d.com ^
  -Dsonar.token=sqp_1d45d1b3954e9fc1ae80d1fb7f0d40d055597260