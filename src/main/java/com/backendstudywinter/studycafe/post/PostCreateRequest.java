package com.backendstudywinter.studycafe.post;

import io.swagger.v3.oas.annotations.media.Schema;
import tools.jackson.core.JsonParser;
import tools.jackson.core.JsonToken;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.annotation.JsonDeserialize;

public record PostCreateRequest(
        @Schema(description = "앞뒤 공백을 제외하고 화면에서 보이는 글자 기준 2~100자",
                example = "2주차 과제", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonDeserialize(using = TextDeserializer.class) String title,
        @Schema(description = "앞뒤 공백을 제외하고 화면에서 보이는 글자 기준 1~10,000자",
                example = "API 명세와 구현을 정리했습니다.", requiredMode = Schema.RequiredMode.REQUIRED)
        @JsonDeserialize(using = TextDeserializer.class) String content
) {
    public static class TextDeserializer extends ValueDeserializer<String> {
        @Override
        public String deserialize(JsonParser parser, DeserializationContext context) {
            if (!parser.hasToken(JsonToken.VALUE_STRING)) {
                return context.reportInputMismatch(String.class, "Expected a JSON string");
            }
            return parser.getString();
        }
    }
}
