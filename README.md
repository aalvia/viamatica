# viamatica

Gestión de turnos y caja.
hora de iniciar la prueba 8:15 pm
## Cómo levantarlo

Desde la raíz del repositorio, con Docker en marcha y los puertos 5432, 8080 y 4200 libres:

```powershell
docker compose up -d --build
```

El backend espera a que la base esté lista. La primera vez puede tardar unos minutos. Para ver el estado:

```powershell
docker compose ps
```

Para detenerlo:

```powershell
docker compose down
```

## Dónde queda publicado

| Qué | URL |
|---|---|
| Aplicación | http://localhost:4200 |
| API | http://localhost:8080/api |
| API a través del frontend | http://localhost:4200/api |
| Swagger | http://localhost:8080/api/swagger-ui.html |

La base PostgreSQL queda en `localhost:5432` (base `viamatica`, usuario `viamatica`, contraseña `viamatica`).

## Usuarios de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin123 | Admin1234 | Administrador |
| gestor123 | Gestor1234 | Gestor |
| cajero123 | Cajero1234 | Cajero |
| cajero234 | Cajero2345 | Cajero |
| cliente123 | Cliente1234 | Cliente |
| gestor234 | Gestor2345 | Gestor pendiente de aprobación |



Así se usa, en orden:

Cliente se registra solo → pide el turno AC (contratación).
Gestor (gestor123) ve el turno sin caja y lo asigna a Caja Matriz Centro.
Cajero (cajero123) abre sesión en esa caja (no en Agencia Norte).
En Buscar cliente pone la cédula → salen ficha completa, turno y botón Atender.
Atiende, contrata (ya salen las formas de pago), cobra, cambia servicio, cambia pago o cancela.