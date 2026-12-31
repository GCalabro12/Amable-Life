# Mudanza de Amable Calendar a `amable-calendar.practicaintegral.com`

Estado: **preparada en ramas, SIN publicar**. La web publicada sigue siendo `https://gcalabro12.github.io/Amable-Life/` (v11.83) y la app 2.73.

- Rama de este repositorio (`Equilibra-Android`): `mudanza-dominio` (commit `3dabbdd` + este documento). Contiene `CNAME`, service worker válido en la raíz del dominio, URL nueva en Android (versión 2.74, aún sin compilar), `sin-conexion.html`, `canonical`, README y versión web 11.84.
- Rama de Grow Panel: `dominio-amablecalendar` (commit `035f252`). Apunta a la URL nueva en `apps.json` y `LIFE_URL`, añade la dirección antigua a `urls_viejas`, actualiza notas y sube a v2.74.
- Amable Flow no necesita cambios: no enlaza a la web de Amable Calendar y su sesión ya es independiente.

## Por qué se hace

Para que la dirección visible sea la propia marca (`amable-calendar.practicaintegral.com`) en vez de `gcalabro12.github.io/Amable-Life/`. No hace falta comprar ningún dominio: es un subdominio de `practicaintegral.com`, que ya está en IONOS. El repositorio seguirá llamándose `Amable-Life` y el `package` Android no cambia.

## Lo que hay que hacer fuera del código (bloqueantes)

1. **DNS en IONOS** (zona de `practicaintegral.com`):
   - Crear un registro **CNAME**:
     - Nombre/host: `amablecalendar`
     - Valor/destino: `gcalabro12.github.io`
     - TTL: el de por defecto.
   - Comprobar que resuelve:
     ```powershell
     Resolve-DnsName amable-calendar.practicaintegral.com -Type CNAME
     ```
   - No crear un registro A para `amablecalendar`.

2. **Firebase Authentication** (proyecto `equilibra-6aff8`):
   - Consola de Firebase → Authentication → Settings → Authorized domains.
   - Añadir `amable-calendar.practicaintegral.com`.
   - Mantener `gcalabro12.github.io` mientras dure la transición.
   - Sin esto, el entrar con Google puede dar `auth/unauthorized-domain`.
   - Si en Google Cloud la API key del proyecto tiene restricción de referrers, añadir también el dominio nuevo.

3. **Worker de correo `amable-life-correo`** (Cloudflare):
   - Hoy su CORS solo permite `https://gcalabro12.github.io` (comprobado con OPTIONS). Desde el dominio nuevo, programar o borrar recordatorios por correo fallará por CORS.
   - En su código, añadir `https://amable-calendar.practicaintegral.com` a la lista de orígenes permitidos (mantener el antiguo durante la transición).
   - En los enlaces de los correos, cambiar la base `https://gcalabro12.github.io/Amable-Life/` por `https://amable-calendar.practicaintegral.com/` (los botones «Abrir en Amable Calendar» llevan `#ev=…&k=…`).
   - Redesplegar y comprobar:
     ```powershell
     Invoke-WebRequest -Uri 'https://amable-life-correo.proud-hill-016b.workers.dev/ajustes' -Method Options `
       -Headers @{ Origin='https://amable-calendar.practicaintegral.com'; 'Access-Control-Request-Method'='GET'; 'Access-Control-Request-Headers'='authorization,content-type' } -UseBasicParsing
     # Debe devolver Access-Control-Allow-Origin con el dominio nuevo
     ```
   - El Worker no está en los repositorios que maneja este workspace; hay que editarlo en Cloudflare o en la copia donde esté.

## Compilación y publicación (cuando 1–3 estén listos)

1. **Amable Calendar**: fusionar `mudanza-dominio` en `main` (incluye `CNAME` y el service worker nuevo).
   - En GitHub → Settings → Pages del repo `Amable-Life`, poner como Custom domain `amable-calendar.practicaintegral.com` (si no lo toma del `CNAME`) y activar Enforce HTTPS. GitHub emite el certificado.
   - El push con cambios en `app/**` y `VERSION` lanza la compilación del **APK 2.74**, que ya carga el dominio nuevo.
   - Cuando termine: descargar el APK, verificar versión 2.74 y que el APK alojado sea el nuevo, actualizar `Amable-Life.apk` en la raíz y subir `APK_ULTIMA` a `2.74` (con su commit de web, p. ej. v11.85).
2. **Grow Panel**: fusionar `dominio-amablecalendar` y publicar v2.74.
3. **Web de Práctica Integral**: actualizar el nombre y el enlace de la página de la app (sigue diciendo «Amable Life» y enlaza a la dirección antigua). No está en estos repositorios.
4. **Google Play**: subir `AmableCalendar.aab` 2.74 y actualizar la web/privacidad de la ficha si apuntan a la dirección antigua.
5. Avisar a Claude Code de que Grow Panel cambió (v2.74); Amable Flow no cambia (sigue v4.74).

## Qué le pasa a la gente

- **Datos**: no se pierde nada de la nube. Mismo proyecto Firebase `equilibra-6aff8`, mismo UID, mismas rutas `usuarios/{uid}/equilibra/datos` y mismas claves internas. Al entrar en el dominio nuevo con la misma cuenta, vuelven tareas, calendario, flores, etc.
- **Sesión**: al cambiar el origen, la sesión no viaja. Se entra una vez en el dominio nuevo. Es lo mismo que ya pasa entre Life, Flow y Grow.
- **Datos locales del navegador**: los ajustes locales, tema y cambios que no hayan llegado a la nube se quedan en el origen antiguo. Conviene exportar una copia antes del cambio (Ajustes → Tus datos); las copias antiguas (`amable-calendar-copia-…`, `amable-life-copia-…`, `equilibra-copia-…`) se siguen importando.
- **Dirección antigua**: GitHub Pages redirige `gcalabro12.github.io/Amable-Life/` al dominio nuevo (comprobar tras configurarlo). Los enlaces viejos, la app 2.73 y la PWA antigua acaban en el dominio nuevo; allí pedirán entrar. Para la PWA conviene instalarla de nuevo desde el dominio nuevo (la instalada en el origen antiguo no se migra sola).
- **App Android**: la 2.74 ya carga el dominio nuevo. Las versiones anteriores cargan la URL antigua; si GitHub redirige, pueden seguir funcionando, pero conviene actualizar a la 2.74. La descarga sigue en `Amable-Calendar.apk` (y `Amable-Life.apk` para las antiguas).
- **Grow Panel**: al dejar de compartir origen, la app se abre como las de «otra dirección» (pantalla completa, con la barra naranja de volver). La clave y el correo de Grow llegan por el enlace (`#gpclave`, `#gpcorreo`) al abrirla desde una tarjeta de Grow Panel; hay que abrirla **una vez desde Grow Panel** para que quede unida. El «↻ Actualizar datos» de Grow ya no puede avisar a Amable Calendar por BroadcastChannel (mismo origen); el registro periódico sigue funcionando y Grow lo lee del servidor. Los datos de Grow Panel y las tarjetas no se tocan.
- **Compartir ciudad con Amable Sleep**: la copia local compartida por estar en `gcalabro12.github.io` deja de compartirse; la ciudad guardada en la cuenta (`D.ubicacion`) sigue igual.
- **Recordatorios por correo**: funcionan en el dominio nuevo solo si se actualiza el Worker (punto 3).

## Verificación después de publicar

- [ ] `https://amable-calendar.practicaintegral.com/` carga con HTTPS válido, título «Amable Calendar» y sin errores en consola.
- [ ] `https://gcalabro12.github.io/Amable-Life/` redirige al dominio nuevo.
- [ ] Service worker en la raíz (`scope` = `https://amable-calendar.practicaintegral.com/`); recarga sin conexión.
- [ ] Entrar con Google en el dominio nuevo y comprobar que aparecen los datos de la cuenta; cerrar sesión y volver a entrar.
- [ ] Abrir Amable Calendar desde Grow Panel: se ve la barra de volver, la tarjeta y el registro diario; comprobar la unión (código) y que la clave llega.
- [ ] En Grow Panel, el icono de Amable Calendar carga desde el dominio nuevo y el enlace «Abrir Amable Calendar» va al dominio nuevo; la tarjeta no usa la URL vieja guardada en el navegador.
- [ ] Amable Flow sigue en `gcalabro12.github.io/Amable-Flow/` y su sesión no se ve afectada.
- [ ] Recordatorios por correo: programar, recibir y cancelar.
- [ ] Instalar APK 2.74, comprobar que carga el dominio nuevo, etiqueta «Amable Calendar» y que la actualización desde la web funciona.
- [ ] Exportar/importar una copia y comprobar que las copias antiguas se importan.
- [ ] Redes/landing: enlaces actualizados.

## Vuelta atrás

- Quitar el dominio personalizado en GitHub Pages y borrar `CNAME` de `main` (o revertir el commit de mudanza). El repositorio sigue sirviendo la web en `gcalabro12.github.io/Amable-Life/`; el service worker admite las dos rutas.
- Revertir la rama de Grow Panel o cambiar de nuevo `apps.json`/`LIFE_URL` a la dirección antigua.
- Los datos de la nube no se ven afectados; los usuarios del dominio nuevo volverían a entrar en el antiguo. El Worker puede mantener los dos orígenes permitidos.

## Pruebas ya hechas en local

- Rama `mudanza-dominio` servida en `http://amable-calendar.practicaintegral.com:8102/` con Chrome y el dominio mapeado a localhost: la página carga en un origen seguro simulado, con título y `canonical` correctos; el service worker se registra con `scope` en la raíz; caché `equilibra-v11.84` con 15 recursos; recarga sin conexión muestra la app. Para esta prueba local se permitió temporalmente el registro del service worker en ese host por HTTP; en producción se registra por ser HTTPS. El cambio temporal no está en la rama.
- No probado aún: DNS real, HTTPS de GitHub Pages, login con Google en el dominio nuevo, Worker de correo, unión con Grow Panel y APK 2.74 (se compila al publicar).
