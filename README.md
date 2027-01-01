# Amable Calendar

Amable Calendar (antes **Amable Life**) es tu calendario, tus tareas y tus hábitos para vivir en equilibrio (by Práctica Integral).

- Web: https://calendar.amableapp.com/ (también funciona, redirigiendo, https://amable-calendar.practicaintegral.com/)
- App Android: https://github.com/GCalabro12/Amable-Life/releases/latest/download/Amable-Calendar.apk

La web se publica en `calendar.amableapp.com` (archivo `CNAME`). Las dos direcciones anteriores redirigen a la nueva: `amable-calendar.practicaintegral.com` con un 301 en IONOS y `gcalabro12.github.io/Amable-Life/` con el 301 de GitHub Pages. El repositorio conserva el nombre `Amable-Life` y en cada versión se publica también `Amable-Life.apk` con el mismo contenido que `Amable-Calendar.apk`, para que las apps ya instaladas puedan actualizarse.

La web está en la raíz del repositorio (`index.html`, `img/`, `sonido/`, …) y se publica con GitHub Pages. La app Android está en `app/` y se compila con el workflow `.github/workflows/compilar.yml`.
