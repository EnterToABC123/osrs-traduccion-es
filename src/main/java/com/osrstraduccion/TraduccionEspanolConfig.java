package com.osrstraduccion;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup("osrstraduccion")
public interface TraduccionEspanolConfig extends Config {
    /** De dónde se cargan los diccionarios (uso interno: el modo desarrollador usa los locales). */
    enum TranslationSource {
        REMOTE,
        LOCAL
    }

    // --- Registro colaborativo ---

    @ConfigSection(
        name = "Registro colaborativo",
        description = "Ayuda a traducir: guarda los textos que aún salen en inglés y envíalos",
        position = 0
    )
    String collaborativeSection = "Registro colaborativo";

    @ConfigItem(
        keyName = "recordMissingTranslations",
        name = "Activar registro colaborativo",
        description = "⚠ Al activarlo, el plugin guarda en tu computadora los textos del juego que todavía salen "
            + "en inglés (en .runelite/plugin-data/osrs-traduccion-es/sem-traducao). Puedes enviar ese archivo en "
            + "el GitHub del plugin para ayudar a traducir. No guarda chats, mensajes privados ni nombres de otros "
            + "jugadores, y tu nombre aparece como [player]. No se envía nada solo por internet.",
        section = collaborativeSection,
        position = 0
    )
    default boolean recordMissingTranslations() {
        return false;
    }

    // --- Qué traducir ---

    @ConfigSection(
        name = "Qué traducir",
        description = "Elige qué partes del juego se traducen",
        position = 1
    )
    String whatToTranslate = "Qué traducir";

    @ConfigItem(
        keyName = "enableSettings",
        name = "Ventanas y paneles",
        description = "Paneles laterales (combate, cuenta, estadísticas...), ventanas del juego, ajustes y PIN del "
            + "banco. Si lo apagas, gran parte del juego queda en inglés.",
        section = whatToTranslate,
        position = 0
    )
    default boolean enableSettings() {
        return true;
    }

    @ConfigItem(
        keyName = "enableDialogues",
        name = "Diálogos",
        description = "Lo que dicen los personajes y las opciones de respuesta",
        section = whatToTranslate,
        position = 1
    )
    default boolean enableDialogues() {
        return true;
    }

    @ConfigItem(
        keyName = "enableGameMessages",
        name = "Mensajes del chat",
        description = "Mensajes del juego en el chat (acciones, examinar, avisos) y el historial de diálogos. "
            + "Los chats de otros jugadores nunca se traducen.",
        section = whatToTranslate,
        position = 2
    )
    default boolean enableGameMessages() {
        return true;
    }

    @ConfigItem(
        keyName = "enableMenuEntries",
        name = "Menús de clic derecho",
        description = "Opciones de los menús de personajes, objetos y del clic derecho",
        section = whatToTranslate,
        position = 3
    )
    default boolean enableMenuEntries() {
        return true;
    }

    @ConfigItem(
        keyName = "enableOverhead",
        name = "Frases sobre la cabeza",
        description = "Textos que aparecen sobre la cabeza de los personajes",
        section = whatToTranslate,
        position = 4
    )
    default boolean enableOverhead() {
        return true;
    }

    @ConfigItem(
        keyName = "enableQuestJournal",
        name = "Diario de misiones",
        description = "Diario de cada misión y pergaminos de misión completada",
        section = whatToTranslate,
        position = 5
    )
    default boolean enableQuestJournal() {
        return true;
    }

    @ConfigItem(
        keyName = "enableAchievementDiary",
        name = "Diarios de logros",
        description = "Tareas de los diarios de logros (Achievement Diaries)",
        section = whatToTranslate,
        position = 6
    )
    default boolean enableAchievementDiary() {
        return true;
    }

    @ConfigItem(
        keyName = "enableSkillGuide",
        name = "Guías de habilidades",
        description = "Lo que se desbloquea en cada nivel de cada habilidad",
        section = whatToTranslate,
        position = 7
    )
    default boolean enableSkillGuide() {
        return true;
    }

    @ConfigItem(
        keyName = "enableItems",
        name = "Libros, notas y objetos",
        description = "Libros y notas que se leen en el juego, y la vista previa de objetos",
        section = whatToTranslate,
        position = 8
    )
    default boolean enableItems() {
        return true;
    }

    @ConfigItem(
        keyName = "enableClueScrolls",
        name = "Pistas (clue scrolls)",
        description = "Texto de los pergaminos de pistas, después de que RuneLite reconozca el original",
        section = whatToTranslate,
        position = 9
    )
    default boolean enableClueScrolls() {
        return true;
    }

    @ConfigItem(
        keyName = "enableWelcome",
        name = "Bienvenida e inicio de sesión",
        description = "Pantalla de inicio de sesión y pantalla de bienvenida al entrar",
        section = whatToTranslate,
        position = 10
    )
    default boolean enableWelcome() {
        return true;
    }

    // --- Correcciones visuales ---

    @ConfigSection(
        name = "Correcciones visuales",
        description = "Ajustes de presentación del texto traducido",
        position = 2
    )
    String visualFixes = "Correcciones visuales";

    @ConfigItem(
        keyName = "enableTextWrapFix",
        name = "Ajustar espacio entre líneas",
        description = "Ajusta la altura de las líneas cuando el texto en español es más largo que el original",
        section = visualFixes,
        position = 0
    )
    default boolean enableTextWrapFix() {
        return true;
    }

    // --- Desarrollo ---

    @ConfigSection(
        name = "Desarrollo",
        description = "Solo para quien prueba traducciones antes de publicarlas",
        position = 3,
        closedByDefault = true
    )
    String development = "Desarrollo";

    @ConfigItem(
        keyName = "developerMode",
        name = "Modo desarrollador",
        description = "Usa los diccionarios de la carpeta 'local' (dentro de la carpeta de datos del plugin) en vez "
            + "de los descargados, los recarga al guardarlos y anota un diario de diagnóstico. Los jugadores "
            + "normales no lo necesitan.",
        section = development,
        position = 0
    )
    default boolean developerMode() {
        return false;
    }
}
