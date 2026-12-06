package ro.rentalplatform.notification.service;

import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;
import java.util.Map;

@Component
public class ThymeleafEmailTemplateRenderer implements EmailTemplateRenderer {

    private static final Locale ROMANIAN = Locale.forLanguageTag("ro");

    private final TemplateEngine templateEngine;

    public ThymeleafEmailTemplateRenderer(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    @Override
    public String render(String template, Map<String, Object> model) {
        Context context = new Context(ROMANIAN);
        if (model != null) {
            model.forEach(context::setVariable);
        }
        return templateEngine.process(template, context);
    }
}
