package mx.london18.cctv.adapters.out.notification.engine;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.MapAccessor;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;
import mx.london18.cctv.application.notification.model.Notification;

@Component
@Slf4j
public class SpelNotificationTemplateEngine implements NotificationTemplateEngine {

    private final ExpressionParser parser = new SpelExpressionParser();
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("\\{\\{\\s*(.*?)\\s*\\}\\}");

    @Override
    public Object render(Notification notification, Object template) {

        if (template == null) {
            return null;
        }

        StandardEvaluationContext context = createContext(notification);

        return renderValue(template, context);
    }

    @Override
    public <T> T evaluate(Notification notification, Object expression, Class<T> targetType) {

        if (expression == null) {
            return null;
        }

        if (!(expression instanceof String spel)) {
            return targetType.cast(expression);
        }

        StandardEvaluationContext context = createContext(notification);

        return parser.parseExpression(spel).getValue(context, targetType);

    }

    private StandardEvaluationContext createContext(Notification notification) {
        StandardEvaluationContext context = new StandardEvaluationContext(notification);

        context.addPropertyAccessor(new MapAccessor(false));

        return context;
    }

    private Object renderValue(Object value, StandardEvaluationContext context) {

        if (value instanceof Map<?, ?> map) {
            Map<String, Object> rendered = new LinkedHashMap<>();
            map.forEach((key, object) -> rendered.put(String.valueOf(key),
                    renderValue(object, context)));
            return rendered;
        }

        if (value instanceof List<?> list) {
            return list.stream().map(item -> renderValue(item, context)).toList();
        }

        if (value instanceof String expression) {
            return parser.parseExpression(expression).getValue(context);

        }

        return value;

    }

    @Override
    public Object interpolate(Notification notification, String template) {

        if (template == null) {
            return null;
        }

        StandardEvaluationContext context = createContext(notification);

        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);

        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String expression = matcher.group(1);
            Object value = parser.parseExpression(expression).getValue(context);
            matcher.appendReplacement(result,
                    Matcher.quoteReplacement(value == null ? "" : value.toString()));
        }
        matcher.appendTail(result);

        return result.toString();

    }

}
