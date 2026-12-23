package com.akaene.stpa.scs.parser.sysmlv2;

import com.akaene.stpa.scs.parser.sysmlv2.model.SysMLV2Element;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ValueDeserializer;
import tools.jackson.databind.deser.DeserializationProblemHandler;
import tools.jackson.databind.jsontype.TypeIdResolver;

/**
 * Handles deserialization problems in SysML v2 JSON artifacts.
 * <p>
 * Unknown SysML v2 element types are mapped to {@link SysMLV2Element}.
 * Unknown properties are stored in the 'additionalProperties' field of the {@link SysMLV2Element}.
 */
class SysMLV2DeserializationProblemHandler extends DeserializationProblemHandler {

    private static final Logger LOG = LoggerFactory.getLogger(SysMLV2DeserializationProblemHandler.class);

    @Override
    public boolean handleUnknownProperty(
            DeserializationContext ctxt,
            JsonParser p,
            ValueDeserializer<?> deserializer,
            Object beanOrClass,
            String propertyName
    ) {
        if (beanOrClass instanceof SysMLV2Element element) {
            Object value = p.readValueAs(Object.class);
            element.add(propertyName, value);
            if (!element.getClass().equals(SysMLV2Element.class)) {
                LOG.warn(
                        "Unrecognized property '{}' encountered for SysML v2 element type '{}' (id: '{}')." +
                                " Storing values of the property in 'additionalProperties'." +
                                " Consider extending class {} with the property to handle this property.",
                        propertyName, element.getElementType(), element.getId(), element.getClass().getName()
                );
            }
            return true;
        }
        return false;
    }

    @Override
    public JavaType handleUnknownTypeId(
            DeserializationContext ctxt,
            JavaType baseType,
            String subTypeId,
            TypeIdResolver idResolver,
            String failureMsg
    ) {
        if (baseType != null && baseType.hasRawClass(SysMLV2Element.class)) {
            LOG.debug(
                    "Unrecognized SysML v2 element type '{}'. Falling back to {}.",
                    subTypeId, SysMLV2Element.class.getSimpleName()
            );
            return ctxt.getTypeFactory().constructType(SysMLV2Element.class);
        }
        return null;
    }

    @Override
    public JavaType handleMissingTypeId(
            DeserializationContext ctxt,
            JavaType baseType,
            TypeIdResolver idResolver,
            String failureMsg
    ) {
        if (baseType != null && baseType.hasRawClass(SysMLV2Element.class)) {
            LOG.warn(
                    "Missing SysML v2 element type id. Falling back to {}.",
                    SysMLV2Element.class.getSimpleName()
            );
            return ctxt.getTypeFactory().constructType(SysMLV2Element.class);
        }
        return null;
    }
}
