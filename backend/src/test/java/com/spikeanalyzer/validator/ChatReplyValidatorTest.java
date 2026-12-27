package com.spikeanalyzer.validator;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.spikeanalyzer.service.ApiAnalysisTools;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.annotation.Tool;

class ChatReplyValidatorTest {

    private final ChatReplyValidator validator = new ChatReplyValidator();

    @Test
    void exposesInternalDetails_Test() {
        assertTrue(validator.exposesInternalDetails("I need to call the `getAllServiceNames` function."));
        assertTrue(validator.exposesInternalDetails("{\"name\":\"anything\",\"parameters\":{}}"));
        assertTrue(validator.exposesInternalDetails("This does not need a function call."));

        for (Method method : ApiAnalysisTools.class.getDeclaredMethods()) {
            if (method.isAnnotationPresent(Tool.class)) {
                assertTrue(validator.exposesInternalDetails(method.getName()), method.getName());
            }
        }

        assertFalse(validator.exposesInternalDetails("3 APIs are spiking in sdpco-cust-order-est-svc-v2."));
        assertFalse(validator.exposesInternalDetails("retrieveStoreLocations received 151 calls."));
    }
}
