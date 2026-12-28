# Como facer o ficheiro .txt do horario (para a app Horario Widget)

A app importa o horario desde un ficheiro de texto (.txt, codificación UTF-8). Cando che pidan crear ese ficheiro, segue estas regras.

## Formato

Unha clase por liña, con campos separados por punto e coma (`;`):

```
días;inicio;fin;materia;grupos;aula;tipo
```

| Campo | Obrigatorio | Descrición |
|---|---|---|
| días | Si | Un ou varios días separados por comas: `Luns`, `Martes`, `Mércores`, `Xoves`, `Venres`. Tamén se admiten `Sábado` e `Domingo` (a app activa eses días). |
| inicio | Si | Hora de inicio, en formato 24 h (`8:25`, `13:15`). |
| fin | Si | Hora de fin, no mesmo formato. Debe ser posterior á de inicio. |
| materia | Si | Nome da materia ou actividade. |
| grupos | Non | Grupos ou información adicional (`1BACB, 1BACC`). |
| aula | Non | Aula desta sesión. Pode ser un número (`12`) ou texto (`Lab 2`). |
| tipo | Non | Escribe `outra` se non é unha clase (garda, reunión, etc.). Saen raiadas. Se está baleiro, é clase. |

Os campos optativos poden quedar baleiros. Se non hai grupos nin aula pero si tipo, deixa os ocos: `Martes;12:25;13:15;XD;;;outra`.

**Columna 8, opcional (repetición):** para materias que non se repiten todas as semanas, `semanas@data`, onde a data (aaaammdd) é o luns dunha semana con clase. Exemplo, cada dúas semanas desde o 4/1/2027: `Luns;9:15;10:05;Materia;;;;2@20270104`.

## Regras importantes

1. **Unha liña por cada combinación de hora, materia, grupos e aula.** Se a mesma materia ten a mesma hora en varios días, xunta os días na mesma liña: `Mércores,Xoves;9:15;10:05;Materia;Grupo`.
2. **Se a mesma materia ten horas ou aulas distintas segundo o día, usa liñas separadas.**
3. Non uses `;` dentro dos textos (materia, grupos ou aula). Usa comas.
4. As liñas que empezan por `#` son comentarios e a app ignóraas. Serve para a cabeceira.
5. Admítense de luns a domingo. Os horarios amosan de luns a venres por defecto (cambiable en «Opcións»); ao importar un ficheiro, actívanse os días que leven clases.
6. Escribe os días con maiúscula inicial e os acentos correctos (`Mércores`). A app recoñece pola abreviatura (`Lu`, `Ma`, `Me`, `Xo`, `Ve`, `Sá`, `Do`).
7. As cores asígnaas a app soa, polo nome da materia. Non hai que poñelas no ficheiro.
8. Dá igual a orde das liñas.

## Que non facer

- **Non inventes datos.** Se a persoa non indicou aulas, deixa o campo baleiro. Se non indicou grupos, igual. Se non estás seguro dunha hora, dun día ou dun nome lido nunha imaxe, pregunta antes de escribilo.
- Non marques unha materia como `outra` se a persoa non o pediu ou non está claro. Pregunta ou deixa que a app o cambie.
- Non engadas materias de exemplo ao ficheiro final.

## Se parten dunha imaxe ou dun horario en táboa

1. Le a táboa por días e por franxas horarias.
2. Escribe o que ves. Se algo é ilexible ou dubidoso (por exemplo, unha frecha que une dúas celas, ou unha anotación a man), pregunta.
3. Agrupa os días que comparten hora, materia, grupos e aula.
4. Entrega o ficheiro .txt listo para descargar, con cabeceira de comentarios.

## Exemplo con datos xenéricos

```
# Horario. Formato: días;inicio;fin;materia;grupos;aula;tipo
# Varios días na mesma liña, separados por comas.
Luns,Mércores;9:15;10:05;Materia A;Grupo 1
Martes;11:15;12:05;Materia A;Grupo 1;Lab 2
Xoves,Venres;8:25;9:15;Materia B;;12
Martes;12:25;13:15;Garda;;;outra
```

Neste exemplo, "Materia A" ten a mesma hora o luns e o mércores (unha liña) e outra hora o martes cunha aula distinta (outra liña). "Materia B" non ten grupos pero si aula. "Garda" non é clase.

## Cando se importa

- Se o horario activo da app está baleiro, o ficheiro cárgase directamente.
- Se xa ten clases, a app pregunta se **substituír** ou **engadir**.
- As liñas inválidas (día descoñecido, hora de fin anterior á de inicio, materia baleira) ignóranse sen avisar. Se unha liña non aparece despois de importar, revisa o seu formato.
