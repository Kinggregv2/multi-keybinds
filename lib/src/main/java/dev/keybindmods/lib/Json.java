package dev.keybindmods.lib;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A small JSON reader and writer, so the mod needs no library that only some Minecraft versions ship.
 * Objects are {@code Map<String, Object>} (insertion ordered), arrays are {@code List<Object>},
 * and the rest are {@code String}, {@code Double}, {@code Boolean} or {@code null}.
 */
public final class Json {
	private final String text;
	private int pos;

	private Json(final String text) {
		this.text = text;
	}

	public static Object parse(final String text) {
		Json json = new Json(text);
		json.skipSpace();
		Object value = json.value();
		json.skipSpace();
		if (json.pos != text.length()) {
			throw json.error("Unexpected text after the end");
		}

		return value;
	}

	// ---------------------------------------------------------------- typed access

	@SuppressWarnings("unchecked")
	public static Map<String, Object> object(final Object value) {
		if (value instanceof Map) {
			return (Map<String, Object>)value;
		}

		throw new IllegalArgumentException("Expected a JSON object");
	}

	@SuppressWarnings("unchecked")
	public static List<Object> array(final Object value) {
		if (value instanceof List) {
			return (List<Object>)value;
		}

		throw new IllegalArgumentException("Expected a JSON array");
	}

	public static String string(final Object value) {
		if (value instanceof String) {
			return (String)value;
		}

		throw new IllegalArgumentException("Expected a JSON string");
	}

	public static int integer(final Object value, final int fallback) {
		return value instanceof Number ? ((Number)value).intValue() : fallback;
	}

	// ---------------------------------------------------------------- writing

	public static String write(final Object value) {
		StringBuilder out = new StringBuilder();
		write(out, value, 0);
		return out.append('\n').toString();
	}

	private static void write(final StringBuilder out, final Object value, final int indent) {
		if (value == null) {
			out.append("null");
		} else if (value instanceof String) {
			quote(out, (String)value);
		} else if (value instanceof Boolean) {
			out.append(value.toString());
		} else if (value instanceof Number) {
			double number = ((Number)value).doubleValue();
			if (number == Math.rint(number) && !Double.isInfinite(number) && Math.abs(number) < 1e15) {
				out.append((long)number);
			} else {
				out.append(number);
			}
		} else if (value instanceof Map) {
			Map<?, ?> map = (Map<?, ?>)value;
			if (map.isEmpty()) {
				out.append("{}");
				return;
			}

			out.append('{');
			Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator();
			while (iterator.hasNext()) {
				Map.Entry<?, ?> entry = iterator.next();
				newline(out, indent + 1);
				quote(out, String.valueOf(entry.getKey()));
				out.append(": ");
				write(out, entry.getValue(), indent + 1);
				if (iterator.hasNext()) {
					out.append(',');
				}
			}

			newline(out, indent);
			out.append('}');
		} else if (value instanceof List) {
			List<?> list = (List<?>)value;
			if (list.isEmpty()) {
				out.append("[]");
				return;
			}

			out.append('[');
			for (int i = 0; i < list.size(); i++) {
				newline(out, indent + 1);
				write(out, list.get(i), indent + 1);
				if (i < list.size() - 1) {
					out.append(',');
				}
			}

			newline(out, indent);
			out.append(']');
		} else {
			quote(out, value.toString());
		}
	}

	private static void newline(final StringBuilder out, final int indent) {
		out.append('\n');
		for (int i = 0; i < indent; i++) {
			out.append("  ");
		}
	}

	private static void quote(final StringBuilder out, final String string) {
		out.append('"');
		for (int i = 0; i < string.length(); i++) {
			char c = string.charAt(i);
			switch (c) {
				case '"': out.append("\\\""); break;
				case '\\': out.append("\\\\"); break;
				case '\n': out.append("\\n"); break;
				case '\r': out.append("\\r"); break;
				case '\t': out.append("\\t"); break;
				case '\b': out.append("\\b"); break;
				case '\f': out.append("\\f"); break;
				default:
					if (c < 0x20) {
						out.append(String.format("\\u%04x", (int)c));
					} else {
						out.append(c);
					}
			}
		}

		out.append('"');
	}

	// ---------------------------------------------------------------- reading

	private Object value() {
		if (pos >= text.length()) {
			throw error("Unexpected end");
		}

		char c = text.charAt(pos);
		switch (c) {
			case '{': return readObject();
			case '[': return readArray();
			case '"': return readString();
			case 't': literal("true"); return Boolean.TRUE;
			case 'f': literal("false"); return Boolean.FALSE;
			case 'n': literal("null"); return null;
			default: return readNumber();
		}
	}

	private Map<String, Object> readObject() {
		Map<String, Object> map = new LinkedHashMap<String, Object>();
		pos++;
		skipSpace();
		if (peek() == '}') {
			pos++;
			return map;
		}

		while (true) {
			skipSpace();
			if (peek() != '"') {
				throw error("Expected a key");
			}

			String key = readString();
			skipSpace();
			expect(':');
			skipSpace();
			map.put(key, value());
			skipSpace();
			char c = next();
			if (c == '}') {
				return map;
			}

			if (c != ',') {
				throw error("Expected , or }");
			}
		}
	}

	private List<Object> readArray() {
		List<Object> list = new ArrayList<Object>();
		pos++;
		skipSpace();
		if (peek() == ']') {
			pos++;
			return list;
		}

		while (true) {
			skipSpace();
			list.add(value());
			skipSpace();
			char c = next();
			if (c == ']') {
				return list;
			}

			if (c != ',') {
				throw error("Expected , or ]");
			}
		}
	}

	private String readString() {
		expect('"');
		StringBuilder out = new StringBuilder();
		while (true) {
			char c = next();
			if (c == '"') {
				return out.toString();
			}

			if (c != '\\') {
				out.append(c);
				continue;
			}

			char escape = next();
			switch (escape) {
				case 'n': out.append('\n'); break;
				case 'r': out.append('\r'); break;
				case 't': out.append('\t'); break;
				case 'b': out.append('\b'); break;
				case 'f': out.append('\f'); break;
				case 'u':
					if (pos + 4 > text.length()) {
						throw error("Bad escape");
					}

					out.append((char)Integer.parseInt(text.substring(pos, pos + 4), 16));
					pos += 4;
					break;
				default: out.append(escape);
			}
		}
	}

	private Double readNumber() {
		int start = pos;
		while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0) {
			pos++;
		}

		if (start == pos) {
			throw error("Unexpected character");
		}

		return Double.valueOf(text.substring(start, pos));
	}

	private void literal(final String word) {
		if (!text.startsWith(word, pos)) {
			throw error("Expected " + word);
		}

		pos += word.length();
	}

	private void skipSpace() {
		while (pos < text.length() && Character.isWhitespace(text.charAt(pos))) {
			pos++;
		}
	}

	private char peek() {
		if (pos >= text.length()) {
			throw error("Unexpected end");
		}

		return text.charAt(pos);
	}

	private char next() {
		char c = peek();
		pos++;
		return c;
	}

	private void expect(final char c) {
		if (next() != c) {
			throw error("Expected " + c);
		}
	}

	private IllegalArgumentException error(final String message) {
		return new IllegalArgumentException(message + " at character " + pos);
	}
}
