# Mudanzas de Amable Calendar

## Mudanza actual: `calendar.amableapp.com` (1-1-2027)

Estado: **Fase 2 en curso (1-1-2027, 23:50)**. Paso 1 hecho: el service worker puente v11.89 ya está publicado en `https://amable-calendar.practicaintegral.com/` (la web sigue en v11.88) y falta que Gustavo abra la app actual una vez para que el navegador lo instale. El CNAME `calendar` → `gcalabro12.github.io` está creado, pero la zona aún devuelve un A de IONOS (`217.160.0.160`) que impide que cargue `https://calendar.amableapp.com/` (ver «Resultado de la Fase 2»). La rama `mudanza-amableapp` sigue sin fusionar y la app publicada es la 2.76.

### Fase 1 — hecho

- **Android 2.76**: publicada en `app-54` (versionCode 54, etiqueta Amable Calendar, mismo package). Sigue cargando `https://amable-calendar.practicaintegral.com/` y acepta como propios `amable-calendar.practicaintegral.com` y `calendar.amableapp.com` en `HOSTS`/`esHostPropio` (la única comprobación de host de la app es la navegación; permisos y puente no comprueban host). Se comprobó que el DEX lleva los dos hosts y no la variante sin guion. La web 11.88 ofrece la 2.76; simulando un Android 2.75 contra la web publicada, `versionApp()`=2.75, `appVieja()`=true, `APK_ULTIMA`=2.76 y el enlace de descarga apunta al APK 2.76 de la raíz. Gustavo confirmó el 1-1-2027 que actualizó la app en su móvil desde la 2.75 a la 2.76.
- **Firebase**: añadido `calendar.amableapp.com` como dominio autorizado (Custom) en Authentication → Settings → Dominios autorizados; confirmado con el aviso «Se agregó calendar.amableapp.com» y la lista. Se mantienen los dominios anteriores (`gcalabro12.github.io`, `amable-calendar.practicaintegral.com`, `amable-flow.web.app`, etc.).
- **Worker de correo `amable-life-correo`**: desplegada la versión `2027-01-01 23:20`; `ORIGENES` incluye ya `https://calendar.amableapp.com`, `https://amable-calendar.practicaintegral.com`, `https://gcalabro12.github.io` y localhost; CORS comprobado para los tres orígenes. `APP_URL`, icono y enlaces siguen en la dirección actual (se cambian en Fase 2).
- **GitHub Pages verified domains**: añadido `amableapp.com` y creado en IONOS el TXT `_github-pages-challenge-GCalabro12.amableapp.com` = `54622b4708f4f0196e683fef026fc5`; comprobado en los cuatro NS autoritativos y en Google DNS. GitHub muestra «Successfully verified amableapp.com» y el dominio como **Verified**.
- **Google Cloud / clave de API**: comprobado con `Referer` actual, nuevo y un dominio ajeno en Identity Toolkit: los tres devuelven `INVALID_LOGIN_CREDENTIALS` (400), así que la clave no bloquea por sitio web; no hay que tocar restricciones.
- **Otros Workers/APIs**: `grow-panel-api` responde `Access-Control-Allow-Origin: *`; `metas-amables-api` y su alternativa en Deno responden igual al origen actual y al nuevo (sin diferencia de CORS); las APIs externas (Open-Meteo, BigDataCloud, met.no, Nager) permiten el origen nuevo.
- **Ramas preparadas (sin publicar)**:
  - `mudanza-amableapp` en este repo: CNAME `calendar.amableapp.com`, `canonical`, README, service worker en la raíz (y sin interceptar en la dirección antigua, para que el 301 de IONOS no dé ERR_FAILED), aviso en Inicio mientras no haya sesión («Hemos cambiado de dirección…», con Entrar y cerrar), Android 2.77 con `WEB` y `sin-conexion.html` a la dirección nueva y ambos hosts aceptados, web 11.89. Probado en dominio simulado: carga, service worker en la raíz con caché `equilibra-v11.89`, 15 recursos, sin conexión y aviso de entrada. **No fusionada** (el `sw.js` de esta rama ya se publicó solo como puente, rama `puente-sw`, commit `e670f4d` en `main`).
  - `mudanza-amableapp` en Grow-Panel (v2.75): **obsoleta; NO fusionar**. Su chat ya publicó la v2.75 con los enlaces nuevos de Calendar y Meta; nuestra rama lleva el enlace antiguo de Meta. Solo queda el icono de Calendar, que lo cambiará su chat.
- **Fase 1 completa**: no queda nada pendiente. El TXT de verificación de `amableapp.com` puede quedarse en IONOS. Las ramas de Fase 2 siguen sin fusionar.

### Fase 2 — orden definitivo (1-1-2027, 23:50)

Gustavo canceló el aviso de datos sin cuenta: nadie más usa la app y puede dejar de funcionar un rato; no hay que publicar ese aviso. Orden:

1. **Service worker puente — HECHO.** Publicado en `main` (commit `e670f4d`, rama `puente-sw`), que solo cambia `sw.js`: cache `equilibra-v11.89`, `HOST_NUEVO`/`HOST_VIEJO`, y en `amable-calendar.practicaintegral.com` el `fetch` sale sin interceptar. La web publicada sigue en 11.88 y el CNAME no se tocó. Verificado que `https://amable-calendar.practicaintegral.com/sw.js` sirve el puente. **Pendiente:** que Gustavo abra la app actual una vez y avise; se para aquí hasta su «hecho».
2. **IONOS (Claude Code):** CNAME `calendar` → `gcalabro12.github.io` creado y redirección provisional quitada. **Problema detectado:** los cuatro NS autoritativos de `amableapp.com`, así como 8.8.8.8, 1.1.1.1 y 9.9.9.9, devuelven el CNAME pero también A `217.160.0.160` (IONOS); `dns.google` devuelve solo la cadena correcta a GitHub (`185.199.108-111.153`). Por eso `https://calendar.amableapp.com/version.txt` falla con error SSL. Hay que quitar el registro A o redirección que quede para `calendar` en la zona de `amableapp.com` y dejar solo el CNAME; no tocar @ ni meta. No se fusiona nada hasta que resuelva a GitHub.
3. **Amable-Life:** fusionar `mudanza-amableapp` en `main` (CNAME nuevo y web 11.89); esperar el certificado de GitHub Pages, activar Enforce HTTPS y comprobar que `https://calendar.amableapp.com/` carga bien. Decir «dominio listo». El paso 4 de IONOS (redirigir la dirección antigua) no puede hacerse antes de esto.
4. **IONOS (Claude Code), solo después del paso 3:** redirigir `amable-calendar.practicaintegral.com` a la nueva.
5. **Worker de correo:** cambiar `APP_URL`, icono y enlaces a la dirección nueva (mantener los orígenes permitidos actuales). **Android 2.77:** compilar, verificar DEX (`calendar.amableapp.com` en `WEB`, ambos hosts en `HOSTS`), publicar APK, actualizar APK alojado y `APK_ULTIMA`; publicar web 11.90 que ofrece la 2.77. **Pruebas finales:** nueva dirección con HTTPS y sin errores; las dos antiguas (con https) llevan a la nueva; enlace de correo con `#ev=…&k=…`; entrar con Google y con correo + PIN; programar/recibir/cancelar recordatorio; actualizar desde 2.76 sin salto al navegador; Google, alarmas y widgets; abrir desde Grow Panel; sin conexión tras la primera visita. Lo que no se pueda probar se dirá; no se marcará como hecho.
6. **Grow Panel:** NO fusionar la rama `mudanza-amableapp` de este workspace. Su chat ya publicó la v2.75 con los enlaces nuevos de Calendar y Meta; nuestra rama está obsoleta (lleva el enlace antiguo de Meta). Solo falta el icono de Calendar, que lo cambiará su chat.

### Resultado de la Fase 2 (en curso)

- **2-1-2027, 23:50 — paso 1 (puente) publicado y comprobado.** `main` = `e670f4d`; `git diff d68ad0d..e670f4d` solo toca `sw.js`. `https://amable-calendar.practicaintegral.com/sw.js` sirve el archivo nuevo: contiene `equilibra-v11.89`, `HOST_NUEVO`, `HOST_VIEJO` y la salida temprana en el host antiguo. `version.txt` sigue en v11.88 y `pages` sigue con CNAME `amable-calendar.practicaintegral.com`, certificado aprobado y HTTPS forzado. La rama `mudanza-amableapp` sigue en `cecae61`.
- **DNS de `amableapp.com`:** el CNAME `calendar` → `gcalabro12.github.io` existe y `dns.google` lo resuelve a las A de GitHub Pages; pero los NS autoritativos (`ns1020.ui-dns.de`, `ns1111.ui-dns.org`, `ns1060.ui-dns.com`, `ns1048.ui-dns.biz`) devuelven además A `217.160.0.160`, y los resolvers públicos 8.8.8.8, 1.1.1.1 y 9.9.9.9 están devolviendo esa IP de IONOS. `https://calendar.amableapp.com/` falla con error de certificado. Parece que queda un registro A o la redirección provisional de `calendar` en IONOS; hay que quitarlo para que quede solo el CNAME.
- **Pendiente inmediato:** Gustavo abre la app actual una vez y responde «hecho». Después, quitar el A/redirección de IONOS, fusionar `mudanza-amableapp`, esperar certificado y activar Enforce HTTPS.

### Vuelta atrás

Restaurar el CNAME anterior en el repositorio (`amable-calendar.practicaintegral.com`) y el CNAME `amable-calendar` → `gcalabro12.github.io` en IONOS. Los datos de la nube no se tocan. El Worker de correo puede mantener los orígenes nuevos y antiguos.

---

## Mudanza anterior: `amable-calendar.practicaintegral.com` (31-12-2026)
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
