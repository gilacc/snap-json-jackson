/*
 * src/main/java/io/github/gilacc/snap/deserialization/json/jackson/JacksonJsonDeserializer.java - Deserializer impl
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


package io.github.gilacc.snap.deserialization.json.jackson;

import io.github.gilacc.snap.SimpleSnapshot;
import io.github.gilacc.snap.Snapshot;
import io.github.gilacc.snap.deserialization.Deserializer;
import io.github.gilacc.snap.node.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.POJONode;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>Jackson JSON deserializer implementation. It converts Jackson object nodes to Snap snapshots.</p>
 */
public final class JacksonJsonDeserializer implements Deserializer<JsonNode> {

    private final ObjectMapper mapper;

    public JacksonJsonDeserializer(final ObjectMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public Snapshot restore(final JsonNode source) {
        if (source.isPojo()) {
            return this.restore(this.pojoAsObjectNode((POJONode) source));
        }
        return new SimpleSnapshot(this.collectJsonAsNodeMap(source));
    }

    private Map<String, Node> collectJsonAsNodeMap(final JsonNode source) {
        if (!source.isObject()) {
            throw new IllegalArgumentException(
                String.format(
                    "expected an OBJECT node, received a node of type %s with value: %s",
                    source.getNodeType(),
                    source
                )
            );
        }
        return source.propertyStream()
            .map(entry -> Map.entry(entry.getKey(), this.restoreNode(entry.getValue())))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Node restoreNode(final JsonNode node) {
        return switch (node.getNodeType()) {
            case ARRAY -> this.restoreArrayNode(node.asArray());
            case OBJECT -> this.restoreObjectNode(node);
            case POJO -> this.restoreObjectNode(this.pojoAsObjectNode((POJONode) node));
            case BOOLEAN -> new BooleanNode(node.asBoolean());
            case BINARY, STRING -> new StringNode(node.asString());
            case NUMBER -> new NumberNode(node.asDecimal());
            case NULL, MISSING -> new NilNode();
        };
    }

    private Node restoreArrayNode(final ArrayNode array) {
        return new ListNode(
            array.valueStream()
                .map(this::restoreNode)
                .toList()
        );
    }

    private Node restoreObjectNode(final JsonNode object) {
        return new MapNode(this.collectJsonAsNodeMap(object));
    }

    private JsonNode pojoAsObjectNode(final POJONode pojoNode) {
        return this.mapper.valueToTree(pojoNode.getPojo());
    }

}
