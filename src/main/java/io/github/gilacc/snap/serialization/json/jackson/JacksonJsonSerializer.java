/*
 * src/main/java/io/github/gilacc/snap/serialization/json/jackson/JacksonJsonSerializer.java - Serializer impl
 * Copyright (C) 2026 Antonio Gil
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package io.github.gilacc.snap.serialization.json.jackson;

import io.github.gilacc.snap.node.Node;
import io.github.gilacc.snap.serialization.Serializer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.*;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

/**
 * <p>Jackson JSON serializer implementation. It converts Snap nodes to Jackson {@code JsonNode}s.</p>
 */
public final class JacksonJsonSerializer implements Serializer<JsonNode> {

    private final ObjectMapper objectMapper;

    /**
     * Constructs a serializer with the given object mapper to serialize structures (arrays and lists).
     *
     * @param objectMapper the Jackson {@code ObjectMapper} to serialize structure values
     */
    public JacksonJsonSerializer(final ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public JsonNode serializeNumber(final Number number) {
        final int intValue = number.intValue();
        if (number.doubleValue() == intValue) {
            return new IntNode(intValue);
        }
        return this.serializeDecimal(number);
    }

    private JsonNode serializeDecimal(final Number number) {
        final String representation = new DecimalFormat(
            "#.##################",
            new DecimalFormatSymbols(Locale.ENGLISH)
        ).format(number);
        return new DecimalNode(new BigDecimal(representation));
    }

    @Override
    public JsonNode serializeBoolean(final boolean bool) {
        return BooleanNode.valueOf(bool);
    }

    @Override
    public JsonNode serializeString(final String string) {
        return new StringNode(string);
    }

    @Override
    public JsonNode serializeList(final List<Node> list) {
        final ArrayNode arrayNode = this.objectMapper.createArrayNode();
        list.stream()
            .map(node -> node.serialize(this))
            .forEach(arrayNode::add);
        return arrayNode;
    }

    @Override
    public JsonNode serializeMap(final Map<String, Node> map) {
        final ObjectNode objectNode = this.objectMapper.createObjectNode();
        map.entrySet().stream()
            .map(entry -> Map.entry(entry.getKey(), entry.getValue()))
            .forEach(entry -> objectNode.putIfAbsent(entry.getKey(), entry.getValue().serialize(this)));
        return objectNode;
    }

    @Override
    public JsonNode serializeNil() {
        return NullNode.getInstance();
    }

}
