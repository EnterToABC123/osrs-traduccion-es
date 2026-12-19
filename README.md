# OSRS Traducción Español

*Spanish translation plugin for Old School RuneScape (RuneLite Plugin Hub). Dialogue, quests, menus, game messages and skill guides in Spanish, updated constantly.*

Plugin de RuneLite que traduce Old School RuneScape al español: diálogos, opciones, menús, mensajes del juego,
diarios de misiones y de logros, libros, objetos y más.

> **🔄 Se actualiza constantemente:** la traducción todavía no es perfecta. Se actualiza **todos los días**,
> corrigiendo errores y traduciendo textos nuevos del juego (quests, Sailing, menús...). Si ves algo en
> inglés o mal traducido, puedes avisar en [Issues](https://github.com/EnterToABC123/osrs-traduccion-es/issues/new/choose).
> Las traducciones nuevas llegan solas: no hace falta reinstalar el plugin.

## 🤝 ¿Quieres ayudar?

Cualquiera puede sugerir traducciones, sin saber programar:
**[✍️ Sugerir una traducción](https://github.com/EnterToABC123/osrs-traduccion-es/issues/new?template=1-sugerir-traduccion.yml)**.
Las reglas de estilo y cómo mandar muchas a la vez están en la guía [Cómo ayudar](CONTRIBUTING.md).

## Cómo instalarlo

1. En RuneLite, abre el panel lateral y haz clic en el icono del enchufe (**Plugin Hub**).
2. Busca **OSRS Traducción Español** y pulsa **Install**.

Los nombres de lugares, objetos, jefes, minijuegos y personajes se dejan en inglés a propósito, para que
coincidan con la wiki y con lo que usan los demás jugadores. Los chats y nombres de otros jugadores nunca
se traducen ni se guardan.

## Funciones

- **Opciones en español**, ordenadas por lo que traducen.
- **Mensajes del chat con color**: se traducen y conservan su color.
- **Registro colaborativo** (opcional, desactivado por defecto): guarda en la carpeta `sem-traducao`
  (dentro de la carpeta de datos del plugin) los textos que salen en inglés, para poder enviarlos y traducirlos.
  No guarda chats ni nombres de otros jugadores, y tu nombre aparece como `[player]`. Nada se envía solo por internet.
- **Modo desarrollador** (opción oculta, solo para probar traducciones): usa los JSON de la carpeta `local`
  dentro de la carpeta de datos del plugin y los recarga al guardarlos.

## Diccionarios

Los diccionarios se descargan de
[EnterToABC123/osrs-translate-translations](https://github.com/EnterToABC123/osrs-translate-translations),
se verifican con SHA-256 y se guardan en la carpeta `translations` dentro de la carpeta de datos del plugin.
Todo el acceso a archivos usa la API `Filepath` de RuneLite.
El plugin hace peticiones a GitHub (api.github.com y raw.githubusercontent.com) para descargarlos;
GitHub ve tu dirección IP como en cualquier descarga. No se envía ningún dato de tu cuenta ni del juego.

## Licencia

BSD-2-Clause.

<sub>Basado en el trabajo de Walter Rezende (OSRS Translate PT-BR).</sub>
