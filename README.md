# Tienda de Ropa

Aplicación de escritorio hecha con JavaFX para llevar el inventario de una tienda de ropa. Los datos se guardan en una base de datos Oracle.

Proyecto de Programación Orientada a Objetos 01.

## ¿Qué problema resuelve?

Una tienda de ropa necesita saber qué prendas tiene, cuántas unidades quedan y a qué precio se venden. Con esta aplicación se pueden registrar, buscar, modificar y eliminar prendas desde una ventana, sin tocar la base de datos a mano.

El sistema también calcula el **precio final** de cada prenda:

- Si la prenda es de temporada, se vende al precio normal.
- Si no es de temporada, se le aplica un 20% de descuento.

Hay tres tipos de prenda, y todos heredan de la clase `Prenda`:

- **Polera**: manga larga (sí/no) y talla (S, M, L o XL).
- **Pantalón**: tiene bolsillos (sí/no) y corte (Slim, Regular o Holgado).
- **Chaqueta**: material, tiene capucha (sí/no), número de bolsillos y peso en kg.

Todas tienen además descripción, stock, precio y si son de temporada.

## ¿Qué se puede hacer?

- Crear, actualizar y eliminar prendas.
- Seleccionar una fila de la tabla para cargar sus datos en el formulario.
- Buscar una prenda por su ID.
- Usar el botón **Ver detalle (desde BD)**: con una prenda seleccionada, la vuelve a buscar por ID en Oracle y muestra sus datos en una ventana de diálogo.
- Filtrar la tabla escribiendo texto (descripción o ID) o eligiendo un tipo de prenda.

Si algún dato es inválido (por ejemplo, un stock negativo o un material vacío), el campo se marca en rojo y aparece un mensaje que explica el error.

## Cómo está organizado el código

El proyecto usa el patrón MVC y separa el acceso a datos en dos capas más:

- `model`: las clases `Prenda`, `Polera`, `Pantalon` y `Chaqueta`.
- `controller`: `TiendaController`, que recibe los eventos de la vista y valida los datos.
- `repository`: `PrendaRepository`, que sirve de intermediario entre el controlador y el DAO.
- `dao`: `PrendaDao`, que ejecuta las consultas SQL con JDBC.
- `database`: `ConexionDB` (abre la conexión) y `TablaPrenda` (crea la tabla).
- `resources`: `tienda-view.fxml` (la pantalla) y `styles.css` (los estilos).

Cuando se usa el botón de detalle, la consulta pasa por todas las capas: Controller, Repository, DAO y Oracle.

## Qué necesitas para ejecutarla

- JDK 21 instalado.
- Docker, para levantar la base de datos Oracle.
- Internet la primera vez, para que Maven descargue las dependencias.

No hace falta instalar Maven porque el proyecto trae `mvnw`.

## Cómo ejecutarla

**1. Levantar Oracle.** En la carpeta del proyecto, ejecuta:

```
docker compose up -d
```

La primera vez demora unos minutos. Para saber si ya está lista, mira los logs:

```
docker compose logs -f
```

Cuando aparezca el mensaje `DATABASE IS READY TO USE!`, ya puedes seguir.

**2. Revisar la conexión.** Estos son los datos que usa la aplicación por defecto, y coinciden con los del `docker-compose.yml`:

- Servidor: `localhost`, puerto `1521`
- Servicio: `FREEPDB1`
- Usuario: `system`
- Contraseña: `TuPassword123`

Si tu base usa otros datos (por ejemplo, otro puerto), puedes cambiarlos sin tocar el código con estas variables de entorno: `TIENDA_DB_URL`, `TIENDA_DB_USER` y `TIENDA_DB_PASSWORD`.

Por ejemplo, en Windows (PowerShell):

```
$env:TIENDA_DB_URL="jdbc:oracle:thin:@localhost:1522/FREEPDB1"
```

O en Linux y Mac:

```
export TIENDA_DB_URL="jdbc:oracle:thin:@localhost:1522/FREEPDB1"
```

**3. Correr la aplicación.**

En Linux o Mac:

```
./mvnw clean javafx:run
```

En Windows:

```
mvnw.cmd clean javafx:run
```

También se puede abrir el proyecto en IntelliJ y ejecutar la clase `Launcher`.

No hay que crear la tabla a mano: al iniciar, la aplicación crea la tabla `PRENDAS` si no existe. Si ya existía de una versión anterior, le agrega las columnas de la chaqueta sin borrar los datos.

## Validaciones

- Descripción: obligatoria, hasta 200 caracteres.
- Stock: número entero, 0 o más.
- Precio: número mayor a 0.
- Polera: hay que elegir una talla.
- Pantalón: hay que elegir un corte.
- Chaqueta:
    - material con letras y espacios, entre 3 y 30 caracteres.
    - bolsillos: entero entre 0 y 10.
    - peso: mayor a 0 y hasta 10 kg.

## Si algo falla

- **No conecta (`ORA-12541` o "connection refused")**: Oracle no está encendido, o el puerto no coincide. Revisa con `docker compose ps` y la variable `TIENDA_DB_URL`.
- **Usuario o contraseña inválidos (`ORA-01017`)**: ajusta `TIENDA_DB_USER` y `TIENDA_DB_PASSWORD`.
- **Servicio desconocido (`ORA-12514`)**: el nombre del servicio no es `FREEPDB1`, corrígelo en la URL.
- **La tabla sale vacía y aparece un error al abrir**: probablemente Oracle todavía se está iniciando. Espera el mensaje de "ready" y vuelve a abrir la aplicación.
- **Error al guardar una chaqueta (`ORA-02290`)**: no se pudo actualizar la restricción antigua de la tabla. Ejecuta `DROP TABLE prendas;` y abre la aplicación de nuevo para que la cree desde cero.