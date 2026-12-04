# Documentación – PetVet Punto de Venta

Sistema de punto de venta para una clínica veterinaria y tienda de mascotas. Permite cobrar en una sola venta productos físicos (como alimento o accesorios) y servicios (médicos o de estética), aplicar descuentos por convenio, agendar citas sin que se empalmen horarios y guardar toda la información en archivos JSON[cite: 1].

---

## 1. Estructura del proyecto

```text
clinica-veterinaria-pos/
├── datos/                      ← archivos JSON (se crean solos si no existen)
│   ├── catalogo.json           productos y servicios con su precio
│   ├── inventario.json         existencias de cada producto
│   ├── usuarios.json           usuarios (contraseña guardada con hash)
│   ├── configuracion.json      médicos, horarios, tamaños y convenios
│   ├── ventas.json             historial de ventas
│   └── citas.json              agenda de citas
├── src/main/java/com/clinica/
│   ├── App.java                inicia el programa
│   ├── modelo/                 ← M: datos y reglas propias de cada objeto
│   ├── persistencia/           ← M: lectura y escritura de archivos JSON
│   ├── servicio/               ← M: reglas de cómo funciona el negocio
│   ├── excepcion/              avisos de error del sistema
│   ├── util/                   seguridad y hash de contraseñas
│   ├── controlador/            ← C: LoginController y PrincipalControl
│   └── vista/                  ← V: alertas, formatos, tarjetas y ticket
├── src/main/resources/com/clinica/
│   ├── vista/                  ← V: Login.fxml y Principal.fxml
│   └── imagenes/               imágenes de la aplicación y del catálogo
└── src/test/java/com/clinica/  pruebas automáticas
```

---

## 2. Cómo usamos MVC

Dividimos el proyecto en **Modelo – Vista – Controlador** para que cada parte tenga una tarea clara y se pueda modificar sin romper lo demás:

- **Vista (`.fxml` y paquete `vista/`):** es la pantalla que ve el usuario (botones, cuadros de texto, etiquetas y tarjetas). Solo muestra datos y avisa cuando alguien hace clic.
- **Controlador (`LoginController` y `PrincipalControl`):** recibe los clics o textos de la pantalla, se los manda a los servicios y actualiza la vista con el resultado. No hace cuentas ni abre archivos.
- **Modelo (`modelo/`, `servicio/` y `persistencia/`):** guarda los datos, aplica las reglas (precios, descuentos, stock, citas y pagos) y lee o escribe los archivos JSON.

```text
Usuario ──clic──▶ Vista (.fxml)
                      │
                      ▼
                 Controlador (PrincipalControl)
                      │
                      ▼
                 Servicios (VentaServicio...) ──▶ Modelo (Carrito, Venta, MetodoPago...)
                      │
                      ▼
                 Persistencia (Repositorios) ──▶ Archivos JSON
```

---

## 3. Herencia y polimorfismo

### Herencia
- **`ItemVendible` (clase abstracta):** guarda lo que comparten todos los artículos (código, nombre, precio e imagen). De aquí salen `Producto` (maneja inventario) y `Servicio` (no usa inventario y pide cita), y de `Servicio` salen `ServicioMedico` y `ServicioEstetico`.
- **`MetodoPago` (clase abstracta):** define los pasos generales para cobrar. De aquí salen `PagoEfectivo`, `PagoTarjeta` y `PagoTransferencia`.
- **`RepositorioJson<T>`:** clase base que lee y guarda cualquier archivo JSON de forma segura. Todos los repositorios heredan de ella.

### Polimorfismo
- `item.controlaInventario()`: un `Producto` responde `true` y un servicio responde `false`. Así el sistema sabe si debe descontar stock sin preguntar qué clase es.
- `item.getTipoCitaRequerida()`: `ServicioMedico` pide cita médica, `ServicioEstetico` pide cita de estética y `Producto` no pide cita.
- `pago.procesar(total)`: cada forma de pago valida a su manera (efectivo revisa que alcance el dinero y calcula el cambio; tarjeta confirma el cobro; transferencia pide folio).

---

## 4. Cómo funciona una venta paso a paso

1. **Inicio de sesión:** el usuario entra con su cuenta (`admin` / `1234` por defecto). `AutenticacionServicio` compara el hash SHA-256 con sal guardado en `usuarios.json`.
2. **Agregar al carrito (`+`):** `VentaServicio` revisa que haya stock disponible (existencias reales menos lo ya apartado en el carrito) y suma el elemento. El archivo `inventario.json` todavía no se modifica.
3. **Quitar del carrito (`-`):** se resta una unidad y se libera ese stock disponible en pantalla.
4. **Descuento por convenio:** si se elige un convenio (por ejemplo, refugio 10 % o asociación de rescate 15 %), se recalcula el descuento y el total.
5. **Método de pago:** se selecciona efectivo, tarjeta o transferencia y se valida el monto o folio.
6. **Citas:** si la venta incluye servicios médicos o de estética, se llenan los datos de la cita y `CitaServicio` verifica que no choque con otro horario ocupado.
7. **Generar ticket:** `VentaServicio.finalizarVenta` vuelve a validar el pago (por si cambió el total), descuenta el stock en `inventario.json`, guarda en `citas.json` y `ventas.json`, muestra el ticket y limpia la pantalla para la siguiente venta.

---

## 5. Pestaña Administrar

Esta pestaña solo aparece cuando inicia sesión un usuario con rol `ADMIN` y permite:

- **Registrar productos o servicios nuevos:** se elige el tipo, nombre, precio, unidad de venta (`pieza` o `kg`), stock inicial e imagen. Si es servicio, se desactivan unidad y stock. Al guardar, se copia la imagen, se genera el código siguiente (`PROD-009`, `MED-005`, etc.), se guarda en los JSON y se crea su tarjeta en pantalla.
- **Reponer inventario:** permite sumar más existencias a un producto que ya existe.

---

## 6. Cómo ejecutar el proyecto y las pruebas

```bash
# Ejecutar la aplicación
mvn clean javafx:run

# Ejecutar las pruebas unitarias
mvn test
```

Las pruebas usan carpetas temporales para verificar stock, descuentos, pagos, citas y archivos JSON sin modificar los datos reales del sistema[cite: 1].
