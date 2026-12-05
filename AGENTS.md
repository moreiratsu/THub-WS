# THub-WS — contexto del proyecto

## Objetivo y relación con THub

Aplicación Maven de servicios web REST para exponer funcionalidades de THub. Este proyecto reutiliza `THub-Middleware-Maven` mediante su dependencia Maven `com.thub:thub-middleware:1.0-SNAPSHOT`.

La API debe llamar a las interfaces de servicio del middleware (por ejemplo, `EventService`) para consultar o modificar información. El acceso a DAOs y a MySQL pertenece al middleware; no duplicar esa lógica en los recursos REST. El middleware ya contiene el servicio de eventos y la configuración de conexión a la base de datos `thub` compartida por la aplicación.

## Estructura observada al importar

- `pom.xml`: proyecto Maven con empaquetado `war`, Java 21, Jersey 3.1.11, JSON-B y Swagger/OpenAPI. Incluye la dependencia del middleware.
- `src/main/java/com/alvaro/thub/ws/EventResource.java`: recurso REST inicial de eventos.
- `src/main/webapp/WEB-INF/web.xml`: registra el `ServletContainer` de Jersey y lo mapea bajo `/api/*`; activa el escaneo de recursos del paquete `com.alvaro.thub.ws` y recursos de Swagger.
- `src/main/resources/log4j2.xml`: salida de logs a consola con nivel raíz INFO.
- `.project`, `.classpath`, `.settings`: configuración de Eclipse.
- `target/`: salida generada de Maven; trabajar sobre `src`, no editar los archivos generados.

## Funcionalidad inicial de `EventResource`

- `@Path("/event")` define la ruta base del recurso; junto con `/api/*` de `web.xml`, las rutas quedan bajo `/api/event`.
- `GET /api/event/{id}` busca un evento por ID usando `EventService.findById`, devuelve JSON, responde 404 si no existe y 500 si falla el servicio.
- `GET /api/event` construye un `EventCriteria` con nombre, fechas y estado y consulta `EventService.findBy`.
- Las respuestas satisfactorias usan `application/json`; Swagger documenta la operación por ID.

## Contexto del middleware y base de datos

`EventServiceImpl` usa `EventDAO` y `EventSportDAO`, abre/cierra conexiones mediante `JDBCUtils` y devuelve `EventDTO` o `Results<EventDTO>`. El `JDBCUtils` del middleware configura actualmente el acceso a la base de datos THub compartida. Mantener ese único punto de acceso y no copiar secretos ni credenciales a este proyecto o a este documento.

## Observaciones para revisar cuando se trabaje en el recurso

- En `getByCriteria`, el parámetro de consulta `id` se recibe, pero en el código inicial no se asigna al `EventCriteria`; aclarar si debe formar parte de los criterios.
- Verificar cómo se convierten las fechas de los parámetros REST y qué formato espera el cliente antes de extender el endpoint.
- Mantener respuestas HTTP coherentes (200, 404, 400 para parámetros inválidos y 500 para fallos inesperados) y JSON para los datos de la API.
- El proyecto compila para Java 21 mientras el middleware declara Java 11; revisar compatibilidad solo si aparece un problema de compilación o ejecución. Java 11 bytecode puede consumirse desde Java 21.
- No se ejecutó una compilación ni se modificó código de aplicación durante esta revisión.

## Registro de trabajo con Codex

- 2026-11-28: localizado e inspeccionado el esqueleto Maven de `THub-WS`, su recurso `EventResource`, configuración Jersey, logging y dependencia del middleware. Se creó este documento como guía inicial. Sin cambios al código de aplicación.
- Añadir aquí cada paso y explicación relevante acordados durante el trabajo en THub-WS.

## Forma de trabajo

- Antes de aconsejar cambios, leer el archivo concreto y explicar qué hace en términos sencillos.
- No cambiar código de aplicación sin autorización explícita del usuario.
- Tener en cuenta la arquitectura y servicios existentes en `THub-Middleware-Maven` y la base de datos `thub` compartida.
- Mantener actualizado este registro con cada paso relevante.

### Error de arranque de Tomcat al publicar módulos WTP (2026-11-28)
- El log muestra que Tomcat falla porque Eclipse lo configuró para cargar THub-Web-Maven desde C:\java\WorkSpaceGit\.metadata\.plugins\org.eclipse.wst.server.core\tmp0\wtpwebapps\THub-Web-Maven, pero esa carpeta no existe o no es legible.
- No es un error de compilación del recurso REST ni de Jersey: es una publicación incompleta o una referencia de módulo antigua en la configuración del servidor Eclipse.
- Próximo paso recomendado: detener el servidor y usar Clean y Publish desde la vista Servers. Si persiste, revisar Add and Remove... y quitar/agregar de nuevo el módulo señalado o agregar THub-WS al servidor.
- No se modificó código de aplicación ni se borraron archivos del workspace.


### Reaparición del error de publicación de THub-Web-Maven (2026-11-28)
- El segundo log confirma el mismo fallo tras Clean/Publish: Tomcat continúa referenciando THub-Web-Maven en 	mp0/wtpwebapps, donde el directorio desplegado no existe.
- La advertencia de Jersey sobre JAXB/WADL no es la causa del fallo del servidor.
- Siguiente acción: corregir los módulos asociados desde la vista Servers con Add and Remove...; quitar y volver a agregar THub-Web-Maven si se conserva, y agregar THub-WS para probar la API. Después hacer Clean/Publish.
- No se modificó código de aplicación ni se borraron archivos.


### Acceso a la especificación OpenAPI de Swagger (2026-11-28)
- El proyecto incluye swagger-jaxrs2-jakarta y escanea io.swagger.v3.jaxrs2.integration.resources; Jersey expone la especificación en /openapi.json y /openapi.yaml bajo su servlet context.
- Como web.xml mapea Jersey en /api/*, probar http://localhost:8080/{context-root}/api/openapi.json (o .yaml).
- Esta dependencia expone la especificación OpenAPI; no incluye por sí misma la página visual Swagger UI. No se modificó el código.


### Criterios de búsqueda en la API de eventos (2026-11-28)
- EventResource.getByCriteria actualmente recibe id, nombre, fecha-desde, fecha-hasta y estado; id se recibe pero no se aplica al criterio.
- EventCriteria también tiene formato, creador, país, provincia, localidad, deporte y ordenación. Si se busca paridad con EventSearch de THub-Web, el recurso REST debería aceptar y asignar esos filtros; no es obligatorio publicar criterios que no formen parte del alcance de la API.
- No se modificó código.


### Propuesta de getByCriteria con filtros completos (2026-11-28)
- Se explicó cómo ampliar EventResource.getByCriteria para asignar id, nombre, fechas, formato, organizador/creatorUserId, estado, país, provincia, localidad y deporte a los setters de EventCriteria antes de consultar EventService.- Se indicó mantener parámetros REST explícitos y no aceptar directamente texto SQL de ordenación del cliente.
- Propuesta explicada, todavía no aplicada al código.


### Anotaciones OpenAPI para la búsqueda GET de eventos (2026-11-28)
- Se explicó documentar getByCriteria con @Operation, respuestas @ApiResponses/@ApiResponse y descripciones @Parameter en cada @QueryParam para que Swagger describa la búsqueda y sus filtros.
- Como el método devuelve JAX-RS Response, documentar explícitamente el cuerpo exitoso con @Schema(implementation = Results.class) si se quiere indicar el modelo envolvente.
- No se modificó código.


### Ejemplo sencillo de documentación OpenAPI de búsqueda (2026-11-28)
- Se preparó como guía el enfoque mínimo: @Operation para resumen/descripción y @ApiResponses para respuestas HTTP. Los nombres y tipos de filtros JAX-RS pueden detectarse desde @QueryParam; @Parameter queda opcional para añadir descripciones filtro a filtro.
- No se modificó código.


### Operaciones REST posibles para eventos (2026-11-28)
- Se repasó que GET por ID y GET por criterios cubren las consultas; GET por criterios sin filtros puede actuar como listado general.
- El middleware EventService ya ofrece operaciones compatibles con crear (create), editar (update), borrar (delete), cambiar estado (updateStatus) y consultar deportes asociados (findSportsByEventId), que podrían exponerse como POST/PUT/DELETE y una ruta de estado o subrecurso.
- Las operaciones que modifican datos necesitarán autorización del organizador en la API; el proyecto THub-WS todavía debe definir cómo autenticará/autorizara esas peticiones.
- No se modificó código.

### Diseño inicial de POST, PUT y DELETE para eventos (2026-11-28)
- Se revisaron las firmas reales de EventService: create(Event, List<Long>), update(Event, List<Long>) y delete(Long). Crear y editar reciben deportes asociados además del evento; un body JSON compuesto (event + sportIds) permite enviarlos juntos.
- Diseño explicado: POST /api/event crea y responde 201 con el evento; PUT /api/event/{id} actualiza y toma el ID de la ruta; DELETE /api/event/{id} borra y responde 204. Mantener autenticación/autorización del organizador como requisito antes de exponer escrituras.
- Próximo paso de implementación guiada: crear el DTO de petición antes de escribir el POST. No se modificó código.

### Revisión del estado de THub-WS (2026-12-01)
- `EventResource` ya aplica el ID y los demás filtros a `EventCriteria`. Los GET reutilizan `EventService`, igual que `PublicEventServlet` en THub-Web-Maven. Las escrituras siguen en `PrivateEventServlet` en la web clásica.
- Swagger UI está presente en `src/main/webapp/swagger-ui` y carga `../api/openapi.json`. Eclipse WTP configura `thub-ws` como raíz de contexto.
- La búsqueda devuelve `Results<EventDTO>` con `page` y `total`, mientras OpenAPI declara un array de eventos. El recurso pide hasta `Integer.MAX_VALUE` resultados y quedan por verificar el formato de fechas aceptado y las respuestas ante parámetros inválidos.
- Se actualizó este registro tras leer los tres proyectos. No se modificó código de aplicación, no se compiló y no se probó el despliegue.

### Ejemplo de POST de eventos (2026-12-01)
- Se revisó el borrador pegado. El cuerpo puede agrupar `Event` y `List<Long> sportIds` en un DTO de petición. El método delega en `EventService.create` y responde 201 con el evento y la cabecera `Location`.
- La web clásica obtiene el creador del usuario autenticado y asigna el estado inicial en el servidor. El ejemplo se explicó sin aplicarlo al código.

### Revisión de la estructura y el contenido (2026-12-02)
- `EventResource` contiene dos GET, `POST /api/event/create` y `PUT /api/event/update`. Las escrituras reciben `Event` y delegan en `EventService` pasando `null` como lista de deportes.
- La búsqueda devuelve `Results<EventDTO>` y Swagger declara un array. La edición devuelve un booleano y Swagger declara `EventDTO`.
- Eclipse WTP configura `thub-ws` como raíz de contexto y despliega el middleware en `WEB-INF/lib`. Swagger UI carga `../api/openapi.json`. Git sigue algunos archivos de `target/` pese a la regla de exclusión.
- Revisión estática. Sin cambios en el código de aplicación, compilación ni pruebas de despliegue.

### Diagnóstico de create en EventResource (2026-12-02)
- El POST enlaza el JSON directamente a `Event`. El servicio valida nombre, fechas y creador. `EventDAO.create` también requiere `formatId` y `statusId` porque los pasa a `setLong`.
- `EventSportDAO` acepta una lista nula y omite las asociaciones. La web clásica sí pasa los deportes y completa el creador y el estado inicial antes de invocar el servicio.
- El POST convierte todas las `ServiceException` en `400` y devuelve el objeto recibido. Sin el JSON y la causa del log de Tomcat queda pendiente identificar la excepción concreta. Sin cambios en el código de aplicación ni peticiones de escritura.

### Propuesta de create con validación y deportes (2026-12-02)
- Se propuso conservar `POST /api/event/create` y recibir un DTO con `event` y `sportIds`. Validar los campos obligatorios y el orden de las fechas antes de invocar el servicio. Responder `201` con `Location` al crear y `500` si el servicio falla.
- Ejemplo para pruebas locales. Para publicar la escritura, resolver creador y estado inicial desde el servidor. Sin cambios en el código de aplicación.

### Prueba del PUT de eventos (2026-12-02)
- El PUT toma el ID del JSON y actualiza todos los campos del evento. Omitir los campos de ubicación escribe NULL.
- `update(evento, null)` borra las asociaciones deportivas existentes si se actualiza la fila. Probar con el evento creado sin deportes. La respuesta 200 contiene un booleano.

### Presentación oral de inglés sobre THub (2026-12-04)
- Se leyó el enunciado de la actividad JSP y Servlets y se revisaron las vistas y los controladores de THub-Web-Maven para preparar el guion en inglés. La búsqueda de eventos sirve de ejemplo del flujo MVC y las funciones de usuario y organizador se agrupan en una demostración.
- Se revisó el código de forma estática. La demostración queda pendiente de ensayar en el navegador.

### PDF ilustrado para la actividad de inglés (2026-12-04)
- Se generaron un PDF en inglés de cuatro páginas y cuatro diagramas PNG sobre THub-Web. El documento cubre el contexto de negocio, MVC, el flujo de búsqueda y la gestión de eventos.
- Se renderizaron y revisaron las cuatro páginas. No se modificó código de aplicación.
