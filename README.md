# DataAliment

Sistema para registrar lo que una persona come en el día y ver sus calorías, proteínas, carbohidratos y grasas. Está hecho con Java 21, Spring Boot, Vaadin y MySQL.

Hay dos roles. El administrador gestiona el catálogo de alimentos y consulta la lista de usuarios. El cliente registra su consumo por comida, consulta el resumen del día y el de los últimos siete días, y revisa fechas anteriores en el calendario.

## Ejecutar con Docker

Primero se crea el archivo de variables a partir de la plantilla y se cambian las contraseñas:

```bash
cp .env.example .env            # En Windows: copy .env.example .env
docker compose up -d --build
```

La aplicación queda en http://localhost:8080. Para detenerla sin perder los datos:

```bash
docker compose down
```

Los datos están en el volumen `mysql-datos`. La opción `-v` de ese comando los borra.

## Cargar el catálogo de alimentos

`datos/alimentos.sql` contiene 43 alimentos comunes con valores de USDA FoodData Central. Con la aplicación ya iniciada:

```bash
docker compose exec -T db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE"' < datos/alimentos.sql
```

Se puede repetir sin duplicar: solo agrega los alimentos cuyo nombre no existe. Para cargarlo en RDS se ejecuta el mismo archivo desde un equipo con acceso a la base, después de que la aplicación haya arrancado una vez y creado las tablas:

```bash
mysql -h DIRECCION_RDS -u USUARIO -p NOMBRE_BASE < datos/alimentos.sql
```

### Consumos de demostración

`datos/consumos_demo.sql` llena hoy y los nueve días anteriores de una cuenta de cliente con comidas de ejemplo, para mostrar el resumen y el calendario. Necesita el catálogo cargado. Se cambia el correo por el de la cuenta:

```bash
docker compose exec -T -e CORREO=cliente@ejemplo.com db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" --init-command="SET @correo=\"$CORREO\"" "$MYSQL_DATABASE"' < datos/consumos_demo.sql
```

Los días que ya tienen alimentos no se tocan. Si se repite otro día, completa solo las fechas que falten.
## Tamaño de la imagen

| Imagen | Tamaño en disco |
| --- | --- |
| `dataaliment:single` (una etapa) | 1,45 GB |
| `dataaliment:multistage` | 436 MB |

## Variables de entorno

| Variable | Uso |
| --- | --- |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE` | Dirección y nombre de la base |
| `MYSQLUSER`, `MYSQLPASSWORD` | Usuario de la base |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Primer administrador |
| `PORT` | Puerto de la aplicación, 8080 si no se define |

El primer administrador se crea al arrancar, solo si la base no tiene ninguno. Cambiar esas variables después no modifica una cuenta que ya existe. Los clientes se registran desde la pantalla de inicio.

Las contraseñas se leen del archivo `.env`, que no se sube al repositorio. Si el puerto 8080 está ocupado, se cambia `APP_PORT` en el `.env`.

## Health check

`GET /salud` responde `OK` con código 200 cuando la aplicación está levantada. No consulta la base de datos.

## Despliegue en AWS (EC2 + RDS)

Arquitectura: la imagen se publica en Docker Hub; la instancia **EC2** (subred pública) ejecuta solo el contenedor de la aplicación en el puerto 80, y la base de datos es **Amazon RDS for MySQL** en subredes privadas, sin acceso público. El grupo de seguridad de RDS solo acepta el puerto 3306 desde el grupo de seguridad de la EC2.

```text
Internet ──HTTP 80──► EC2 (subred pública, Docker: app) ──3306──► RDS MySQL (subred privada)
```

1. Publicar la imagen desde un equipo con Docker:

```bash
docker login
docker tag dataaliment:multistage USUARIO/dataaliment:1.0
docker push USUARIO/dataaliment:1.0
```

2. Crear RDS for MySQL 8.4 en subredes privadas (acceso público: **No**), con la base inicial `diarioAlimentacion_db`.
3. Lanzar una EC2 Amazon Linux 2023 en la subred pública con `deploy/user-data.sh` como *User data*. Grupo de seguridad: HTTP 80 desde Internet y SSH 22 solo desde la IP del administrador.
4. En la EC2:

```bash
git clone <URL-de-este-repositorio> dataaliment && cd dataaliment
cp deploy/.env.aws.example deploy/.env      # completar IMAGE, RDS_ENDPOINT y contraseñas
docker compose --env-file deploy/.env -f deploy/docker-compose.aws.yml up -d
docker compose --env-file deploy/.env -f deploy/docker-compose.aws.yml logs -f app
```

5. Cargar el catálogo en RDS (después del primer arranque, cuando Hibernate ya creó las tablas):

```bash
mysql -h <RDS_ENDPOINT> -u <usuario> -p diarioAlimentacion_db < datos/alimentos.sql
```

La aplicación queda en `http://<IP-pública-de-la-EC2>`. El archivo `deploy/.env` está en `.gitignore`.
