@echo off
mvn clean verify sonar:sonar ^
  -Dsonar.projectKey=Registration-Service-Test ^
  -Dsonar.projectName="Registration-Service-Test" ^
  -Dsonar.host.url=https://sonarqube-server.inside10d.com ^
  -Dsonar.token=sqp_f2cb2531dc121b2f02d28a68863b141d01bc9cc0 ^
  -Dsonar.java.binaries=target/classes ^
  -Dsonar.java.test.binaries=target/test-classes ^
  -Dsonar.tests=src/test/java ^
  -Dsonar.verbose=true
