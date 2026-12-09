# PLAN DE MIGRACIÓN COMPLETO: Spring Boot → Laravel

## INSTRUCCIONES PARA EL AGENTE

Este documento contiene TODO lo necesario para reconstruir el proyecto "Sistema de Ventas Electrónicos" desde cero en Laravel. El agente NO necesita acceder al código original. Todo está aquí.

**Proyecto actual:** Java 21 / Spring Boot 3.5.15 / MariaDB / JWT manual
**Objetivo:** Laravel 11+ / Sanctum o JWT / MariaDB

---

## 1. ENTORNO

```bash
laravel new sistema-ventas
cd sistema-ventas
composer require tymon/jwt-auth
composer require mercadopago/dx-php
composer require cloudinary/cloudinary_php
```

**.env:**
```
DB_CONNECTION=mysql
DB_HOST=127.0.0.1
DB_PORT=3307
DB_DATABASE=johandev_mibase
DB_USERNAME=johandev_johandev
DB_PASSWORD=TU_PASSWORD

JWT_SECRET=tu-secreto-jwt-aqui
JWT_EXPIRATION_MINUTES=120
JWT_REFRESH_EXPIRATION_MINUTES=720

MP_ACCESS_TOKEN=tu-token-mercado-pago
MP_PUBLIC_KEY=tu-public-key-mercado-pago
BASE_URL=https://tu-dominio.com

CLOUDINARY_CLOUD_NAME=tu-cloud-name
CLOUDINARY_API_KEY=tu-api-key
CLOUDINARY_API_SECRET=tu-api-secret
```

---

## 2. BASE DE DATOS - 13 MIGRACIONES

### Migración 1: create_roles_table
```
Tabla: roles
- id          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- nombre_rol  VARCHAR(50) NOT NULL UNIQUE
- created_at  TIMESTAMP NULL
- updated_at  TIMESTAMP NULL
```

### Migración 2: create_usuarios_table
```
Tabla: usuarios
- id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_rol          BIGINT UNSIGNED NOT NULL (FK -> roles.id)
- nombres         VARCHAR(100) NOT NULL
- apellidos       VARCHAR(100) NOT NULL
- telefono        VARCHAR(20) NULL
- estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
- fecha_registro  DATETIME NOT NULL
- created_at      TIMESTAMP NULL
- updated_at      TIMESTAMP NULL
```

### Migración 3: create_autenticacion_table
```
Tabla: autenticacion
- id             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_usuario     BIGINT UNSIGNED NOT NULL UNIQUE (FK -> usuarios.id)
- correo         VARCHAR(150) NOT NULL UNIQUE
- password_hash  VARCHAR(255) NOT NULL
- ultimo_acceso  DATETIME NULL
- created_at     TIMESTAMP NULL
- updated_at     TIMESTAMP NULL
```

### Migración 4: create_clientes_table
```
Tabla: clientes
- id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- nombres         VARCHAR(100) NOT NULL
- apellidos       VARCHAR(100) NOT NULL
- correo          VARCHAR(150) NOT NULL UNIQUE
- telefono        VARCHAR(20) NULL
- direccion       VARCHAR(255) NULL
- estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
- fecha_registro  DATETIME NOT NULL
- created_at      TIMESTAMP NULL
- updated_at      TIMESTAMP NULL
```

### Migración 5: create_cliente_autenticacion_table
```
Tabla: cliente_autenticacion
- id                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_cliente        BIGINT UNSIGNED NOT NULL UNIQUE (FK -> clientes.id)
- correo            VARCHAR(150) NOT NULL UNIQUE
- password_hash     VARCHAR(255) NOT NULL
- ultimo_acceso     DATETIME NULL
- created_at        TIMESTAMP NULL
- updated_at        TIMESTAMP NULL
```

### Migración 6: create_categorias_table
```
Tabla: categorias
- id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- nombre       VARCHAR(100) NOT NULL
- descripcion  TEXT NULL
- imagen_url   TEXT NULL
- orden        INTEGER NOT NULL DEFAULT 0
- estado       VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
- created_at   TIMESTAMP NULL
- updated_at   TIMESTAMP NULL
```

### Migración 7: create_productos_table
```
Tabla: productos
- id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_categoria    BIGINT UNSIGNED NOT NULL (FK -> categorias.id)
- codigo_sku      VARCHAR(50) NOT NULL UNIQUE
- nombre          VARCHAR(150) NOT NULL
- descripcion     TEXT NULL
- precio          DECIMAL(10,2) NOT NULL
- stock           INTEGER NOT NULL
- marca           VARCHAR(100) NULL
- imagen          VARCHAR(255) NULL
- estado          VARCHAR(20) NOT NULL DEFAULT 'ACTIVO'
- fecha_registro  DATETIME NOT NULL
- created_at      TIMESTAMP NULL
- updated_at      TIMESTAMP NULL
```

### Migración 8: create_ventas_table
```
Tabla: ventas
- id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_cliente      BIGINT UNSIGNED NOT NULL (FK -> clientes.id)
- id_vendedor     BIGINT UNSIGNED NULL (FK -> usuarios.id)
- fecha_venta     DATETIME NOT NULL
- total           DECIMAL(10,2) NOT NULL
- estado          VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE_PAGO'
- created_at      TIMESTAMP NULL
- updated_at      TIMESTAMP NULL
```

### Migración 9: create_detalles_venta_table
```
Tabla: detalles_venta
- id                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_venta          BIGINT UNSIGNED NOT NULL (FK -> ventas.id)
- id_producto       BIGINT UNSIGNED NOT NULL (FK -> productos.id)
- cantidad          INTEGER NOT NULL
- precio_unitario   DECIMAL(10,2) NOT NULL
- subtotal          DECIMAL(10,2) NOT NULL
- created_at        TIMESTAMP NULL
- updated_at        TIMESTAMP NULL
```

### Migración 10: create_pagos_table
```
Tabla: pagos
- id                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_venta           BIGINT UNSIGNED NOT NULL (FK -> ventas.id)
- proveedor          VARCHAR(30) NOT NULL
- external_id        VARCHAR(200) NULL
- preference_id      VARCHAR(200) NULL
- estado             VARCHAR(30) NOT NULL DEFAULT 'CREADO'
- monto              DECIMAL(10,2) NOT NULL
- payment_id_mp      VARCHAR(200) NULL
- fecha_creacion     DATETIME NOT NULL
- fecha_confirmacion DATETIME NULL
- created_at         TIMESTAMP NULL
- updated_at         TIMESTAMP NULL
```

### Migración 11: create_envios_table
```
Tabla: envios
- id                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- id_venta           BIGINT UNSIGNED NOT NULL UNIQUE (FK -> ventas.id)
- direccion_entrega  VARCHAR(255) NOT NULL
- distrito           VARCHAR(100) NOT NULL
- fecha_despacho     DATETIME NULL
- fecha_entrega      DATETIME NULL
- costo_envio        DECIMAL(10,2) NOT NULL
- estado_envio       VARCHAR(20) NOT NULL DEFAULT 'PREPARACION'
- created_at         TIMESTAMP NULL
- updated_at         TIMESTAMP NULL
```

### Migración 12: create_banners_table
```
Tabla: banners
- id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- titulo       VARCHAR(150) NOT NULL
- subtitulo    VARCHAR(200) NULL
- descripcion  TEXT NULL
- imagen_url   TEXT NULL
- enlace       VARCHAR(255) NULL
- orden        INTEGER NOT NULL DEFAULT 0
- pagina       VARCHAR(50) NOT NULL DEFAULT 'home'
- activo       VARCHAR(2) NOT NULL DEFAULT 'SI'
- created_at   TIMESTAMP NULL
- updated_at   TIMESTAMP NULL
```

### Migración 13: create_contenido_pagina_table
```
Tabla: contenido_pagina
- id           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY
- vista        VARCHAR(50) NOT NULL
- clave        VARCHAR(100) NOT NULL
- valor_texto  TEXT NULL
- imagen_url   TEXT NULL
- activo       VARCHAR(2) NOT NULL DEFAULT 'SI'
- created_at   TIMESTAMP NULL
- updated_at   TIMESTAMP NULL

UNIQUE INDEX: (vista, clave)
```

---

## 3. MODELOS ELOQUENT (13 modelos)

### Rol.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Rol extends Model
{
    protected $table = 'roles';
    protected $fillable = ['nombre_rol'];

    public function usuarios()
    {
        return $this->hasMany(Usuario::class, 'id_rol');
    }
}
```

### Usuario.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Usuario extends Model
{
    protected $table = 'usuarios';
    protected $fillable = ['id_rol', 'nombres', 'apellidos', 'telefono', 'estado', 'fecha_registro'];
    protected $casts = ['fecha_registro' => 'datetime'];

    public function rol()
    {
        return $this->belongsTo(Rol::class, 'id_rol');
    }

    public function autenticacion()
    {
        return $this->hasOne(Autenticacion::class, 'id_usuario');
    }

    public function scopeActivos(Builder $query)
    {
        return $query->where('estado', 'ACTIVO');
    }
}
```

### Autenticacion.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Autenticacion extends Model
{
    protected $table = 'autenticacion';
    protected $fillable = ['id_usuario', 'correo', 'password_hash', 'ultimo_acceso'];
    protected $casts = ['ultimo_acceso' => 'datetime'];

    public function usuario()
    {
        return $this->belongsTo(Usuario::class, 'id_usuario');
    }
}
```

### Cliente.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Cliente extends Model
{
    protected $table = 'clientes';
    protected $fillable = ['nombres', 'apellidos', 'correo', 'telefono', 'direccion', 'estado', 'fecha_registro'];
    protected $casts = ['fecha_registro' => 'datetime'];

    public function autenticacion()
    {
        return $this->hasOne(ClienteAutenticacion::class, 'id_cliente');
    }

    public function ventas()
    {
        return $this->hasMany(Venta::class, 'id_cliente');
    }

    public function scopeActivos(Builder $query)
    {
        return $query->where('estado', 'ACTIVO');
    }
}
```

### ClienteAutenticacion.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ClienteAutenticacion extends Model
{
    protected $table = 'cliente_autenticacion';
    protected $fillable = ['id_cliente', 'correo', 'password_hash', 'ultimo_acceso'];
    protected $casts = ['ultimo_acceso' => 'datetime'];

    public function cliente()
    {
        return $this->belongsTo(Cliente::class, 'id_cliente');
    }
}
```

### Categoria.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Categoria extends Model
{
    protected $table = 'categorias';
    protected $fillable = ['nombre', 'descripcion', 'imagen_url', 'orden', 'estado'];

    public function productos()
    {
        return $this->hasMany(Producto::class, 'id_categoria');
    }

    public function scopeActivos(Builder $query)
    {
        return $query->where('estado', 'ACTIVO');
    }
}
```

### Producto.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Producto extends Model
{
    protected $table = 'productos';
    protected $fillable = ['id_categoria', 'codigo_sku', 'nombre', 'descripcion', 'precio', 'stock', 'marca', 'imagen', 'estado', 'fecha_registro'];
    protected $casts = ['precio' => 'decimal:2', 'fecha_registro' => 'datetime'];

    public function categoria()
    {
        return $this->belongsTo(Categoria::class, 'id_categoria');
    }

    public function scopeActivos(Builder $query)
    {
        return $query->where('estado', 'ACTIVO');
    }
}
```

### Venta.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Venta extends Model
{
    protected $table = 'ventas';
    protected $fillable = ['id_cliente', 'id_vendedor', 'fecha_venta', 'total', 'estado'];
    protected $casts = ['total' => 'decimal:2', 'fecha_venta' => 'datetime'];

    public function cliente()
    {
        return $this->belongsTo(Cliente::class, 'id_cliente');
    }

    public function vendedor()
    {
        return $this->belongsTo(Usuario::class, 'id_vendedor');
    }

    public function detalles()
    {
        return $this->hasMany(DetalleVenta::class, 'id_venta');
    }

    public function pagos()
    {
        return $this->hasMany(Pago::class, 'id_venta');
    }

    public function envio()
    {
        return $this->hasOne(Envio::class, 'id_venta');
    }

    public function scopePorEstado(Builder $query, $estado)
    {
        return $query->where('estado', $estado);
    }

    public function scopePorCliente(Builder $query, $idCliente)
    {
        return $query->where('id_cliente', $idCliente);
    }

    public function scopePorVendedor(Builder $query, $idVendedor)
    {
        return $query->where('id_vendedor', $idVendedor);
    }
}
```

### DetalleVenta.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class DetalleVenta extends Model
{
    protected $table = 'detalles_venta';
    protected $fillable = ['id_venta', 'id_producto', 'cantidad', 'precio_unitario', 'subtotal'];
    protected $casts = ['precio_unitario' => 'decimal:2', 'subtotal' => 'decimal:2'];

    protected static function boot()
    {
        parent::boot();
        static::saving(function ($detalle) {
            if ($detalle->cantidad != null && $detalle->precio_unitario != null) {
                $detalle->subtotal = $detalle->precio_unitario * $detalle->cantidad;
            }
        });
    }

    public function venta()
    {
        return $this->belongsTo(Venta::class, 'id_venta');
    }

    public function producto()
    {
        return $this->belongsTo(Producto::class, 'id_producto');
    }
}
```

### Pago.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Pago extends Model
{
    protected $table = 'pagos';
    protected $fillable = ['id_venta', 'proveedor', 'external_id', 'preference_id', 'estado', 'monto', 'payment_id_mp', 'fecha_creacion', 'fecha_confirmacion'];
    protected $casts = ['monto' => 'decimal:2', 'fecha_creacion' => 'datetime', 'fecha_confirmacion' => 'datetime'];

    public function venta()
    {
        return $this->belongsTo(Venta::class, 'id_venta');
    }
}
```

### Envio.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class Envio extends Model
{
    protected $table = 'envios';
    protected $fillable = ['id_venta', 'direccion_entrega', 'distrito', 'fecha_despacho', 'fecha_entrega', 'costo_envio', 'estado_envio'];
    protected $casts = ['costo_envio' => 'decimal:2', 'fecha_despacho' => 'datetime', 'fecha_entrega' => 'datetime'];

    public function venta()
    {
        return $this->belongsTo(Venta::class, 'id_venta');
    }
}
```

### Banner.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Builder;

class Banner extends Model
{
    protected $table = 'banners';
    protected $fillable = ['titulo', 'subtitulo', 'descripcion', 'imagen_url', 'enlace', 'orden', 'pagina', 'activo'];

    public function scopePorPagina(Builder $query, $pagina)
    {
        return $query->where('pagina', $pagina);
    }

    public function scopeActivos(Builder $query)
    {
        return $query->where('activo', 'SI');
    }
}
```

### ContenidoPagina.php
```php
<?php
namespace App\Models;

use Illuminate\Database\Eloquent\Model;

class ContenidoPagina extends Model
{
    protected $table = 'contenido_pagina';
    protected $fillable = ['vista', 'clave', 'valor_texto', 'imagen_url', 'activo'];

    protected static function boot()
    {
        parent::boot();
        static::saving(function ($contenido) {
            $existe = static::where('vista', $contenido->vista)
                ->where('clave', $contenido->clave)
                ->where('id', '!=', $contenido->id ?? 0)
                ->exists();
            if ($existe) {
                throw new \Exception("Ya existe contenido para vista '{$contenido->vista}' y clave '{$contenido->clave}'");
            }
        });
    }
}
```

---

## 4. AUTENTICACIÓN JWT

### AuthController.php
```php
<?php
namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Autenticacion;
use App\Models\ClienteAutenticacion;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Hash;
use Firebase\JWT\JWT;
use Firebase\JWT\Key;

class AuthController extends Controller
{
    public function login(Request $request)
    {
        $request->validate(['correo' => 'required|email', 'contrasena' => 'required']);

        $autenticacion = Autenticacion::where('correo', $request->correo)->first();
        if (!$autenticacion || !Hash::check($request->contrasena, $autenticacion->password_hash)) {
            return response()->json(['message' => 'Credenciales invalidas'], 401);
        }

        $autenticacion->ultimo_acceso = now();
        $autenticacion->save();

        $rol = $autenticacion->usuario->rol->nombre_rol;
        $token = $this->generateToken($autenticacion->correo, $rol, config('jwt.expiration_minutes'));
        $refreshToken = $this->generateToken($autenticacion->correo, $rol, config('jwt.refresh_expiration_minutes'));

        return response()->json([
            'token' => $token,
            'refreshToken' => $refreshToken,
            'tipo' => 'Bearer',
            'usuario' => $autenticacion->usuario,
            'rol' => $rol
        ]);
    }

    public function refresh(Request $request)
    {
        $request->validate(['refreshToken' => 'required']);
        try {
            $decoded = JWT::decode($request->refreshToken, new Key(config('jwt.secret'), 'HS256'));
            $correo = $decoded->sub;
            $autenticacion = Autenticacion::where('correo', $correo)->first();
            if (!$autenticacion) return response()->json(['message' => 'Token invalido'], 401);
            $rol = $autenticacion->usuario->rol->nombre_rol;
            $token = $this->generateToken($correo, $rol, config('jwt.expiration_minutes'));
            return response()->json(['token' => $token, 'tipo' => 'Bearer']);
        } catch (\Exception $e) {
            return response()->json(['message' => 'Token invalido'], 401);
        }
    }

    private function generateToken($correo, $rol, $minutes)
    {
        $payload = [
            'iss' => 'sistema-ventas',
            'sub' => $correo,
            'role' => $rol,
            'iat' => now()->timestamp,
            'exp' => now()->addMinutes($minutes)->timestamp
        ];
        return JWT::encode($payload, config('jwt.secret'), 'HS256');
    }
}
```

### Rutas públicas (sin auth):
```
POST /api/auth/login
POST /api/auth/refresh
GET  /api/tienda/productos
GET  /api/tienda/productos-comprados
GET  /api/tienda/productos/{id}
POST /api/tienda/registro
POST /api/tienda/login
GET  /api/categorias/activas
GET  /api/contenido/**
POST /api/pagos/webhook/mercadopago
GET  /api/pagos/retorno
```

---

## 5. CONTROLADORES (14 controladores)

### AuthController.php — Base: /api/auth
| Método | Ruta | Auth | Body/Params | Response |
|--------|------|------|-------------|----------|
| POST | /login | Publico | {correo, contrasena} | {token, refreshToken, tipo, usuario, rol} |
| POST | /refresh | Publico | {refreshToken} | {token, tipo} |

### RolController.php — Base: /api/roles — Auth: ADMIN
| Método | Ruta | Response |
|--------|------|----------|
| GET | / | Lista todos los roles |
| GET | /{id} | Rol por ID |
| GET | /nombre/{nombreRol} | Rol por nombre |
| POST | / | Crear rol |
| PUT | /{id} | Actualizar rol |
| DELETE | /{id} | Eliminar rol (204) |

### UsuarioController.php — Base: /api/usuarios — Auth: ADMIN
| Método | Ruta | Body |
|--------|------|------|
| GET | / | Lista usuarios |
| GET | /activos | Solo activos |
| GET | /{id} | Por ID |
| POST | / | {id_rol, nombres, apellidos, telefono, correo, contrasena} |
| PUT | /{id} | Objeto usuario completo |
| DELETE | /{id} | Desactivar (estado=INACTIVO) |

### ClienteController.php — Base: /api/clientes — Auth: ADMIN/VENDEDOR (lectura), ADMIN (escritura)
| Método | Ruta | Auth |
|--------|------|------|
| GET | / | ADMIN/VENDEDOR |
| GET | /activos | ADMIN/VENDEDOR |
| GET | /{id} | ADMIN/VENDEDOR |
| GET | /correo/{correo} | ADMIN/VENDEDOR |
| POST | / | ADMIN |
| PUT | /{id} | ADMIN |
| DELETE | /{id} | ADMIN (desactivar) |
| PATCH | /{id}/estado | ADMIN {estado: "ACTIVO"/"INACTIVO"} |

### CategoriaController.php — Base: /api/categorias
| Método | Ruta | Auth |
|--------|------|------|
| GET | / | ADMIN/VENDEDOR |
| GET | /activas | Publico |
| GET | /{id} | ADMIN/VENDEDOR |
| POST | / | ADMIN |
| PUT | /{id} | ADMIN |
| DELETE | /{id} | ADMIN (desactivar) |

### ProductoController.php — Base: /api/productos
| Método | Ruta | Auth |
|--------|------|------|
| GET | / | ADMIN/VENDEDOR |
| GET | /activos | ADMIN/VENDEDOR |
| GET | /categoria/{idCategoria} | ADMIN/VENDEDOR |
| GET | /{id} | ADMIN/VENDEDOR |
| GET | /sku/{codigoSku} | ADMIN/VENDEDOR |
| POST | / | ADMIN |
| PUT | /{id} | ADMIN |
| DELETE | /{id} | ADMIN (desactivar) |
| PATCH | /{id}/estado | ADMIN {estado: "ACTIVO"/"INACTIVO"} |

### VentaController.php — Base: /api/ventas — Auth: ADMIN/VENDEDOR
| Método | Ruta | Auth extra |
|--------|------|------------|
| GET | / | ADMIN/VENDEDOR |
| GET | /estado/{estado} | ADMIN/VENDEDOR |
| GET | /cliente/{idCliente} | ADMIN/VENDEDOR |
| GET | /vendedor/{idUsuario} | ADMIN/VENDEDOR |
| GET | /{id} | ADMIN/VENDEDOR |
| POST | / | ADMIN |
| PUT | /{id} | ADMIN |
| PATCH | /{id}/estado | ADMIN/VENDEDOR {estado: "PENDIENTE_PAGO"/"PAGADA"/"CANCELADA"/"RECHAZADA"} |

### DetalleVentaController.php — Base: /api/detalles-venta — Auth: ADMIN/VENDEDOR
| Método | Ruta |
|--------|------|
| GET | / |
| GET | /venta/{idVenta} |
| GET | /producto/{idProducto} |
| GET | /productos-comprados |
| GET | /{id} |
| POST | / (ADMIN) |
| PUT | /{id} (ADMIN) |
| DELETE | /{id} (ADMIN, 204) |

### PagoController.php — Base: /api/pagos
| Método | Ruta | Auth |
|--------|------|------|
| POST | /webhook/mercadopago | Publico — Recibe JSON de MercadoPago |
| GET | /retorno | Publico — Params: status, id_venta, collection_id, payment_id, collection_status. Retorna HTML redirect a tienda.html?payment=success/pending/failure&id_venta=X |
| GET | /estado/{idVenta} | ADMIN/VENDEDOR |

### EnvioController.php — Base: /api/envios — Auth: ADMIN/VENDEDOR
| Método | Ruta |
|--------|------|
| GET | / |
| GET | /estado/{estadoEnvio} |
| GET | /{id} |
| GET | /venta/{idVenta} |
| POST | / (ADMIN) |
| PUT | /{id} (ADMIN) |
| PATCH | /{id}/estado {estadoEnvio: "PREPARACION"/"EN_CAMINO"/"ENTREGADO"/"CANCELADO"} |

### DashboardController.php — Base: /api/dashboard — Auth: ADMIN/VENDEDOR
| Método | Ruta | Response |
|--------|------|----------|
| GET | /resumen | {productos, stockTotal, ventas, totalVentas, usuariosActivos, clientesActivos, enviosActivos, bajoStock} |

### ContenidoController.php — Base: /api/contenido — Publico
| Método | Ruta | Params |
|--------|------|--------|
| GET | /banners | ?pagina=home (default: home) |
| GET | /{vista} | Retorna {clave: valor, ...} |
| GET | /{vista}/{clave} | Retorna solo el valor string |

### AdminContenidoController.php — Base: /api/admin — Auth: requerida
| Método | Ruta |
|--------|------|
| GET | /banners |
| GET | /banners/{id} |
| POST | /banners |
| PUT | /banners/{id} |
| DELETE | /banners/{id} |
| GET | /contenido?vista=X (opcional) |
| GET | /contenido/{id} |
| POST | /contenido |
| PUT | /contenido/{id} |
| DELETE | /contenido/{id} |
| POST | /upload — FormData file, retorna {url: "..."} |

---

## 6. SERVICIOS

### TiendaService.php
```php
// Listar productos activos con stock > 0
listarProductos(): Retorna array de {idProducto, codigoSku, nombre, descripcion, precio, stock, marca, imagen, categoria}

// Obtener producto por ID (solo ACTIVO)
obtenerProducto($id): ProductoTiendaResponse

// Registro de cliente
registrarCliente($nombres, $apellidos, $correo, $telefono, $direccion, $contrasena):
  - Verificar correo no exista
  - Crear Cliente
  - Crear ClienteAutenticacion con password hasheado
  - Retornar {token, refreshToken, tipo, cliente}

// Login cliente
loginCliente($correo, $contrasena):
  - Buscar en cliente_autenticacion por correo
  - Verificar password
  - Actualizar ultimo_acceso
  - Retornar {token, refreshToken, tipo, cliente}

// Checkout (sin pago)
checkout($correoCliente, $items, $direccionEntrega, $distrito, $costoEnvio):
  - Validar carrito no vacio
  - Buscar cliente por correo
  - Crear Venta (estado=PENDIENTE_PAGO, total=0)
  - Por cada item: validar stock, crear DetalleVenta, calcular subtotal
  - Sumar subtotales + costo envio = total venta
  - Crear Envio (estado=PREPARACION)
  - Retornar venta con detalles

// Checkout con pago
checkoutConPago($correoCliente, $items, ...):
  - Ejecutar checkout()
  - Llamar a PagoService.crearPreferencia()
  - Retornar {idVenta, paymentUrl, status, estado}

// Historial de compras
misCompras($correoCliente): Lista de VentaClienteResponse
```

### PagoService.php
```php
// Crear preferencia MercadoPago
crearPreferencia(Venta $venta):
  - Construir body: items[{id, title, quantity, unit_price}], external_reference, back_urls{success,pending,failure}, notification_url, auto_return
  - POST a https://api.mercadopago.com/checkout/preferences con Bearer token
  - Guardar Pago (proveedor=MERCADO_PAGO, estado=CREADO)
  - Retornar {idVenta, paymentUrl: init_point, status, estado}

// Procesar webhook
procesarWebhook($body):
  - Verificar type=="payment"
  - Extraer data.id (paymentId)
  - GET https://api.mercadopago.com/v1/payments/{paymentId}
  - Extraer external_reference (idVenta) y status
  - Llamar aplicarEstadoPago()

// Verificar pago especifico
verificarPagoMp($idVenta, $paymentId):
  - GET https://api.mercadopago.com/v1/payments/{paymentId}
  - Llamar aplicarEstadoPago()

// Verificar y pagar si aprobado
verificarYPagarSiAprobado($idVenta):
  - GET https://api.mercadopago.com/v1/payments/search?external_reference={idVenta}
  - Llamar aplicarEstadoPago()

// Aplicar estado
aplicarEstadoPago($idVenta, $mpStatus, $mpPaymentId):
  - approved -> pago=APROBADO, venta=PAGADA, descontar stock
  - pending/in_process -> pago=PENDIENTE
  - rejected -> pago=RECHAZADO, venta=RECHAZADA
  - cancelled/refunded -> pago=CANCELADO, venta=CANCELADA

// Descontar stock
descontarStock(Venta $venta):
  - Por cada detalle: producto.stock -= detalle.cantidad
```

### AuthService.php
```php
login($correo, $contrasena):
  - Buscar en autenticacion por correo
  - Verificar password
  - Actualizar ultimo_acceso
  - Generar token + refreshToken
  - Retornar {token, refreshToken, tipo, usuario, rol}

refresh($refreshToken):
  - Extraer subject (correo)
  - Buscar autenticacion
  - Generar nuevo token
  - Retornar {token, tipo}
```

### CloudinaryService.php
```php
subirImagen(MultipartFile $file): string URL
eliminarImagen(string $url): void
```

### DashboardService.php
```php
resumen():
  - productos: count(Productos)
  - stockTotal: sum(stock)
  - ventas: count(Ventas)
  - totalVentas: sum(total)
  - usuariosActivos: count(usuarios WHERE estado=ACTIVO)
  - clientesActivos: count(clientes WHERE estado=ACTIVO)
  - enviosActivos: count(envios WHERE estado != ENTREGADO)
  - bajoStock: count(productos WHERE stock <= 5)
```

### ContenidoService.php
```php
obtenerBannersActivos($pagina): Lista de Banner activos por pagina
obtenerContenidoVista($vista): Array [clave => valor] de ContenidoPagina activo
obtenerContenidoClave($vista, $clave): String valor
// CRUD para banners y contenido (admin)
```

---

## 7. DATOS SEEDER (DatabaseSeeder.php)

### Roles
- ADMIN
- VENDEDOR

### Usuarios (password: 123456)
| Nombre | Apellido | Correo | Telefono | Rol |
|--------|----------|--------|----------|-----|
| Admin | Sistema | admin@ventas.com | 999111222 | ADMIN |
| Carla | Vendedora | vendedor@ventas.com | 988777666 | VENDEDOR |

### Cliente (password: 123456)
| Nombre | Apellido | Correo | Telefono | Direccion |
|--------|----------|--------|----------|-----------|
| Luis | Ramirez | cliente@ventas.com | 987654321 | Av. Los Componentes 245 |

### Categorias
| # | Nombre | Descripcion | Orden |
|---|--------|-------------|-------|
| 1 | Tarjetas graficas | GPUs para gaming, diseno y alto rendimiento. | 1 |
| 2 | Procesadores | CPUs modernas para equipos de escritorio. | 2 |
| 3 | Almacenamiento | SSD y unidades de alta velocidad. | 3 |
| 4 | Perifericos | Teclados, mouse, audifonos y mas. | 4 |
| 5 | Componentes | Motherboards, fuentes de poder y gabinetes. | 5 |

### Productos (50 productos)
| SKU | Nombre | Precio | Stock | Marca | Categoria |
|-----|--------|--------|-------|-------|-----------|
| RTX5070-001 | RTX 5070 Ti | 2899.90 | 12 | NVIDIA | Tarjetas graficas |
| RTX5060-001 | RTX 5060 | 1599.00 | 20 | NVIDIA | Tarjetas graficas |
| RTX4060-001 | RTX 4060 | 1299.00 | 25 | NVIDIA | Tarjetas graficas |
| RX7900-001 | RX 7900 XT | 2499.00 | 10 | AMD | Tarjetas graficas |
| RX7800-001 | RX 7800 XT | 1899.00 | 15 | AMD | Tarjetas graficas |
| RX7700-001 | RX 7700 XT | 1499.00 | 18 | AMD | Tarjetas graficas |
| ARC770-001 | Arc A770 | 1199.00 | 12 | Intel | Tarjetas graficas |
| ARC580-001 | Arc A580 | 899.00 | 16 | Intel | Tarjetas graficas |
| RTX3060-001 | RTX 3060 12GB | 999.00 | 22 | NVIDIA | Tarjetas graficas |
| RX6600-001 | RX 6600 XT | 799.00 | 20 | AMD | Tarjetas graficas |
| RYZEN9700-001 | Ryzen 7 9700X | 1399.00 | 18 | AMD | Procesadores |
| RYZEN7600-001 | Ryzen 5 7600X | 899.00 | 22 | AMD | Procesadores |
| RYZEN9900-001 | Ryzen 9 9900X | 1999.00 | 10 | AMD | Procesadores |
| RYZEN5700-001 | Ryzen 7 5700X | 699.00 | 25 | AMD | Procesadores |
| INTEL14700-001 | Intel Core i7-14700K | 1799.00 | 14 | Intel | Procesadores |
| INTEL14600-001 | Intel Core i5-14600K | 1299.00 | 20 | Intel | Procesadores |
| INTEL14900-001 | Intel Core i9-14900K | 2599.00 | 8 | Intel | Procesadores |
| INTEL13600-001 | Intel Core i5-13600K | 999.00 | 18 | Intel | Procesadores |
| RYZEN5600-001 | Ryzen 5 5600X | 599.00 | 30 | AMD | Procesadores |
| INTEL12400-001 | Intel Core i5-12400F | 499.00 | 28 | Intel | Procesadores |
| SSD2TB-001 | SSD NVMe 2TB | 499.90 | 30 | Kingston | Almacenamiento |
| SSD1TB-001 | SSD NVMe 1TB | 299.90 | 40 | Kingston | Almacenamiento |
| SSD500-001 | SSD NVMe 500GB | 149.90 | 50 | Samsung | Almacenamiento |
| HDD4TB-001 | HDD 4TB | 399.90 | 20 | Seagate | Almacenamiento |
| HDD2TB-001 | HDD 2TB | 249.90 | 25 | Western Digital | Almacenamiento |
| SSD4TB-001 | SSD SATA 4TB | 799.90 | 15 | Samsung | Almacenamiento |
| SSD2TBQ-001 | SSD NVMe 2TB QLC | 349.90 | 28 | Crucial | Almacenamiento |
| SSD1TBS-001 | SSD SATA 1TB | 179.90 | 35 | Kingston | Almacenamiento |
| SSD8TB-001 | SSD NVMe 8TB | 1499.90 | 8 | Samsung | Almacenamiento |
| HDD8TB-001 | HDD 8TB | 699.90 | 12 | Seagate | Almacenamiento |
| TECL001 | Teclado Mecanico RGB | 299.90 | 30 | Logitech | Perifericos |
| MOUS001 | Mouse Gamer 16000 DPI | 199.90 | 35 | Razer | Perifericos |
| AUDI001 | Audifonos Gamer 7.1 | 399.90 | 20 | HyperX | Perifericos |
| MONI001 | Monitor 27" 165Hz | 1499.90 | 15 | LG | Perifericos |
| MONI002 | Monitor 24" 144Hz | 899.90 | 22 | AOC | Perifericos |
| CAM001 | Webcam 1080p | 299.90 | 18 | Logitech | Perifericos |
| PAD001 | Mousepad XL RGB | 149.90 | 25 | Corsair | Perifericos |
| SILL001 | Silla Gamer Ergonomica | 999.90 | 10 | SecretLab | Perifericos |
| PARL001 | Parlantes 2.1 | 249.90 | 20 | Logitech | Perifericos |
| MICR001 | Microfono USB | 349.90 | 16 | Blue | Perifericos |
| MOTH001 | Motherboard B650 | 799.90 | 15 | ASUS | Componentes |
| MOTH002 | Motherboard Z790 | 1099.90 | 12 | MSI | Componentes |
| FUEN001 | Fuente 850W 80+ Gold | 499.90 | 20 | Corsair | Componentes |
| FUEN002 | Fuente 650W 80+ Bronze | 299.90 | 25 | EVGA | Componentes |
| GABI001 | Gabinete ATX | 399.90 | 18 | NZXT | Componentes |
| GABI002 | Gabinete Mini ITX | 299.90 | 14 | Fractal | Componentes |
| COOL001 | Cooler CPU 240mm | 499.90 | 16 | NZXT | Componentes |
| COOL002 | Cooler CPU Torre | 199.90 | 22 | Noctua | Componentes |
| RAM001 | RAM DDR5 32GB | 499.90 | 20 | Corsair | Componentes |
| RAM002 | RAM DDR4 16GB | 199.90 | 30 | Kingston | Componentes |

### Venta demo
- Cliente: Luis Ramirez
- Vendedor: Carla Vendedora
- Estado: PAGADA
- Total: 5799.80
- Detalle: 2x RTX 5070 Ti (2899.90 c/u)
- Envio: Av. Los Componentes 245, Lima, costo 25.00, estado PREPARACION

### Banners (4)
| Titulo | Pagina | Orden |
|--------|--------|-------|
| Ofertas de temporada | home | 1 |
| Nuevo | home | 2 |
| Envio gratis | home | 3 |
| Compra online | tienda | 1 |

### Contenido (~35 registros)
| Vista | Clave | Valor |
|-------|-------|-------|
| home | titulo_principal | Bienvenido a SV Electronicos |
| home | subtitulo_principal | Tu tienda de confianza para componentes electronicos |
| home | texto_boton_catalogo | Ver catalogo |
| home | seccion_destacados_titulo | Productos Destacados |
| home | seccion_destacados_subtitulo | Los componentes mas populares de nuestro catalogo |
| home | seccion_razones_titulo | Por que elegirnos? |
| home | seccion_razones_subtitulo | Somos tu mejor opcion en componentes electronicos |
| login | titulo | Iniciar Sesion |
| login | subtitulo | Accede a tu cuenta para realizar compras |
| login | texto_boton | Iniciar sesion |
| productos | titulo | Nuestros Productos |
| productos | subtitulo | Explora todo nuestro catalogo de componentes |
| productos | texto_boton_comprar | Comprar |
| nosotros | titulo | Sobre Nosotros |
| nosotros | subtitulo | Somos una empresa peruana dedicada a la venta de componentes... |
| nosotros | seccion_historia_titulo | Nuestra Historia |
| nosotros | mision | Ofrecer los mejores componentes electronicos con garantia y soporte. |
| nosotros | vision | Ser la tienda de referencia en tecnologia en Peru. |
| nosotros | valores_titulo | Valores |
| nosotros | valores_texto | Integridad, excelencia, innovacion y compromiso... |
| contactanos | titulo | Contactanos |
| contactanos | subtitulo | Estamos aqui para ayudarte |
| contactanos | telefono | +51 999 888 777 |
| contactanos | correo | ventas@svelectronicos.com |
| contactanos | direccion | Av. Tecnologica 1234, San Isidro |
| contactanos | whatsapp | 51999888777 |
| contactanos | whatsapp_mensaje | Hola, quiero informacion de un producto |
| contactanos | facebook | https://facebook.com/svelectronicos |
| contactanos | tiktok | https://tiktok.com/@svelectronicos |
| contactanos | instagram | https://instagram.com/svelectronicos |
| tienda | titulo_principal | Componentes listos para tu siguiente equipo |
| tienda | subtitulo_principal | Catalogo activo, carrito mejorado... |
| tienda | eyebrow | Compra online |
| tienda | texto_boton | VER CATALOGO |
| footer | marca_texto | Tu tienda de confianza... |
| footer | telefono | +51 999 888 777 |
| footer | correo | ventas@svelectronicos.com |
| footer | direccion | Lima, Peru |
| footer | facebook | https://facebook.com/svelectronicos |
| footer | tiktok | https://tiktok.com/@svelectronicos |
| footer | instagram | https://instagram.com/svelectronicos |

---

## 8. FRONTEND (archivos estaticos en public/)

Copiar tal cual:
```
public/index.html      -> Panel Admin SPA
public/app.js          -> Logica admin (951 lineas)
public/styles.css      -> Estilos admin
public/tienda.html     -> Tienda online
public/tienda.js       -> Logica tienda (669 lineas)
public/tienda.css      -> Estilos tienda
public/inicio.html     -> Landing page
public/productos.html  -> Catalogo publico
public/nosotros.html   -> About
public/contactanos.html-> Contacto
public/client.js       -> JS cliente publico
public/client.css      -> CSS cliente
public/base.css        -> CSS compartido
public/footer.js       -> Footer dinamico
public/whatsapp-float.js
public/whatsapp-float.css
```

Las URLs de API en los JS ya apuntan a /api/..., no requieren cambio si Laravel sirve en el mismo dominio.

---

## 9. LOGICA DE ESTADOS

| Entidad | Estados |
|---------|---------|
| Venta | PENDIENTE_PAGO -> PAGADA -> CANCELADA / RECHAZADA |
| Envio | PREPARACION -> EN_CAMINO -> ENTREGADO / CANCELADO |
| Producto/Usuario/Categoria/Cliente | ACTIVO / INACTIVO |
| Pago | CREADO -> APROBADO / PENDIENTE / RECHAZADO / CANCELADO |
| Banner/Contenido | SI / NO (activo) |

---

## 10. ORDEN DE EJECUCION

1. Crear proyecto Laravel + .env
2. Instalar dependencias (jwt-auth, mercado-pago, cloudinary)
3. Crear 13 migraciones
4. Crear 13 modelos Eloquent con relaciones y scopes
5. Crear middleware JWT + Role
6. Crear routes/api.php con todas las rutas
7. Crear 14 controladores
8. Crear 6 servicios (Auth, Tienda, Pago, Cloudinary, Dashboard, Contenido)
9. Crear DatabaseSeeder con todos los datos demo
10. Copiar archivos estaticos a public/
11. Ejecutar php artisan migrate --seed
12. Probar: login, tienda, checkout, pagos
