# ReparaTec — Servicio técnico (EFT DSY1102)

Aplicación de escritorio JavaFX para registrar los equipos (celulares, notebooks y consolas)
que ingresan a reparación, con su dueño, su estado y el costo de la reparación.
Docker levanta **solo MySQL**; la app corre en IntelliJ y se conecta a `localhost:3309`.

Integrantes: Aaron Echezuria · Jhonier Alejandro Benavides
Variante sorteada: **R4** (descuento por cantidad) · **I1** (tema acorde al contexto)

## Puesta en marcha
1. En una terminal, en la raíz del proyecto: `docker compose up -d`
2. Esperar a que `docker compose ps` diga **healthy** (la primera vez tarda ~30 s).
3. En IntelliJ: recargar Maven y ejecutar `App`. La tabla muestra los 6 equipos de `sql/02_poblar_reparatec.sql`.

Los scripts de `sql/` se ejecutan **solo la primera vez** (volumen vacío).
Para volver a cargarlos: `docker compose down -v` (borra los datos) y luego `docker compose up -d`.

MySQL Workbench: host `127.0.0.1`, puerto `3309`, usuario `reparatec_app`, clave `Reparatec2026`.

## Estructura (MVC + DAO/Repository)
```
cl.duoc.reparatec
├── App.java                       arranque: carga main-view.fxml y la hoja de estilos
├── model/                         POO, sin JavaFX ni SQL
│   ├── Equipo (abstracta)         datos comunes, validaciones, estados, calcularCosto() y su sobrecarga
│   ├── Celular, Notebook, Consola cada uno con su regla de costo (polimorfismo)
│   ├── Respaldable (interfaz)     la implementan Celular y Notebook
│   └── Dueno                      entidad relacionada (un dueño, muchos equipos)
├── dao/
│   ├── ConexionBD                 único lugar con URL, usuario y clave
│   ├── DuenoDao, EquipoDao<T>     interfaces (el contrato)
│   └── MySql...Dao                implementaciones con PreparedStatement
├── repository/
│   └── ReparaTecRepository        centraliza las operaciones; recibe los DAO por constructor
└── controller/
    ├── MainController             tabla, búsqueda en tiempo real, eliminar, abrir formulario
    └── EquipoFormController       formulario de registro/edición (vista secundaria)
resources/cl/duoc/reparatec/view/  main-view.fxml, equipo-form-view.fxml, estilos.css
sql/                               01_crear_reparatec.sql, 02_poblar_reparatec.sql, MER_reparatec.png
```

## Reglas del negocio
| Regla | Dónde está |
|---|---|
| Número de orden `OT-00000`, único, no editable | `Equipo` (formato, `final`), `ReparaTecRepository.registrar` (no repetido), formulario bloquea el campo al editar |
| Estados Recibido → En diagnóstico → En reparación → Listo → Entregado, solo avanzan | `Equipo.ESTADOS`, `getEstadosPermitidos()`, `puedeCambiarA()` |
| Celular $25.000 (+$30.000 trizado), Notebook $40.000 (+$10.000 macOS), Consola $30.000 (+$5.000 por control), +$8.000 respaldo | `calcularCosto()` de cada clase |
| R4: 3 o más equipos del mismo dueño → 10 % menos en cada uno | `Equipo.calcularCosto(int)` (sobrecarga) y `ReparaTecRepository.calcularCostoFinal` |
| RUT `12345678-9`, teléfono de 9 dígitos | `Dueno` |

## Errores comunes
| Mensaje | Causa |
|---|---|
| `Communications link failure` | El contenedor no está arriba o aún no está *healthy*. |
| `Access denied for user 'reparatec_app'` | La clave de `ConexionBD.java` no es igual a `MYSQL_PASSWORD`, o se cambió después del primer arranque (hacer `down -v`). |
| `port is already allocated` | Otro programa usa el 3309: cambiarlo en `docker-compose.yml` y en la `URL` de `ConexionBD.java`. |
