# Mapa do proxecto (para quen o modifique, persoa ou IA)

App Android en Kotlin, **sen dependencias** (só o framework). Un único paquete, `gal.horario.app`; as carpetas
de `app/src/main/java/gal/horario/app/` só organizan os ficheiros. Todo o UI está feito en código (sen XML de pantallas).
Os widgets son **imaxes** (Bitmap debuxado con Canvas) dentro de `res/layout/widget_image.xml`.

> **Regra para aforrar tokens:** non leas ficheiros enteiros "por se acaso". Mira a táboa "Onde tocar" de abaixo,
> abre só o ficheiro indicado (son curtos) e usa `tools/check-compile.sh` para comprobar.

## Ficheiros principais

| Ficheiro | Responsabilidade |
|---|---|
| `MainActivity.kt` | Controlador: estado compartido (`sid`, `items`, `day`), `go(Nav.X)`, intents, reparte `onActivityResult`. |
| `model/Model.kt` | `Item`, `Days` (nomes), `fmtTime`, `roomLabel`, `scheduleRange`. Puro Kotlin. |
| `model/Timeline.kt` | `Timeline.nextItem`: a seguinte sesión. Puro Kotlin. |
| `data/Prefs.kt` | `Prefs.sp(ctx)` e a clase `Pref<T>` (`get/set/reset`). Único sitio que abre SharedPreferences. |
| `data/Settings.kt` | Axustes globais como `Settings.accent.get(ctx)`. **Engadir un axuste = unha liña `val`.** `isNight`, `resetCustom`. |
| `data/Profiles.kt` | Horarios: lista, nome, días 5/7, texto, horario de cada widget, `items`/`saveItems`. |
| `data/Colors.kt` | Cor de cada materia (paleta única + cor libre), `textOn`, contraste. |
| `data/TxtFormat.kt` | `parse` / `serialize` / `exportText` do formato txt. Puro Kotlin. |
| `data/Backup.kt` | Copia de seguridade de todos os horarios (`exportAll` / `importAll`). |
| `render/Look.kt` | Estado visual dos debuxantes (cores do aspecto, axustes) e `configure(ctx, sid)`. |
| `render/DrawKit.kt` | `paint`, `fit`, `mix`, `roomOf`, `detailOf`. |
| `render/TextLayout.kt` | `wrap` (quebra só en espazos) e `cellText` (texto que ocupa todo o alto da cela). |
| `render/Backdrop.kt` | `baseBitmap`: fondo segundo o aspecto. |
| `render/ClockRenderer.kt` | Widget reloxo, en métodos: `track`, `arcs`, `marks`, `hand`, `center`, `nextStrip`, `list`. |
| `render/ScheduleRenderer.kt` | Horario semanal aspectos Lucent/Cores (+ dispatch). |
| `render/ScheduleNothing.kt` | Horario semanal aspecto Nothing. |
| `render/NextCardRenderer.kt` | Widget "Seguinte clase". |
| `render/Stripes.kt` | `drawStripes` (raias transparentes) e `StripeDrawable` (para vistas). |
| `render/Fonts.kt` | Tipografías (Geist, Doto, sistema, importada). `Fonts.regular/bold/dot`. |
| `widget/Refresh.kt` | Debuxa e actualiza widgets (`all`, `update`). Elixe tamaño do bitmap. |
| `widget/Alarms.kt` | Próxima alarma de redebuxo (cambio de clase, medianoite, 5 min en clase). |
| `widget/Describe.kt` | Texto de accesibilidade (TalkBack). |
| `widget/ErrorCard.kt` | Imaxe de erro se un widget falla. |
| `widget/Widgets.kt` | `ClockWidget`, `ScheduleWidget`, `NextWidget`, `TickReceiver`. |
| `widget/ConfigActivity.kt` | Pantalla "que horario mostra este widget". |
| `widget/Icon.kt` | Cambio de icono claro/escuro (activity-alias). |
| `ui/Nav.kt` | Constantes das pantallas: `HOME, EDITOR, OPTIONS, SETTINGS, CUSTOMIZE`. |
| `ui/Palette.kt` | Cores da app (claro/escuro). |
| `ui/UiBase.kt` | Axudas de vistas: `dp, round, lp, pill, seg, ask, slider, toggle, colorRow, note, bigButton`... |
| `ui/Screen.kt` | `AppUi` (estado compartido + navegación) e `Screen` (vista raíz + `render()`). |
| `ui/HomeScreen.kt` | Lista de horarios. |
| `ui/EditorScreen.kt` | Editor dun horario (días, tarxetas, desfacer). |
| `ui/ClassEditor.kt` | Diálogo de materia: sesións por día, cor, tipo. |
| `ui/OptionsScreen.kt` | Opcións dun horario. |
| `ui/SettingsScreen.kt` | Axustes da app. |
| `ui/CustomizeScreen.kt` | Personalizar (letras, cores, formas) con vista previa. |
| `ui/ColorPicker.kt` | Diálogo de cor libre. |
| `ui/FileIo.kt` | Todo o que usa ficheiros (SAF, "Abrir con", letras). |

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
| «Pendente» e sesións soltas | `model/Extra.kt`, `model/Agenda.kt`, `data/OneOffs.kt`, `ui/AgendaSheet.kt`, `ui/ExtraForm.kt` |
| Inicio e fin do horario | `data/SchedulePeriod.kt` |
| Opcións dun horario (novo e existente) | `model/ScheduleConfig.kt`, `ui/ScheduleFields.kt`, `ui/NewScheduleForm.kt` |
| Repetición cada x semanas | `model/Extra.kt::occursOn`, `ui/RepeatPicker.kt` |
| Primeiro uso | `ui/Onboarding.kt`, `data/SampleSchedule.kt` |
| Fondo e acento (todos os aspectos) | `render/ThemeColors.kt` |
| Primeiro arranque e guías | `ui/Onboarding.kt`; pasos en `ui/Tours.kt`, `ui/TourGuide.kt`, `ui/CoachOverlay.kt` |
| Mover unha clase | `ui/ExtraForm.kt`, `data/OneOffs.kt::put/remove` |
| Exames e notas | `ui/NotesSheet.kt`; datas e horas dunha materia: `ui/SubjectDates.kt` |
| Pantalla de exames | `model/Exams.kt`, `ui/ExamsScreen.kt` |
| Recheo para barras do sistema (Android 15+) | `ui/Insets.kt` |
| Editor de materias | `ui/ClassEditor.kt` (diálogo), `ui/ClassForm.kt` (campos), `ui/TypeSelector.kt` |
| Probas da interface | `app/src/test/java/gal/horario/app/ui/` (Robolectric) |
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
- GitHub Actions (`.github/workflows/build.yml`) xera o APK, súbeo e despois corre as probas; se fallan, a execución queda en vermello.
- Non se pode probar a UI nin os widgets fóra dun móbil: o que se comproba é que compila e a lóxica pura.

## Convencións

- Lóxica sen Android en `model/`, coa súa proba en `app/src/test`.
- Textos en `strings.xml`; as variantes xenéricas (`*_gen`) rexístranse en `data/Terms.kt`.
- Alarmas só a través de `widget/Scheduler.kt`; preferencias a través de `Pref`.
