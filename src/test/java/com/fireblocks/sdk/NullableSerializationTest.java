package com.fireblocks.sdk;

import static org.junit.Assert.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.Test;
import org.openapitools.jackson.nullable.JsonNullable;

public class NullableSerializationTest {

    private final ObjectMapper mapper = new ApiClient().getObjectMapper();

    @Test
    public void unsetNullableFieldIsOmitted() throws Exception {
        assertEquals("{}", mapper.writeValueAsString(new NullableModel()));
    }

    @Test
    public void nullableFieldSetToNullIsSentAsNull() throws Exception {
        assertEquals("{\"name\":null}", mapper.writeValueAsString(new NullableModel().name(null)));
    }

    @Test
    public void nullableFieldWithValueIsSentAsValue() throws Exception {
        assertEquals("{\"name\":\"x\"}", mapper.writeValueAsString(new NullableModel().name("x")));
    }

    @Test
    public void explicitNullAndAbsentAreDistinguishedOnRead() throws Exception {
        NullableModel explicitNull = mapper.readValue("{\"name\":null}", NullableModel.class);
        assertNull(explicitNull.getName());
        assertTrue(explicitNull.getName_JsonNullable().isPresent());

        NullableModel absent = mapper.readValue("{}", NullableModel.class);
        assertNull(absent.getName());
        assertFalse(absent.getName_JsonNullable().isPresent());

        NullableModel value = mapper.readValue("{\"name\":\"x\"}", NullableModel.class);
        assertEquals("x", value.getName());
    }

    /**
     * Mirrors a generated model with one nullable field, so that spec changes can't break this
     * test.
     */
    static class NullableModel {
        private JsonNullable<String> name = JsonNullable.undefined();

        NullableModel name(String name) {
            this.name = JsonNullable.of(name);
            return this;
        }

        @JsonIgnore
        public String getName() {
            return name.orElse(null);
        }

        @JsonProperty(value = "name", required = false)
        @JsonInclude(value = JsonInclude.Include.USE_DEFAULTS)
        public JsonNullable<String> getName_JsonNullable() {
            return name;
        }

        @JsonProperty("name")
        public void setName_JsonNullable(JsonNullable<String> name) {
            this.name = name;
        }
    }
}
