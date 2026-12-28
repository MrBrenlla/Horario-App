# Horario

App Android (Kotlin, sen dependencias) para ter o horario na pantalla principal.

- Tres widgets: **Reloxo do día**, **Horario semanal** e **Seguinte clase**. Cada widget escolle o horario que mostra.
- Varios horarios (cos días que queiras), con importación e exportación en txt e copia de seguridade de todo.
- Aspectos: Nothing (plano, letra de puntos), Lucent (translúcido) e Cores. Moi personalizable: letras, cores, formas do reloxo...

## Compilar
Sube o proxecto a GitHub: a pestana **Actions** compila o APK (artefacto `horario-apk`) e executa as probas
unitarias (`app/src/test`). O APK súbese antes, así que está dispoñible aínda que unha proba falle. O APK asínase sempre coa mesma clave (`app/horario.jks`),
así que cada versión instálase como actualización.

## Para modificalo
Mira `PROJECT_MAP.md` (mapa de ficheiros e onde tocar para cada cambio).

## Formato do txt
Mira `instrucciones_txt_horario.md`.

## Licenzas
Geist (Vercel) e Doto (Oliver Lalan) van incluídas en `app/src/main/assets/fonts` con licenza SIL OFL.
