# DataAliment

Sistema para registrar lo que una persona come en el día y ver sus calorías, proteínas, carbohidratos y grasas. Está hecho con Java 21, Spring Boot, Vaadin y MySQL.

Hay dos roles. El administrador gestiona el catálogo de alimentos y consulta la lista de usuarios. El cliente registra su consumo por comida, consulta el resumen del día y el de los últimos siete días, y revisa fechas anteriores en el calendario.

## Ejecutar con Docker

```bash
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

## Variables de entorno

| Variable | Uso |
| --- | --- |
| `MYSQLHOST`, `MYSQLPORT`, `MYSQLDATABASE` | Dirección y nombre de la base |
| `MYSQLUSER`, `MYSQLPASSWORD` | Usuario de la base |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Primer administrador |
| `PORT` | Puerto de la aplicación, 8080 si no se define |

El primer administrador se crea al arrancar, solo si la base no tiene ninguno. Cambiar esas variables después no modifica una cuenta que ya existe. Los clientes se registran desde la pantalla de inicio.

Los valores de `docker-compose.yml` son para desarrollo local y hay que cambiarlos en un servidor.

## Health check

`GET /salud` responde `OK` con código 200 cuando la aplicación está levantada. No consulta la base de datos.
