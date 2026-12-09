# REGLAS DE ESTE PROYECTO (obligatorio para TODOS los agentes)

Proyecto: Sistema de Ventas Electrónicos — Spring Boot 3.5 + MySQL (XAMPP) + frontend estático vanilla.
Repo: https://github.com/johantkm974/TiendaSpringFramework

## REGLAS INVIOLABLES

1. **NUNCA borrar/sobrescribir sin backup antes.**
   Antes de tocar cualquier archivo, cópialo a `C:\TEMP\opencode\backup\` (crea la carpeta si no existe).
   Alternativa aceptable: `git stash` / `git checkout -- <archivo>` si el archivo está committeado.

2. **NO tocar el panel administrativo:** `static/index.html`, `static/styles.css`, `static/app.js`.

3. **NO tocar el backend** (archivos `.java`), **ni los endpoints/API**, **ni `application.properties`**.
   Config de la máquina: puerto app **8081**, BD **3306** usuario `root` sin contraseña (XAMPP).

4. **Después de CADA cambio: ejecutar verificación y mostrar la salida LITERAL:**
   ```powershell
   mvn test                    # debe decir: Tests run: ..., Failures: 0, Errors: 0 + BUILD SUCCESS
   # con la app corriendo (puerto 8081): HTTP 200 de las rutas afectadas
   ```
   Prohibido decir "listo/funciona" sin mostrar esa salida.

5. **Cambiar UNA cosa a la vez** y reportar exactamente qué cambió (archivo + qué).

6. **Máximo UNA sesión de IA trabajando a la vez.** Nunca dos sesiones sobre el mismo proyecto
   (mataron procesos entre sí peleando por el puerto). El servidor vive en **http://localhost:8081**
   en una ventana CMD propia e independiente; NO apagarla, NO matar su proceso.

## CICLO DE MODIFICACIÓN (diseño / frontend)

- Tareas **pequeñas** con aprobación del usuario ANTES de ejecutar:
  - ❌ "Rediseña toda la tienda"
  - ✅ "Rediseña SOLO el navbar → muestro → usuario aprueba → siguiente"
- El usuario **describe o aprueba primero**; la IA ejecuta después. Pintar lo pedido, no "mejorar" lo existente.

### Flujo de un cambio en HTML/CSS/JS (NO reiniciar la app)
```
1. Editar el archivo en demo/src/main/resources/static/
2. mvn process-resources     # copia a target/classes (Spring sirve desde ahí)
3. Ctrl+F5 en el navegador   # http://localhost:8081
```
- Cambios en `.java` → `mvn compile` (DevTools reinicia la app solo).
- `mvn clean` → SÍ apagar antes la ventana CMD (target queda bloqueado).
- **OJO:** Maven solo copia si la fuente es MÁS NUEVA que el destino. Si restauras un archivo
  con fecha vieja, primero: `(Get-Item archivo).LastWriteTime = Get-Date` y luego `mvn process-resources`.

## BACKUPS Y GIT

- Estado bueno = `git add -A && git commit -m "..."` ANTES de tareas grandes.
- Undo rápido si un agente arruinó algo: `git status` → `git checkout -- <archivo>` o `git restore .`
- Backup de la BD: `demo/backup/johandev_mibase.sql` (subido al repo).
  Restaurar: `mysql -u root -e "CREATE DATABASE IF NOT EXISTS johandev_mibase"` y
  `mysql -u root johandev_mibase < backup/johandev_mibase.sql`
- El frontend original de referencia (diseño que al usuario LE GUSTA): copia CIPIA ZZ en
  `F:\2026\Cursos\Android\ProyectosConI\CIPIA ZZ\SitemaVentasElectronicos\demo\src\main\resources\static\`
  (16 archivos, verificados por hash MD5). **Ese es el diseño "bueno"** — el usuario ODIA el rediseño.

## EVIDENCIA EXIGIDA

El usuario verifica. Si no hay salida literal de `mvn test` (BUILD SUCCESS), códigos HTTP 200 o
`git diff`, el cambio NO está hecho. Decir honestamente lo que NO se pudo verificar (p. ej.:
"no pude verlo en navegador, no tengo DevTools").
