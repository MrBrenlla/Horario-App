# Mapa do proxecto (para quen o modifique, persoa ou IA)

App Android en Kotlin, **sen dependencias** (só o framework). Un único paquete, `gal.horario.app`; as carpetas
de `app/src/main/java/gal/horario/app/` só organizan os ficheiros. Todo o UI está feito en código (sen XML de pantallas).
Os widgets son **imaxes** (Bitmap debuxado con Canvas) dentro de `res/layout/widget_image.xml`.

> **Regra para aforrar tokens:** non leas ficheiros enteiros "por se acaso". Mira a táboa "Onde tocar" de abaixo,
> abre só o ficheiro indicado (a maioría teñen < 130 liñas) e usa `tools/check-compile.sh` para comprobar.

## Ficheiros (liñas aprox.)

| Ficheiro | Liñas | Responsabilidade |
|---|---|---|
| `MainActivity.kt` | 97 | Controlador: estado compartido (`sid`, `items`, `day`), `go(Nav.X)`, intents, reparte `onActivityResult`. |
| `model/Model.kt` | 26 | `Item`, `Days` (nomes), `fmtTime`, `roomLabel`, `scheduleRange`. Puro Kotlin. |
| `model/Timeline.kt` | 15 | `Timeline.nextItem`: a seguinte sesión. Puro Kotlin. |
| `data/Prefs.kt` | 35 | `Prefs.sp(ctx)` e a clase `Pref<T>` (`get/set/reset`). Único sitio que abre SharedPreferences. |
| `data/Settings.kt` | 47 | Axustes globais como `Settings.accent.get(ctx)`. **Engadir un axuste = unha liña `val`.** `isNight`, `resetCustom`. |
| `data/Profiles.kt` | 75 | Horarios: lista, nome, días 5/7, texto, horario de cada widget, `items`/`saveItems`. |
| `data/Colors.kt` | 96 | Cor de cada materia (paleta única + cor libre), `textOn`, contraste. |
| `data/TxtFormat.kt` | 38 | `parse` / `serialize` / `exportText` do formato txt. Puro Kotlin. |
| `data/Backup.kt` | 53 | Copia de seguridade de todos os horarios (`exportAll` / `importAll`). |
| `render/Look.kt` | 81 | Estado visual dos debuxantes (cores do aspecto, axustes) e `configure(ctx, sid)`. |
| `render/DrawKit.kt` | 21 | `paint`, `fit`, `mix`, `roomOf`, `detailOf`. |
| `render/TextLayout.kt` | 54 | `wrap` (quebra só en espazos) e `cellText` (texto que ocupa todo o alto da cela). |
| `render/Backdrop.kt` | 34 | `baseBitmap`: fondo segundo o aspecto. |
| `render/ClockRenderer.kt` | 258 | Widget reloxo, en métodos: `track`, `arcs`, `marks`, `hand`, `center`, `nextStrip`, `list`. |
| `render/ScheduleRenderer.kt` | 76 | Horario semanal aspectos Lucent/Cores (+ dispatch). |
| `render/ScheduleNothing.kt` | 83 | Horario semanal aspecto Nothing. |
| `render/NextCardRenderer.kt` | 53 | Widget "Seguinte clase". |
| `render/Stripes.kt` | 30 | `drawStripes` (raias transparentes) e `StripeDrawable` (para vistas). |
| `render/Fonts.kt` | 65 | Tipografías (Geist, Doto, sistema, importada). `Fonts.regular/bold/dot`. |
| `widget/Refresh.kt` | 90 | Debuxa e actualiza widgets (`all`, `update`). Elixe tamaño do bitmap. |
| `widget/Alarms.kt` | 44 | Próxima alarma de redebuxo (cambio de clase, medianoite, 5 min en clase). |
| `widget/Describe.kt` | 28 | Texto de accesibilidade (TalkBack). |
| `widget/ErrorCard.kt` | 27 | Imaxe de erro se un widget falla. |
| `widget/Widgets.kt` | 32 | `ClockWidget`, `ScheduleWidget`, `NextWidget`, `TickReceiver`. |
| `widget/ConfigActivity.kt` | 66 | Pantalla "que horario mostra este widget". |
| `widget/Icon.kt` | 22 | Cambio de icono claro/escuro (activity-alias). |
| `ui/Nav.kt` | 29 | Constantes das pantallas: `HOME, EDITOR, OPTIONS, SETTINGS, CUSTOMIZE`. |
| `ui/Palette.kt` | 48 | Cores da app (claro/escuro). |
| `ui/UiBase.kt` | 126 | Axudas de vistas: `dp, round, lp, pill, seg, ask, slider, toggle, colorRow, note, bigButton`... |
| `ui/Screen.kt` | 49 | `AppUi` (estado compartido + navegación) e `Screen` (vista raíz + `render()`). |
| `ui/HomeScreen.kt` | 52 | Lista de horarios. |
| `ui/EditorScreen.kt` | 113 | Editor dun horario (días, tarxetas, desfacer). |
| `ui/ClassEditor.kt` | 206 | Diálogo de materia: sesións por día, cor, tipo. |
| `ui/OptionsScreen.kt` | 105 | Opcións dun horario. |
| `ui/SettingsScreen.kt` | 57 | Axustes da app. |
| `ui/CustomizeScreen.kt` | 151 | Personalizar (letras, cores, formas) con vista previa. |
| `ui/ColorPicker.kt` | 76 | Diálogo de cor libre. |
| `ui/FileIo.kt` | 121 | Todo o que usa ficheiros (SAF, "Abrir con", letras). |

## Onde tocar

| Quero... | Ficheiro(s) |
|---|---|
| Engadir un axuste (global) | `data/Settings.kt` (+ control en `ui/CustomizeScreen.kt` ou `ui/SettingsScreen.kt`; lelo en `render/Look.kt::configure` se afecta ao debuxo) |
| Cambiar como se ve o **reloxo** | `render/ClockRenderer.kt` (o método da parte: `marks`, `center`, `list`...) |
| Cambiar o horario semanal | `render/ScheduleNothing.kt` (Nothing) ou `render/ScheduleRenderer.kt` (Lucent/Cores) |
| Cambiar o widget "Seguinte" | `render/NextCardRenderer.kt` |
| Cores/estilos dun aspecto | `render/Look.kt::configure` e `render/Backdrop.kt` |
| Un aspecto novo | `Settings.style` (valor novo), `Look.configure`, `Backdrop`, e un `if` nos debuxantes |
| Engadir un widget novo | clase en `widget/Widgets.kt`, `res/xml/widget_*.xml`, `<receiver>` no manifest, `Refresh.PROVIDERS`, un `Renderer` en `render/` |
| Cando se actualizan os widgets | `widget/Alarms.kt` |
| Textos visibles / idiomas | `res/values/strings.xml` (nunca escritos no código; nos widgets `str(R.string.x)`). Outro idioma: `res/values-XX/strings.xml` |
| Engadir widget desde a app / vistas previas | `ui/PinWidget.kt`, `res/drawable*-nodpi/preview_*.png` |
| Aspecto por defecto e aspecto «Sistema» | `data/Settings.kt::look`, `render/Look.kt::systemColors` |
| Letras do teléfono (listado, filtro, NDot/NType) | `render/PhoneFonts.kt` |
| Vacacións | `data/Holidays.kt`, `ui/DateCalendar.kt` (tamén para cambios en bloque, con `model/BulkChange.kt`), `model/Periods.kt` |
| Avisos antes de clase | `widget/Notify.kt` |
| Que toca agora/despois | `model/Timeline.kt` (único sitio), `data/Moment.kt` |
| Seccións de Axustes | `ui/HolidaysSection.kt`, `ui/NotifySection.kt`, `ui/BatterySection.kt` |
| Cambios puntuais e tarefas | `model/Change.kt`, `data/Changes.kt`, `data/Tasks.kt`, `model/Task.kt`, `data/Rules.kt`, `ui/SessionMenu.kt` |
| Vista semanal | `ui/WeekView.kt` |
| Silencio en clase | `widget/Quiet.kt` |
| Alarmas (un só programador) | `widget/Scheduler.kt`, lóxica pura en `model/Schedule.kt` |
| Partes do reloxo | `render/ClockMarks.kt`, `ClockCenter.kt`, `ClockList.kt` |
| Editor de materias | `ui/ClassEditor.kt`, `ui/SessionList.kt`, `ui/SubjectColorPicker.kt` |
| Formato da copia | `model/BackupFormat.kt` |
| Linguaxe de cada horario | `data/Terms.kt` e as cadeas `*_gen` de `strings.xml` |
| Formato do txt | `data/TxtFormat.kt` (+ `instrucciones_txt_horario.md`) |
| Cores das materias | `data/Colors.kt` (UI: swatches en `ui/ClassEditor.kt`) |
| Campos dunha sesión | `model/Model.kt::Item`, `data/TxtFormat.kt`, `ui/ClassEditor.kt`, e os debuxantes |
| Unha pantalla nova | `ui/XxxScreen.kt` (`: Screen(app)`), rexistrala en `MainActivity.screens/onCreate` e en `Nav` |
| Un botón/control novo na UI | usar axudas de `ui/UiBase.kt` |
| Importar/exportar/ficheiros | `ui/FileIo.kt` |
| Tema claro/escuro da app | `ui/Palette.kt` |

## Contratos clave

- `Profiles.items(ctx, id)` devolve as sesións e **deixa cargadas as cores** do horario; chámao antes de `Colors.color(name)`.
- Antes de debuxar un widget: `Look.configure(ctx, sid)` e `Look.px = píxeles por dp do bitmap` (ver `widget/Refresh.kt`).
- Os minutos van como `Int` desde as 0:00 (545 = 9:05). Día 0 = luns … 6 = domingo; un horario mostra 5 ou 7 (`Profiles.days`).
- `MainActivity.commit()` garda `items`, actualiza widgets e redebuxa o editor. Úsase despois de modificar `items`.
- Pantallas: `go(Nav.X)` mostra e fai `render()`. Despois dun `recreate()` (tema, letra...) poñer `MainActivity.reopen = Nav.X`.
- Os `Settings.x` son `Pref<T>`: `Settings.x.get(ctx)`, `Settings.x.set(ctx, v)`.

## Claves de SharedPreferences (arquivo "h")

Globais: ver `Settings.kt` (`style2, theme, accent, fontMain...`). Por horario `<id>`: `n_` nome, `t_` clases (txt), `d_` días,
`c_` cores paleta, `k_` cores libres. `ids` lista, `active` horario predeterminado, `w_<idWidget>` horario dun widget.

## Trampas coñecidas

- En comentarios `/** */` non escribir `/*` dentro (Kotlin admite comentarios aniñados e queda sen pechar).
- `render/*` usan `import gal.horario.app.Look.INK` etc. (non se pode `import Look.*` dun `object`).
- Un widget é un `Bitmap`: tamaño limitado (~380 000 px en `Refresh.draw`). `Look.px` converte dp a píxeles.
- O aspecto Nothing usa a letra de puntos (Doto) só para ASCII; con acentos cae á letra normal.

## Comprobar o código

- `tools/outline.sh [ruta]`: lista clases e funcións con número de liña (mira o esquema antes de abrir un ficheiro).
- `tools/check-compile.sh`: compila todo o Kotlin contra `android.jar` (descarga kotlinc e android.jar de GitHub, ~1 min).
- `tools/run-tests.sh`: corre as probas de `app/src/test` (só código Kotlin puro: `model/` e `data/TxtFormat.kt`).
- GitHub Actions (`.github/workflows/build.yml`) xera o APK e corre as probas con Gradle.
- Non se pode probar a UI nin os widgets fóra dun móbil: o que se comproba é que compila e a lóxica pura.
