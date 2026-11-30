# Despliegue en Railway

1. Sube el proyecto a GitHub (sin contraseñas en el código).
2. railway.com -> New Project -> Deploy from GitHub repo (detecta el Dockerfile).
3. En el mismo proyecto: + New -> Database -> MySQL.
4. En el servicio de la app -> Variables:
   DB_URL      = jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true
   DB_USERNAME = ${{MySQL.MYSQLUSER}}
   DB_PASSWORD = ${{MySQL.MYSQLPASSWORD}}
   PAGO_NEQUI, PAGO_DAVIPLATA, PAGO_TRANSFERENCIA = (opcionales)
5. Settings -> Networking -> Generate Domain.
6. Base de datos: desde tu PC, conecta MySQL Workbench/DBeaver con los datos de
   la pestaña Connect (host/puerto públicos del MySQL de Railway) y ejecuta en orden:
   reservation_lb_mysql.sql, migracion_v1.sql, migracion_v2.sql, migracion_v3.sql
   (quita o ajusta la línea "USE reservation_lb;" al nombre de la base de Railway, normalmente "railway").
