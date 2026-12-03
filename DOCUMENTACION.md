# Documentación – VETCARE Punto de Venta (Clínica Veterinaria y Tienda de Mascotas)

Este documento explica cómo está organizado el proyecto, qué hace cada clase y de qué manera el código cumple con el patrón **MVC** (Modelo – Vista – Controlador). También se indica dónde se usan la **herencia** y el **polimorfismo**, y cómo se guardan los datos en archivos **JSON**.

---

## 1. ¿Qué cambió respecto a la versión anterior?

| Antes | Ahora |
|---|---|
| Usuario y contraseña escritos dentro del código (`admin` / `1234`). | Se leen de `datos/usuarios.json`; la contraseña se guarda como hash, no en texto. |
| Precios, nombres y stock escritos en el controlador. | Todo sale de `catalogo.json` e `inventario.json`. |
| El controlador hacía cuentas, validaba pagos y manejaba el stock. | El controlador solo conecta la vista con los servicios; las reglas están en el modelo y los servicios. |
| El stock bajaba en pantalla pero se perdía al cerrar el programa. | El stock se descuenta en `inventario.json` al generar el ticket. |
| Las ventas no se guardaban. | Cada venta queda en `ventas.json`, las citas en `citas.json`. |
| Los formularios de cita, el buscador y los médicos no hacían nada. | Ya funcionan: se validan, se evita empalmar horarios y se guardan. |
| Para agregar un producto había que modificar el código y el FXML. | La pestaña **Administrar** da de alta productos y servicios, con imagen y stock, y los guarda en el JSON. |

La interfaz gráfica **no cambió visualmente**. En `Principal.fxml` se agregaron atributos `fx:id` (el buscador, los formularios y los contenedores de tarjetas) y la pestaña nueva **Administrar**, con el mismo estilo de colores y paneles del resto. `Login.fxml` quedó igual.

---

## 2. Estructura del proyecto

```
clinica-veterinaria-pos/
├── datos/                      ← archivos JSON (se crean solos si no existen)
│   ├── catalogo.json           productos y servicios con su precio
│   ├── inventario.json         existencias de cada producto
│   ├── usuarios.json           usuarios (contraseña con hash)
│   ├── configuracion.json      médicos, horarios, tamaños y convenios
│   ├── ventas.json             historial de ventas
│   └── citas.json              agenda de citas
├── src/main/java/com/clinica/
│   ├── App.java                inicia la aplicación
│   ├── modelo/                 ← M: datos y reglas propias de cada objeto
│   ├── persistencia/           ← M: lectura y escritura de JSON
│   ├── servicio/               ← M: reglas de negocio
│   ├── excepcion/              errores propios del sistema
│   ├── util/                   utilidades (hash de contraseñas)
│   ├── controlador/            ← C: LoginController, PrincipalControl
│   └── vista/                  ← V (apoyo en Java): formatos, diálogos, filas
├── src/main/resources/com/clinica/
│   ├── vista/                  ← V: Login.fxml y Principal.fxml
│   └── imagenes/               imágenes (fondo, logos, t1.png, t2.1.png...)
└── src/test/java/com/clinica/  pruebas unitarias
```

**Carpeta `datos/`:** se busca junto al proyecto (carpeta desde donde se ejecuta el programa). Si quieres otra ruta, ejecuta con `-Dclinica.datos=C:/mi/ruta`. Si borras la carpeta o algún archivo, el programa lo vuelve a crear con los datos iniciales.

**Imágenes:** se siguen cargando desde `src/main/resources/com/clinica/imagenes`, tal como lo hacen los FXML. En `catalogo.json` el campo `"imagen"` guarda el nombre del archivo de cada producto (por ejemplo `t1.png`) como referencia.

---

## 3. Cómo se cumple el MVC

MVC separa el programa en tres responsabilidades para que cada parte se pueda cambiar sin romper las demás:

- **Modelo (M):** los datos y las reglas. No sabe nada de botones ni ventanas.
- **Vista (V):** lo que el usuario ve. No toma decisiones de negocio.
- **Controlador (C):** recibe lo que hace el usuario en la vista, se lo pasa al modelo y actualiza la vista con la respuesta.

```
 Usuario ──clic──▶  VISTA (.fxml)
                       │  onAction="#generarTicket"
                       ▼
                  CONTROLADOR (PrincipalControl)
                       │  venta.finalizarVenta(...)
                       ▼
                  SERVICIOS (VentaServicio...)  ──usa──▶  MODELO (Carrito, Venta, MetodoPago...)
                       │
                       ▼
                  PERSISTENCIA (Repositorios) ──▶ archivos JSON
```

### Dónde está cada parte

| Capa | Carpeta / archivos | Qué hace |
|---|---|---|
| **Vista** | `Login.fxml`, `Principal.fxml` y las clases de `vista/` | Dibujan la pantalla. Los FXML conectan botones con el controlador mediante `onAction="#metodo"` y los campos mediante `fx:id`. |
| **Controlador** | `LoginController`, `PrincipalControl` | Solo traducen eventos y muestran resultados. |
| **Modelo** | `modelo/`, `servicio/`, `persistencia/` | Todo lo que tiene que ver con productos, ventas, pagos, citas, stock y archivos. |

### Bloques de código que muestran el MVC

1. **Los botones "+" no saben de precios.** En `PrincipalControl`:
   ```java
   @FXML private void agregarCollarAjustable() { agregar("PROD-003"); }
   ```
   El controlador solo indica *qué código* se quiere agregar. El precio, el stock y la regla "no vender sin existencias" están en `VentaServicio.agregar(...)`.

2. **Los errores de negocio viajan como `NegocioException`.** El servicio lanza la excepción con un título y un mensaje; el controlador la atrapa y la muestra con `Dialogos`. Así el modelo nunca importa clases de JavaFX.

3. **Refrescar la pantalla desde el modelo.** `refrescarVenta()` consulta a `venta` (subtotal, descuento, total, stock disponible) y solo actualiza etiquetas. No hace cálculos propios.

4. **La persistencia está escondida detrás de los servicios.** El controlador nunca abre un archivo: pide cosas a `ContextoAplicacion`, que arma repositorios y servicios.

5. **La vista conserva su diseño.** `TarjetasVista` pone el precio real del JSON dentro de las tarjetas que ya estaban dibujadas en el FXML y habilita el buscador, sin cambiar el diseño.

---

## 4. Herencia y polimorfismo

### Herencia 1: elementos que se pueden vender

```
ItemVendible  (abstracta)
 ├── Producto
 └── Servicio  (abstracta)
       ├── ServicioMedico
       └── ServicioEstetico
```

`ItemVendible` guarda lo común (código, nombre, precio, imagen). `Servicio` resuelve una vez que ningún servicio usa inventario. Cada clase hija agrega solo lo que la distingue.

### Herencia 2: formas de pago

```
MetodoPago  (abstracta)
 ├── PagoEfectivo
 ├── PagoTarjeta
 └── PagoTransferencia
```

### Polimorfismo (mismo mensaje, respuesta distinta según el objeto)

- `item.controlaInventario()`: un `Producto` responde `true`; un servicio responde `false`. `VentaServicio` lo usa para decidir si descuenta stock **sin preguntar de qué clase es** (no hay `instanceof`).
- `item.getTipoCitaRequerida()`: `ServicioMedico` pide cita médica, `ServicioEstetico` pide cita de estética y `Producto` no pide ninguna. Con eso el sistema sabe qué formulario exigir.
- `pago.procesar(total)`: `MetodoPago` define los pasos (método plantilla: validar → registrar → confirmar) y cada subclase cambia el *cómo*:
  - efectivo valida que el monto alcance y calcula el cambio;
  - tarjeta valida que se confirmó el cobro;
  - transferencia exige el folio.
- `pago.getDetalle()`: cada pago devuelve sus propios datos (cambio, folio…) y `TicketVista` los imprime sin saber de qué pago se trata.
- `PrincipalControl.registrarPago(MetodoPago pago)` recibe cualquier tipo de pago con un solo método.

Si en el futuro se quiere agregar "Vales de despensa", basta crear otra clase hija de `MetodoPago`; no hay que tocar `VentaServicio`.

---

## 5. Clases y para qué sirve cada una

### 5.1 Paquete `modelo`

| Clase | Uso |
|---|---|
| `ItemVendible` | Clase base abstracta de productos y servicios. |
| `Producto` | Artículo físico con inventario; puede venderse por pieza o por kg. |
| `Servicio` | Clase abstracta intermedia de los servicios (sin inventario, requieren cita). |
| `ServicioMedico` | Consulta, vacuna, desparasitación, limpieza dental. |
| `ServicioEstetico` | Baño, corte, corte de uñas. |
| `TipoItem`, `TipoCita` | Enumeraciones. `TipoItem` es el valor `"tipo"` del catálogo JSON. |
| `Carrito` | Elementos de la venta en curso, en el orden en que se agregaron. |
| `LineaVenta` | Renglón guardado en una venta (nombre y precio del momento de la venta). |
| `Venta` | Venta terminada; es lo que se guarda en `ventas.json`. |
| `MetodoPago`, `PagoEfectivo`, `PagoTarjeta`, `PagoTransferencia` | Jerarquía de formas de pago. |
| `Convenio` | Descuento por convenio (refugio 10 %, asociación de rescate 15 %). |
| `Cita` | Cita médica o de estética; valida sus propios datos y calcula la clave para detectar empalmes. |
| `Usuario` | Persona que inicia sesión (contraseña como hash). |
| `ConfiguracionClinica` | Médicos, horarios, tamaños y convenios que llenan las listas desplegables. |

### 5.2 Paquete `persistencia` (JSON)

| Clase | Uso |
|---|---|
| `RepositorioJson<T>` | Clase base genérica: lee y escribe un archivo JSON en UTF-8. Si el archivo no existe lo crea; al guardar escribe primero un archivo temporal para no dejar el JSON dañado si algo falla. |
| `CatalogoRepositorio` | Lee `catalogo.json` y crea el objeto correcto (`Producto`, `ServicioMedico` o `ServicioEstetico`) según el campo `"tipo"`. |
| `InventarioRepositorio` | `inventario.json` (código → existencias). |
| `UsuarioRepositorio` | `usuarios.json`. |
| `VentaRepositorio` | `ventas.json` (agrega ventas al historial). |
| `CitaRepositorio` | `citas.json`. |
| `ConfiguracionRepositorio` | `configuracion.json`. |
| `ItemDto` | Forma "plana" de un registro del catálogo en JSON. |
| `DatosIniciales` | Datos con los que se crean los archivos la primera vez (los mismos productos y precios de la versión anterior). |

Los repositorios también usan herencia: todos extienden `RepositorioJson<T>` y solo indican su archivo y sus datos iniciales.

### 5.3 Paquete `servicio` (reglas de negocio)

| Clase | Uso |
|---|---|
| `VentaServicio` | Corazón del sistema. Maneja la venta en curso: agrega y quita elementos, calcula subtotal, descuento y total, valida el pago y finaliza la venta (descuenta stock, guarda citas y venta). |
| `InventarioServicio` | Existencias reales. Descuenta todo o nada: primero revisa que alcance y luego guarda. |
| `CatalogoServicio` | Consulta productos y servicios del catálogo. |
| `CitaServicio` | Valida citas y evita empalmes (mismo médico, día y horario; o mismo horario en estética). |
| `AutenticacionServicio` | Valida usuario y contraseña comparando hashes. |
| `ContextoAplicacion` | Crea y conecta repositorios y servicios; los controladores le piden lo que necesitan. Guarda también el usuario que inició sesión. |

### 5.4 Paquetes `controlador`, `vista`, `excepcion`, `util`

| Clase | Uso |
|---|---|
| `LoginController` | Lee usuario y contraseña de la vista, pide validar al servicio y abre la pantalla principal (también funciona con Enter). |
| `PrincipalControl` | Controla toda la pantalla de venta (catálogo, resumen, descuento, pagos, ticket y formularios de cita). |
| `Dialogos` | Alertas y cuadros de entrada reutilizables. |
| `Formato` | Muestra dinero (`$1234.50`) y lee montos escritos por el usuario. |
| `TicketVista` | Convierte una `Venta` en el texto del ticket. |
| `FilaVentaVista` | Dibuja cada fila del resumen (nombre, cantidad con botón "-", precio). |
| `TarjetasVista` | Sincroniza precios del JSON en las tarjetas del FXML y aplica el filtro del buscador. |
| `NegocioException` | Error de regla de negocio (venta vacía, sin stock, monto insuficiente…). |
| `PersistenciaException` | Error al leer o guardar un JSON. |
| `Seguridad` | Crea usuarios y calcula el hash SHA-256 con sal. |
| `App` | Punto de entrada; abre el Login. |

---

## 6. Flujo de una venta

1. El cajero entra con su usuario (`LoginController` → `AutenticacionServicio` → `usuarios.json`).
2. Presiona "+" en una tarjeta: `VentaServicio.agregar(codigo)` revisa el stock (existencias guardadas menos lo apartado en el carrito) y agrega al `Carrito`. El stock en pantalla baja, pero **el archivo no cambia todavía**.
3. Presiona "-" en el resumen: se libera una unidad y el stock en pantalla sube.
4. Elige un convenio: cambia el descuento y el total.
5. Elige método de pago: se crea el objeto (`PagoEfectivo`, `PagoTarjeta` o `PagoTransferencia`) y `VentaServicio.seleccionarPago` lo valida.
6. Si hay servicios, llena el formulario de la pestaña correspondiente (médicos o estética).
7. "Generar Ticket": `VentaServicio.finalizarVenta` vuelve a validar el pago (por si cambió el total), revisa las citas y los empalmes, descuenta `inventario.json`, guarda `citas.json` y `ventas.json`, y deja la venta lista para empezar otra.

---

## 7. Datos que puedes editar

- **`catalogo.json`:** cambiar precios o nombres. El nombre debe coincidir con el que aparece en el FXML para que la tarjeta muestre el precio actualizado (el precio cobrado siempre es el del JSON).
- **`inventario.json`:** reponer existencias.
- **`configuracion.json`:** cambiar médicos, horarios, tamaños y porcentajes de convenio.
- **`usuarios.json`:** los usuarios guardan `sal` y `hashContrasena`. Para agregar uno nuevo se puede llamar a `Seguridad.crearUsuario(...)`.

**Usuario inicial:** `admin` / `1234`.

> Nota de diseño: las 16 tarjetas de productos y servicios siguen definidas en el FXML (para no cambiar la interfaz). Por eso agregar un producto totalmente nuevo requiere también una tarjeta y un botón nuevos en el FXML y un método `@FXML` que llame a `agregar("CODIGO")`.

---

## 8. Cómo ejecutar y probar

```
mvn clean javafx:run     # ejecutar la aplicación
mvn test                 # pruebas unitarias (stock, descuentos, pagos, citas, JSON)
```

Las pruebas (`PruebasNegocioTest` y `PruebasAdministracionTest`) usan una carpeta temporal para no modificar tus datos reales.

---

## 9. Sección "Administrar" (alta de productos y stock)

Es la cuarta pestaña junto a Productos, Servicios Médicos y Estética. Solo se muestra a usuarios con rol `ADMIN`.

**Qué permite**
- **Agregar un producto o servicio nuevo:** tipo (producto, servicio médico o servicio estético), nombre, precio, unidad de venta (pieza o kg), stock inicial e imagen. Para los servicios se desactivan la unidad y el stock porque no manejan inventario.
- **Agregar existencias** a un producto que ya existe.

**Qué pasa al guardar**
1. `PrincipalControl.guardarNuevoItem()` lee los campos y convierte los textos en números (precio y stock).
2. `AdministracionServicio.registrarItem(...)` valida todo antes de escribir: nombre obligatorio y no repetido, precio mayor a cero, unidad válida, stock no negativo.
3. `ImagenRepositorio` copia la imagen elegida a `src/main/resources/com/clinica/imagenes` con el código como nombre (por ejemplo `prod-009.png`), así no se pisan tus imágenes actuales.
4. `CatalogoServicio` asigna el siguiente código libre (`PROD-009`, `MED-005`, `EST-005`...) y lo agrega a `catalogo.json`. Si es producto, `InventarioServicio` guarda su stock en `inventario.json`.
5. El controlador crea la tarjeta del elemento en la pestaña que le corresponde con `TarjetasVista.crearTarjeta(...)`, con el mismo aspecto que las del FXML, y desde ese momento ya se puede vender.

Al abrir el programa de nuevo, los elementos agregados aparecen solos: el controlador revisa el catálogo y crea una tarjeta por cada uno que no esté dibujado en el FXML.

**MVC en esta sección:** la vista son los campos del FXML; el controlador solo lee los campos, abre el selector de archivos y dibuja la tarjeta; las reglas (validaciones, códigos, copia de imagen, escritura de JSON) están en `AdministracionServicio`, `CatalogoServicio`, `InventarioServicio` e `ImagenRepositorio`.

**Carpeta de imágenes:** por defecto es `src/main/resources/com/clinica/imagenes` (ruta relativa a donde se ejecuta el programa, es decir la raíz del proyecto). Se puede cambiar con `-Dclinica.imagenes=ruta`. Las imágenes nuevas se cargan desde esa carpeta, por lo que se ven sin recompilar.

**Clases nuevas o modificadas**

| Clase | Cambio |
|---|---|
| `AdministracionServicio` | Nueva. Alta de elementos y reposición de stock con sus validaciones. |
| `ImagenRepositorio` | Nueva. Copia y nombra la imagen en la carpeta de imágenes (acepta PNG, JPG y GIF). |
| `ImagenesVista` | Nueva. Carga una imagen por nombre de archivo para las tarjetas creadas por código. |
| `TarjetasVista` | Ahora también crea tarjetas por código. |
| `CatalogoServicio` / `CatalogoRepositorio` | Ahora pueden agregar elementos y generar el siguiente código. |
| `InventarioServicio` | Nuevos métodos para fijar y sumar existencias. |
| `TipoItem` | Define el prefijo del código y el texto de cada tipo. |
| `ContextoAplicacion` | Conoce la carpeta de imágenes y entrega el `AdministracionServicio`. |
