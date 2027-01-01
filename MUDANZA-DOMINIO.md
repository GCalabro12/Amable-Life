# Mudanza de Amable Calendar a `amable-calendar.practicaintegral.com`

Estado: **publicada el 31-12-2026**. La web está en `https://amable-calendar.practicaintegral.com/` (v11.87), la app Android en la 2.75 y Grow Panel en la 2.74. La dirección antigua `https://gcalabro12.github.io/Amable-Life/` redirige (301) a la nueva. Amable Flow sigue en v4.74 sin cambios.

- Rama de este repositorio (`Equilibra-Android`): `mudanza-dominio`, fusionada en `main` (commits `3dabbdd`, `47f5fc9`, `6558f5e` y los commits de web 11.86–11.87 que corrigen Android y ofrecen la app 2.75). Contiene `CNAME`, service worker válido en la raíz del dominio, URL nueva en Android, `sin-conexion.html`, `canonical` y README.
- Rama de Grow Panel: `dominio-amablecalendar`, fusionada en `main` sobre el último cambio de Claude Code (v2.74). Apunta a la URL nueva en `apps.json` y `LIFE_URL`, añade la dirección antigua a `urls_viejas`, actualiza notas y sube a v2.74.
- Amable Flow no necesita cambios: no enlaza a la web de Amable Calendar y su sesión ya es independiente.

## Resultado de la publicación (31-12-2026)

- **IONOS**: creado el CNAME `amable-calendar` → `gcalabro12.github.io` en la zona de `practicaintegral.com`. Resuelve a las IPs de GitHub Pages.
- **Firebase**: añadido `amable-calendar.practicaintegral.com` como dominio autorizado (Custom) en Authentication → Settings → Dominios autorizados; se mantiene `gcalabro12.github.io`.
- **Worker de correo `amable-life-correo`**: desplegada la versión `2026-12-31 09:45`. CORS devuelve `https://amable-calendar.practicaintegral.com` para el origen nuevo y sigue permitiendo `https://gcalabro12.github.io`; `APP_URL`, el icono, el remitente y los textos del correo apuntan ya a Amable Calendar/dominio nuevo. `/salud` confirma la versión y el remitente nuevos.
- **GitHub Pages**: dominio personalizado reconocido desde `CNAME`, certificado aprobado y HTTPS forzado. `https://amable-calendar.practicaintegral.com/` sirve la web 11.87; la dirección antigua responde 301 hacia la nueva.
- **APK**: release `app-53`, versión 2.75 (versionCode 53), etiqueta Amable Calendar, mismo `package` `club.practicaintegral.equilibra`. Publicados `Amable-Calendar.apk`, `Amable-Life.apk` (idénticos) y `AmableCalendar.aab`. La web 11.87 ya ofrece la 2.75 y el APK de la raíz de GitHub coincide con el de la release. **La 2.74 tenía un fallo**: la URL interna de Android se quedó sin el guion (`amablecalendar.practicaintegral.com`), que no existe, y el móvil mostraba la página de «Sin conexión». La 2.75 usa `https://amable-calendar.practicaintegral.com/` en `MainActivity` (WEB y HOST) y en `sin-conexion.html`.
- **Grow Panel**: v2.74 en vivo; `apps.json` con URL e icono nuevos y `urls_viejas` con `https://gcalabro12.github.io/Amable-Life/`; `LIFE_URL` nueva; la ficha de Email Manager de Claude Code sigue intacta.
- **Pruebas hechas**: web nueva con título, `canonical` y manifiesto correctos; service worker activo con ámbito en la raíz, caché `equilibra-v11.87` y recarga sin conexión; redirección de la URL antigua; enlaces de descarga; CORS del Worker; APK y AAB.
- **Pendiente de probar con una cuenta real**: entrar con Google en el dominio nuevo, recibir/programar un recordatorio por correo y abrir Amable Calendar desde Grow Panel para comprobar la unión (código/clave). También queda reinstalar la PWA desde el dominio nuevo, subir `AmableCalendar.aab` a Google Play y actualizar la página de Práctica Integral/landing.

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
   - El push con cambios en `app/**` y `VERSION` lanza la compilación del **APK 2.75**, que ya carga el dominio nuevo.
   - Cuando termine: descargar el APK, verificar versión 2.75 y que el APK alojado sea el nuevo, actualizar `Amable-Life.apk` en la raíz y subir `APK_ULTIMA` a `2.75` (con su commit de web, p. ej. v11.87).
2. **Grow Panel**: fusionar `dominio-amablecalendar` y publicar v2.74.
3. **Web de Práctica Integral**: actualizar el nombre y el enlace de la página de la app (sigue diciendo «Amable Life» y enlaza a la dirección antigua). No está en estos repositorios.
4. **Google Play**: subir `AmableCalendar.aab` 2.75 y actualizar la web/privacidad de la ficha si apuntan a la dirección antigua.
5. Avisar a Claude Code de que Grow Panel cambió (v2.74); Amable Flow no cambia (sigue v4.74).

## Qué le pasa a la gente

- **Datos**: no se pierde nada de la nube. Mismo proyecto Firebase `equilibra-6aff8`, mismo UID, mismas rutas `usuarios/{uid}/equilibra/datos` y mismas claves internas. Al entrar en el dominio nuevo con la misma cuenta, vuelven tareas, calendario, flores, etc.
- **Sesión**: al cambiar el origen, la sesión no viaja. Se entra una vez en el dominio nuevo. Es lo mismo que ya pasa entre Life, Flow y Grow.
- **Datos locales del navegador**: los ajustes locales, tema y cambios que no hayan llegado a la nube se quedan en el origen antiguo. Conviene exportar una copia antes del cambio (Ajustes → Tus datos); las copias antiguas (`amable-calendar-copia-…`, `amable-life-copia-…`, `equilibra-copia-…`) se siguen importando.
- **Dirección antigua**: GitHub Pages redirige `gcalabro12.github.io/Amable-Life/` al dominio nuevo (comprobar tras configurarlo). Los enlaces viejos, la app 2.73 y la PWA antigua acaban en el dominio nuevo; allí pedirán entrar. Para la PWA conviene instalarla de nuevo desde el dominio nuevo (la instalada en el origen antiguo no se migra sola).
- **App Android**: la 2.75 ya carga el dominio nuevo. Las versiones anteriores cargan la URL antigua; si GitHub redirige, pueden seguir funcionando, pero conviene actualizar a la 2.74. La descarga sigue en `Amable-Calendar.apk` (y `Amable-Life.apk` para las antiguas).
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
- [ ] Instalar APK 2.75, comprobar que carga el dominio nuevo, etiqueta «Amable Calendar» y que la actualización desde la web funciona.
- [ ] Exportar/importar una copia y comprobar que las copias antiguas se importan.
- [ ] Redes/landing: enlaces actualizados.

## Vuelta atrás

- Quitar el dominio personalizado en GitHub Pages y borrar `CNAME` de `main` (o revertir el commit de mudanza). El repositorio sigue sirviendo la web en `gcalabro12.github.io/Amable-Life/`; el service worker admite las dos rutas.
- Revertir la rama de Grow Panel o cambiar de nuevo `apps.json`/`LIFE_URL` a la dirección antigua.
- Los datos de la nube no se ven afectados; los usuarios del dominio nuevo volverían a entrar en el antiguo. El Worker puede mantener los dos orígenes permitidos.

## Pruebas ya hechas en local

- Rama `mudanza-dominio` servida en `http://amable-calendar.practicaintegral.com:8102/` con Chrome y el dominio mapeado a localhost: la página carga en un origen seguro simulado, con título y `canonical` correctos; el service worker se registra con `scope` en la raíz; caché `equilibra-v11.84` con 15 recursos; recarga sin conexión muestra la app. Para esta prueba local se permitió temporalmente el registro del service worker en ese host por HTTP; en producción se registra por ser HTTPS. El cambio temporal no está en la rama.
- No probado aún: DNS real, HTTPS de GitHub Pages, login con Google en el dominio nuevo, Worker de correo, unión con Grow Panel y APK 2.75 (se comprobó que el DEX contiene `amable-calendar.practicaintegral.com` y no la variante sin guion).
