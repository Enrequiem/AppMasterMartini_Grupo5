@echo off
start "ms-productos" cmd /k "cd /d %~dp0backend\ms-productos && call .\mvnw.cmd spring-boot:run"
start "ms-clientes" cmd /k "cd /d %~dp0backend\ms-clientes && call .\mvnw.cmd spring-boot:run"
