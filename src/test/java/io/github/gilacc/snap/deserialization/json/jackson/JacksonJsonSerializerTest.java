package io.github.gilacc.snap.deserialization.json.jackson;

import io.github.gilacc.snap.SimpleSnapshot;
import io.github.gilacc.snap.Snapshot;
import io.github.gilacc.snap.node.*;
import io.github.gilacc.snap.serialization.Serializer;
import io.github.gilacc.snap.serialization.json.jackson.JacksonJsonSerializer;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.*;

class JacksonJsonSerializerTest {

    // {
    //     "name": "Antonio",
    //     "age": 25,
    //     "isContributor": false,
    //     "location": {
    //         "latitude": 6.7,
    //         "longitude": 7.6
    //     },
    //     "projects": ["snap", "finitegenerator"],
    // }
    final Snapshot snapshot = new SimpleSnapshot(
        Map.ofEntries(
            Map.entry("name", new StringNode("Antonio")),
            Map.entry("age", new NumberNode(25)),
            Map.entry("isContributor", new BooleanNode(false)),
            Map.entry("location", new MapNode(Map.ofEntries(
                Map.entry("latitude", new NumberNode("6.7")),
                Map.entry("longitude", new NumberNode("7.6"))
            ))),
            Map.entry("projects", new ListNode(
                new StringNode("snap"),
                new StringNode("finitegenerator")
            ))
        )
    );

    final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void itCorrectlySerializesSnapshots() {
        final ObjectNode expected = this.objectMapper.createObjectNode()
            .put("name", "Antonio")
            .put("age", 25)
            .put("isContributor", false)
            .set("location", this.objectMapper.createObjectNode()
                .put("latitude", new BigDecimal("6.7"))
                .put("longitude", new BigDecimal("7.6"))
            )
            .set("projects", this.objectMapper.createArrayNode().add("snap").add("finitegenerator"));
        final Serializer<JsonNode> serializer = new JacksonJsonSerializer(this.objectMapper);
        assertThat(
            serializer.serializeMap(snapshot.nodes()).properties(),
            everyItem(is(in(expected.asObject().properties())))
        );
    }

}
