package com.osrstraduccion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.runelite.api.Client;
import net.runelite.api.FontTypeFace;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;

/**
 * Resumen de la guía de habilidades nueva (ventana 860): el juego dibuja cada palabra en un componente propio
 * (con iconos intercalados), así que no se puede traducir componente a componente. Aquí se juntan las palabras
 * de cada párrafo, se busca la traducción del párrafo entero y, si existe, se escribe en un solo componente a
 * todo el ancho, se ocultan las palabras e iconos sueltos y se recolocan los párrafos siguientes.
 */
final class SkillGuideOverviewTranslator
{
    static final int GROUP = 860;
    /** OVERVIEW_CONTENT_1 y OVERVIEW_CONTENT_2 (InterfaceID.SkillGuideV2). */
    static final int[] CONTAINERS = {14, 15};

    interface Lookup
    {
        /** Traducción del párrafo inglés (ya unido), o null si no hay. */
        String translate(String english);

        /** Párrafo sin traducción, para el registro colaborativo. */
        void missing(String english);
    }

    private final Widget[] processedFirst = new Widget[CONTAINERS.length];
    private final int[] processedLength = new int[CONTAINERS.length];
    private final String[] processedText = new String[CONTAINERS.length];

    private static boolean sameText(String a, String b)
    {
        return a == null ? b == null : a.equals(b);
    }

    static boolean isOverviewContainer(Widget widget)
    {
        if (widget == null || (widget.getId() >>> 16) != GROUP)
        {
            return false;
        }
        int child = widget.getId() & 0xFFFF;
        for (int container : CONTAINERS)
        {
            if (child == container)
            {
                return true;
            }
        }
        return false;
    }

    void reset()
    {
        for (int i = 0; i < CONTAINERS.length; i++)
        {
            processedFirst[i] = null;
            processedLength[i] = 0;
            processedText[i] = null;
        }
    }

    void translate(Client client, Lookup lookup)
    {
        for (int i = 0; i < CONTAINERS.length; i++)
        {
            Widget container = client.getWidget(GROUP, CONTAINERS[i]);
            if (container == null || container.isHidden())
            {
                continue;
            }
            Widget[] kids = container.getDynamicChildren();
            if (kids == null || kids.length == 0)
            {
                continue;
            }
            // El juego vuelve a crear (o reescribir) las palabras al cambiar de habilidad o de pestaña: solo
            // entonces se rehace
            if (kids[0] == processedFirst[i] && kids.length == processedLength[i]
                && sameText(kids[0].getText(), processedText[i]))
            {
                continue;
            }
            translateContainer(container, kids, lookup);
            processedFirst[i] = kids[0];
            processedLength[i] = kids.length;
            processedText[i] = kids[0].getText();
        }
    }

    private static final class Item
    {
        final Widget widget;
        final boolean text;
        final int x;
        final int y;

        Item(Widget widget)
        {
            this.widget = widget;
            this.text = widget.getType() == WidgetType.TEXT;
            this.x = widget.getOriginalX();
            this.y = widget.getOriginalY();
        }
    }

    private static final class Paragraph
    {
        final List<Item> items = new ArrayList<>();
        int top;
        int bottom;
    }

    private void translateContainer(Widget container, Widget[] kids, Lookup lookup)
    {
        List<Item> items = new ArrayList<>();
        for (Widget kid : kids)
        {
            if (kid != null && !kid.isSelfHidden()
                && (kid.getType() == WidgetType.TEXT || kid.getType() == WidgetType.GRAPHIC))
            {
                items.add(new Item(kid));
            }
        }
        if (items.isEmpty())
        {
            return;
        }
        items.sort(Comparator.<Item>comparingInt(it -> it.y).thenComparingInt(it -> it.x));

        // Líneas: componentes a la misma altura (los iconos pueden ir 1-2 px más arriba)
        List<List<Item>> lines = new ArrayList<>();
        List<Integer> lineTops = new ArrayList<>();
        for (Item item : items)
        {
            if (!lines.isEmpty() && item.y - lineTops.get(lineTops.size() - 1) <= 4)
            {
                lines.get(lines.size() - 1).add(item);
            }
            else
            {
                List<Item> line = new ArrayList<>();
                line.add(item);
                lines.add(line);
                lineTops.add(item.y);
            }
        }

        int lineHeight = 16;
        for (List<Item> line : lines)
        {
            for (Item item : line)
            {
                if (item.text && item.widget.getOriginalHeight() > 0)
                {
                    lineHeight = item.widget.getOriginalHeight();
                    break;
                }
            }
        }

        int bodyFont = bodyFont(items);

        int left = minTextX(items);

        // Párrafos: las líneas seguidas van cada 16 px (hasta 18-19 si llevan un icono grande); entre párrafos
        // hay una línea en blanco (24 px). Cada interacción entre habilidades empieza en una línea nueva con el
        // icono de la habilidad. Los títulos (otra fuente, p. ej. "Getting Started" en negrita) van aparte.
        List<Paragraph> paragraphs = new ArrayList<>();
        Paragraph current = null;
        int previousTop = Integer.MIN_VALUE;
        boolean previousHeading = false;
        for (int l = 0; l < lines.size(); l++)
        {
            int top = lineTops.get(l);
            int step = top - previousTop;
            boolean heading = isHeading(lines.get(l), bodyFont);
            if (current == null || heading || previousHeading || step >= lineHeight + 6
                || (step >= lineHeight + 2 && startsWithIcon(lines.get(l), left)))
            {
                current = new Paragraph();
                current.top = top;
                paragraphs.add(current);
            }
            current.items.addAll(lines.get(l));
            current.bottom = top + lineHeight;
            previousTop = top;
            previousHeading = heading;
        }

        int originalBottom = paragraphs.get(paragraphs.size() - 1).bottom;
        int cursor = paragraphs.get(0).top;
        int width = Math.max(50, container.getWidth() - 2 * left);
        for (int p = 0; p < paragraphs.size(); p++)
        {
            Paragraph paragraph = paragraphs.get(p);
            int gap = p + 1 < paragraphs.size() ? paragraphs.get(p + 1).top - paragraph.bottom : 0;
            String english = joinWords(paragraph);
            Item first = firstText(paragraph);
            String translation = english.isEmpty() || first == null ? null : lookup.translate(english);
            int height;
            if (translation != null)
            {
                // Un icono al principio del párrafo (p. ej. el de cada habilidad en "Skill Interactions") se
                // conserva y el texto va a su derecha; los iconos de en medio se ocultan
                Item leadingIcon = leadingIcon(paragraph, left);
                int textX = left;
                if (leadingIcon != null)
                {
                    leadingIcon.widget.setOriginalY(cursor + (leadingIcon.y - paragraph.top));
                    leadingIcon.widget.revalidate();
                    textX = leadingIcon.x + leadingIcon.widget.getOriginalWidth() + 1;
                }
                int textWidth = Math.max(50, width - (textX - left));
                Widget target = first.widget;
                int color = dominantColor(paragraph, target.getTextColor());
                FontTypeFace font = target.getFont();
                int lineCount = font == null ? estimateLines(translation, textWidth) : countLines(font, translation, textWidth);
                height = lineCount * lineHeight;
                for (Item item : paragraph.items)
                {
                    if (item != first && item != leadingIcon)
                    {
                        item.widget.setHidden(true);
                    }
                }
                target.setText(translation);
                target.setTextColor(color);
                target.setOriginalX(textX);
                target.setOriginalY(cursor);
                target.setOriginalWidth(textWidth);
                target.setOriginalHeight(height);
                target.setLineHeight(lineHeight);
                target.setXTextAlignment(0);
                target.setYTextAlignment(0);
                target.revalidate();
            }
            else
            {
                if (!english.isEmpty())
                {
                    lookup.missing(english);
                }
                height = paragraph.bottom - paragraph.top;
                int delta = cursor - paragraph.top;
                if (delta != 0)
                {
                    for (Item item : paragraph.items)
                    {
                        item.widget.setOriginalY(item.y + delta);
                        item.widget.revalidate();
                    }
                }
            }
            cursor += height + gap;
        }

        int newBottom = cursor;
        int scrollHeight = container.getScrollHeight();
        if (scrollHeight > 0)
        {
            container.setScrollHeight(Math.max(container.getHeight(), scrollHeight + newBottom - originalBottom));
            container.revalidateScroll();
        }
    }

    /** La fuente más usada (por número de palabras) es la del cuerpo del texto. */
    private static int bodyFont(List<Item> items)
    {
        java.util.Map<Integer, Integer> counts = new java.util.HashMap<>();
        int best = -1;
        int bestCount = 0;
        for (Item item : items)
        {
            if (!item.text)
            {
                continue;
            }
            int font = item.widget.getFontId();
            int count = counts.merge(font, 1, Integer::sum);
            if (count > bestCount)
            {
                best = font;
                bestCount = count;
            }
        }
        return best;
    }

    private static boolean isHeading(List<Item> line, int bodyFont)
    {
        boolean anyText = false;
        for (Item item : line)
        {
            if (!item.text)
            {
                return false;
            }
            anyText = true;
            if (item.widget.getFontId() == bodyFont)
            {
                return false;
            }
        }
        return anyText;
    }

    private static boolean startsWithIcon(List<Item> line, int left)
    {
        for (Item item : line)
        {
            if (!item.text && item.x <= left + 2 && item.widget.getSpriteId() >= 0)
            {
                return true;
            }
        }
        return false;
    }

    private static Item leadingIcon(Paragraph paragraph, int left)
    {
        for (Item item : paragraph.items)
        {
            if (item.y - paragraph.top > 4)
            {
                break;
            }
            if (!item.text && item.x <= left + 2 && item.widget.getSpriteId() >= 0)
            {
                return item;
            }
        }
        return null;
    }

    /** Color con más letras del párrafo: así un comienzo resaltado en blanco no tiñe todo el párrafo. */
    private static int dominantColor(Paragraph paragraph, int fallback)
    {
        java.util.Map<Integer, Integer> counts = new java.util.HashMap<>();
        int best = fallback;
        int bestCount = 0;
        for (Item item : paragraph.items)
        {
            if (!item.text || item.widget.getText() == null)
            {
                continue;
            }
            int count = counts.merge(item.widget.getTextColor(), item.widget.getText().length(), Integer::sum);
            if (count > bestCount)
            {
                best = item.widget.getTextColor();
                bestCount = count;
            }
        }
        return best;
    }

    private static int minTextX(List<Item> items)
    {
        int min = Integer.MAX_VALUE;
        for (Item item : items)
        {
            if (item.text)
            {
                min = Math.min(min, item.x);
            }
        }
        return min == Integer.MAX_VALUE ? minX(items) : min;
    }

    private static int minX(List<Item> items)
    {
        int min = Integer.MAX_VALUE;
        for (Item item : items)
        {
            min = Math.min(min, item.x);
        }
        return min == Integer.MAX_VALUE ? 0 : min;
    }

    private static Item firstText(Paragraph paragraph)
    {
        for (Item item : paragraph.items)
        {
            if (item.text)
            {
                return item;
            }
        }
        return null;
    }

    /** Une las palabras como en el texto original: sin espacio antes de los signos de puntuación. */
    private static String joinWords(Paragraph paragraph)
    {
        StringBuilder sb = new StringBuilder();
        for (Item item : paragraph.items)
        {
            if (!item.text)
            {
                continue;
            }
            String word = item.widget.getText();
            if (word == null || word.trim().isEmpty())
            {
                continue;
            }
            // Sin etiquetas: "<u=ffff00>Smithing</u>:" se une como "Smithing:" (la búsqueda solo quita el
            // espacio antes de . , ! ?, no antes de los dos puntos)
            word = word.replaceAll("<[^>]*>", "").trim();
            if (word.isEmpty())
            {
                continue;
            }
            if (sb.length() > 0 && !startsWithPunctuation(word))
            {
                sb.append(' ');
            }
            sb.append(word);
        }
        return sb.toString();
    }

    private static boolean startsWithPunctuation(String word)
    {
        char c = word.charAt(0);
        return c == ',' || c == '.' || c == ';' || c == ':' || c == '!' || c == '?' || c == ')';
    }

    private static int countLines(FontTypeFace font, String text, int width)
    {
        int lines = 0;
        for (String block : text.split("(?i)<br\\s*/?>", -1))
        {
            lines++;
            int lineWidth = 0;
            int space = font.getTextWidth(" ");
            for (String word : block.split(" "))
            {
                if (word.isEmpty())
                {
                    continue;
                }
                int w = font.getTextWidth(word);
                if (lineWidth > 0 && lineWidth + space + w > width)
                {
                    lines++;
                    lineWidth = w;
                }
                else
                {
                    lineWidth += (lineWidth > 0 ? space : 0) + w;
                }
            }
        }
        return Math.max(1, lines);
    }

    private static int estimateLines(String text, int width)
    {
        return Math.max(1, (int) Math.ceil(text.length() * 5.5 / width));
    }
}
