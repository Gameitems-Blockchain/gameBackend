# gameBackend

Servidor del juego de **GameItems** (Spring Boot 3.4, Java 21, Maven, H2, Web3j).
Administra lo que vive fuera de la blockchain (misiones, monedas, tienda y la **piedra morada**) y es el único que habla con el contrato, a través de `GameItemsGateway`.

## Requisitos

- JDK 21 o superior (se compila con `release 21`) y Maven 3.9.
- Un nodo de Hardhat con los contratos desplegados (ver el README de `gameContracts`).

## Configuración

| Qué | Dónde |
|---|---|
| Puerto 8080, ruta base `/api`, CORS solo para `http://localhost:4200` | `application.yml` |
| RPC (`gameitems.blockchain.rpc-url`) y red (`gameitems.blockchain.red`, lee `blockchain/<red>.json`) | `application.yml` |
| Direcciones de los contratos (opcional, pisan al JSON) | `gameitems.blockchain.contract-address` y `arena-address` |
| Niveles que sube cada piedra | `gameitems.juego.niveles-por-piedra` (5) |
| Clave privada de la **Cuenta del juego** | variable `GAME_ACCOUNT_PRIVATE_KEY` o `src/main/resources/application-local.yml` (ignorado por Git) |

Copiar `application-local.example.yml` a `application-local.yml` y poner la clave de la cuenta #1 de Hardhat. **La clave va entre comillas** (sin comillas, YAML la lee como número y se rompe).
El archivo `blockchain/localhost.json` y los ABI los copia el script de despliegue de `gameContracts`.

## Arranque

```powershell
mvn clean install
mvn spring-boot:run
```

Si se vuelve a desplegar en el mismo nodo cambian las direcciones del contrato: reiniciar el backend. Perfil Sepolia: `mvn spring-boot:run "-Dspring-boot.run.profiles=sepolia"` con `SEPOLIA_RPC_URL`.

## Pruebas

```powershell
mvn test
```

Servicios con Mockito (gateway simulado), validación y errores de la API con `@WebMvcTest`, y una prueba de arranque con H2 en memoria.

## API (prefijo `/api`)

| Método y ruta | Qué hace |
|---|---|
| `GET /jugadores/{wallet}` | Devuelve al jugador y lo crea si no existe. |
| `GET /jugadores/{wallet}/inventario` | Ítems on-chain, monedas y piedras. |
| `GET /misiones?wallet=` | Misiones; con `wallet`, marca las completadas. |
| `POST /misiones/{id}/completar` | Body `{ "wallet": "0x..." }`. Suma monedas. Una vez por misión (409 si se repite). |
| `GET /tienda/productos` | Catálogo (piedra morada: 100 monedas). |
| `POST /tienda/comprar` | Body `{ "wallet", "productoId", "cantidad" }`. 409 si faltan monedas. |
| `POST /items/{id}/usar-piedra` | Body `{ "wallet" }`. Valida dueño on-chain, descuenta la piedra y pide `subirNivel` (+5 niveles, tope 50). Devuelve el hash. |
| `GET /arena/{id}/elegible?wallet=` | Consulta a `ArenaExterna` si el ítem puede entrar y el motivo si no. |

Errores uniformes `{ estado, error, mensaje, fecha }` en español: 400 datos inválidos, 403 ítem de otra wallet, 404 no existe, 409 regla de negocio, 502 fallo o rechazo de la blockchain.

Las misiones y la tienda se cargan solas al primer arranque. La base H2 queda en `data/` (ignorada por Git); borrar esa carpeta reinicia el progreso de todos los jugadores.
