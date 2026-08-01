package dev.vibespring.template;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Objects;

/**
 * Thin wrapper around the FreeMarker engine used to render project text templates.
 *
 * <p>Templates are loaded from the classpath under {@code /templates} and are named with the
 * {@code .ftl} suffix.</p>
 */
public final class TemplateEngine {

    private final Configuration configuration;

    /**
     * Creates an engine loading templates from the classpath.
     */
    public TemplateEngine() {
        configuration = new Configuration(Configuration.VERSION_2_3_34);
        configuration.setClassLoaderForTemplateLoading(
                TemplateEngine.class.getClassLoader(), "/templates");
        configuration.setDefaultEncoding("UTF-8");
        configuration.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
        configuration.setLogTemplateExceptions(false);
    }

    /**
     * Renders a template with the given model.
     *
     * @param templateName the template name, for example {@code pom.xml.ftl}
     * @param model        the template model
     * @return the rendered text
     * @throws TemplateRenderException if the template cannot be loaded or processed
     */
    public String render(String templateName, Object model) {
        Objects.requireNonNull(templateName, "templateName must not be null");
        try {
            Template template = configuration.getTemplate(templateName);
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            throw new TemplateRenderException("failed to render template '" + templateName + "'", e);
        }
    }
}
