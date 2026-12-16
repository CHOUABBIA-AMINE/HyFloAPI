/**
 *
 * @Project     : HyFloAPI
 * @Product     : HyFlo - Hydrocarbon Flow Management Platform
 * @Author      : OpenAI Codex
 * @Owner       : SONATRACH / TRC : Digitalization Initiative
 *
 * @Name        : SvgSymbolValidator
 * @CreatedOn   : 12-16-2026
 * @UpdatedOn   : 12-16-2026
 *
 * @Type        : Class
 * @Layer       : Application Service
 * @Module      : Modules / Engineering / Assets
 * @Package     : dz.sh.hyflo.modules.engineering.assets.application.service
 *
 * @Description : Validates and reconstructs bounded monochrome SVG geometry.
 */

package dz.sh.hyflo.modules.engineering.assets.application.service;

import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

public final class SvgSymbolValidator {
    private static final String SVG = "http://www.w3.org/2000/svg";
    private static final int MAX_BYTES = 16_384;
    private static final BigDecimal LIMIT = BigDecimal.valueOf(4096);
    private static final Pattern NUMBER = Pattern.compile("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)(?:[eE][+-]?[0-9]+)?");
    private static final Set<String> PAINT = Set.of("fill", "stroke", "stroke-width", "stroke-linecap", "stroke-linejoin", "fill-rule");
    private static final Set<String> NONNEGATIVE = Set.of("r", "rx", "ry", "width", "height", "stroke-width");
    private static final Map<String, Set<String>> GEOMETRY = Map.of(
            "svg", Set.of("viewBox"), "g", Set.of(), "path", Set.of("d"),
            "circle", Set.of("cx", "cy", "r"), "rect", Set.of("x", "y", "width", "height", "rx", "ry"),
            "line", Set.of("x1", "y1", "x2", "y2"), "polyline", Set.of("points"),
            "polygon", Set.of("points"), "ellipse", Set.of("cx", "cy", "rx", "ry"));
    private static final Map<String, Set<String>> REQUIRED = Map.of(
            "svg", Set.of("viewBox"), "g", Set.of(), "path", Set.of("d"),
            "circle", Set.of("r"), "rect", Set.of("width", "height"),
            "line", Set.of("x1", "y1", "x2", "y2"), "polyline", Set.of("points"),
            "polygon", Set.of("points"), "ellipse", Set.of("rx", "ry"));

    private SvgSymbolValidator() {}

    public static String canonicalize(String source) {
        if (source == null || source.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) throw invalid();
        final javax.xml.parsers.DocumentBuilder builder;
        try {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);
            builder = factory.newDocumentBuilder();
            builder.setEntityResolver((publicId, systemId) -> { throw new SAXException("External resolution denied"); });
            builder.setErrorHandler(new DefaultHandler() {
                @Override public void error(org.xml.sax.SAXParseException e) throws SAXException { throw e; }
                @Override public void fatalError(org.xml.sax.SAXParseException e) throws SAXException { throw e; }
            });
        } catch (ParserConfigurationException | RuntimeException unavailable) {
            throw new IllegalStateException("Secure SVG parsing unavailable");
        }
        try {
            var document = builder.parse(new InputSource(new StringReader(source)));
            var root = document.getDocumentElement();
            for (Node node = document.getFirstChild(); node != null; node = node.getNextSibling()) {
                if (node != root && !whitespace(node)) throw invalid();
            }
            var budget = new Budget();
            var output = new StringBuilder();
            emit(root, 1, budget, output);
            if (output.toString().getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) throw invalid();
            return output.toString();
        } catch (SAXException | java.io.IOException malformed) {
            throw invalid();
        }
    }

    private static boolean whitespace(Node node) {
        return node.getNodeType() == Node.TEXT_NODE && node.getNodeValue().matches("[ \\t\\r\\n]*");
    }

    private static void emit(Element element, int depth, Budget budget, StringBuilder out) {
        if (++budget.elements > 128 || depth > 8 || !SVG.equals(element.getNamespaceURI())
                || element.getPrefix() != null) throw invalid();
        String tag = element.getLocalName();
        if (!GEOMETRY.containsKey(tag) || ("svg".equals(tag) != (depth == 1))) throw invalid();
        var attributes = new TreeMap<String, String>();
        var nodes = element.getAttributes();
        for (int i = 0; i < nodes.getLength(); i++) {
            var attr = nodes.item(i);
            String key = attr.getNodeName(), value = attr.getNodeValue();
            if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(attr.getNamespaceURI())) {
                if (depth != 1 || !"xmlns".equals(key) || !SVG.equals(value)) throw invalid();
                continue;
            }
            if (attr.getNamespaceURI() != null || (!PAINT.contains(key) && !GEOMETRY.get(tag).contains(key))) throw invalid();
            String canonical = switch (key) {
                case "viewBox" -> {
                    String box = sequence(value, budget, 4, 4, 1);
                    if (!"0 0 64 64".equals(box)) throw invalid();
                    yield box;
                }
                case "d" -> path(value, budget);
                case "points" -> sequence(value, budget, "polygon".equals(tag) ? 6 : 4, 4096, 2);
                case "fill", "stroke" -> switch (value.strip()) {
                    case "none" -> "none";
                    case "currentColor", "black", "#000", "#000000" -> "currentColor";
                    default -> throw invalid();
                };
                case "stroke-linecap" -> choice(value, Set.of("butt", "round", "square"));
                case "stroke-linejoin" -> choice(value, Set.of("miter", "round", "bevel"));
                case "fill-rule" -> choice(value, Set.of("nonzero", "evenodd"));
                default -> {
                    var reader = new Tokens(value, budget, false);
                    String number = reader.number(false, NONNEGATIVE.contains(key), false);
                    if (reader.more()) throw invalid();
                    yield number;
                }
            };
            if (attributes.put(key, canonical) != null) throw invalid();
        }
        if (!attributes.keySet().containsAll(REQUIRED.get(tag))) throw invalid();
        out.append('<').append(tag);
        if (depth == 1) out.append(" xmlns=\"").append(SVG).append('"');
        attributes.forEach((key, value) -> out.append(' ').append(key).append("=\"").append(value).append('"'));
        boolean container = "svg".equals(tag) || "g".equals(tag);
        if (container) out.append('>');
        for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
            if (child.getNodeType() == Node.ELEMENT_NODE && container) emit((Element) child, depth + 1, budget, out);
            else if (!whitespace(child)) throw invalid();
        }
        if (container) out.append("</").append(tag).append('>');
        else out.append("/>");
    }

    private static String choice(String value, Set<String> choices) {
        value = value.strip();
        if (!choices.contains(value)) throw invalid();
        return value;
    }

    private static String sequence(String value, Budget budget, int min, int max, int multiple) {
        var reader = new Tokens(value, budget, false);
        var result = new StringBuilder();
        int count = 0;
        while (reader.more()) {
            if (count == max) throw invalid();
            append(result, reader.number(count > 0, false, false));
            count++;
        }
        if (count < min || count % multiple != 0) throw invalid();
        return result.toString();
    }

    private static String path(String value, Budget budget) {
        var reader = new Tokens(value, budget, true);
        var result = new StringBuilder();
        char command = 0;
        boolean first = true;
        while (reader.more()) {
            boolean explicit = reader.commandAhead();
            if (explicit) {
                command = reader.command();
                if (first && command != 'M' && command != 'm') throw invalid();
                if (command == 'Z' || command == 'z') {
                    append(result, Character.toString(command));
                    command = 0;
                    first = false;
                    continue;
                }
            } else if (command == 0) throw invalid();
            int arity = switch (Character.toUpperCase(command)) {
                case 'M', 'L', 'T' -> 2;
                case 'H', 'V' -> 1;
                case 'C' -> 6;
                case 'S', 'Q' -> 4;
                case 'A' -> 7;
                default -> throw invalid();
            };
            // Emit explicit commands for implicit repetitions, including moveto's implicit lineto.
            if (!explicit) reader.countPathToken();
            append(result, Character.toString(command));
            for (int i = 0; i < arity; i++) {
                boolean arc = Character.toUpperCase(command) == 'A';
                append(result, reader.number(i > 0 || !explicit, arc && i < 2, arc && (i == 3 || i == 4)));
            }
            if (command == 'M') command = 'L';
            if (command == 'm') command = 'l';
            first = false;
        }
        if (first) throw invalid();
        return result.toString();
    }

    private static void append(StringBuilder builder, String token) {
        if (!builder.isEmpty()) builder.append(' ');
        builder.append(token);
    }

    private static final class Budget {
        int elements;
        int numbers;
        int pathTokens;
    }

    private static final class Tokens {
        private final String input;
        private final Budget budget;
        private final boolean path;
        private int offset;

        Tokens(String input, Budget budget, boolean path) {
            this.input = input;
            this.budget = budget;
            this.path = path;
        }

        private void skipSpace() {
            while (offset < input.length() && " \t\r\n".indexOf(input.charAt(offset)) >= 0) offset++;
        }

        boolean more() {
            int start = offset;
            skipSpace();
            boolean found = offset < input.length();
            offset = start;
            return found;
        }

        boolean commandAhead() {
            skipSpace();
            return offset < input.length() && "MLHVCSQTAZmlhvcsqtaz".indexOf(input.charAt(offset)) >= 0;
        }

        char command() {
            if (!commandAhead()) throw invalid();
            countPathToken();
            return input.charAt(offset++);
        }

        void countPathToken() {
            if (path && ++budget.pathTokens > 2048) throw invalid();
        }

        String number(boolean commaAllowed, boolean nonnegative, boolean flag) {
            int start = offset;
            skipSpace();
            boolean separated = offset > start;
            if (offset < input.length() && input.charAt(offset) == ',') {
                if (!commaAllowed) throw invalid();
                offset++;
                skipSpace();
                separated = true;
            }
            if (!path && commaAllowed && !separated) throw invalid();
            if (++budget.numbers > 4096) throw invalid();
            countPathToken();
            if (flag) {
                if (offset >= input.length() || (input.charAt(offset) != '0' && input.charAt(offset) != '1')) throw invalid();
                return Character.toString(input.charAt(offset++));
            }
            var matcher = NUMBER.matcher(input).region(offset, input.length());
            if (!matcher.lookingAt()) throw invalid();
            offset = matcher.end();
            try {
                var number = new BigDecimal(matcher.group()).stripTrailingZeros();
                if (number.abs().compareTo(LIMIT) > 0 || (nonnegative && number.signum() < 0)) throw invalid();
                return number.signum() == 0 ? "0" : number.toString().replace("E+", "e").replace("E", "e");
            } catch (ArithmeticException | NumberFormatException malformed) {
                throw invalid();
            }
        }
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("Invalid graphical symbol SVG");
    }
}
