package ro.rentalplatform.notification.service;

import java.util.Map;

/** Randează șabloanele HTML de email în limba română. */
public interface EmailTemplateRenderer {

    String render(String template, Map<String, Object> model);
}
