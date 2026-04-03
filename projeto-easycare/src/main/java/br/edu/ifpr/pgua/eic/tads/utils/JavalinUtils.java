package br.edu.ifpr.pgua.eic.tads.utils;

import freemarker.template.Configuration;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;
import io.javalin.rendering.template.JavalinFreemarker;
import io.javalin.util.JavalinBindException;

public class JavalinUtils {

    public static Javalin makeApp(int port) {
        try {
            return createApp().start(port);
        } catch (JavalinBindException e) {
            System.out.println("Porta " + port + " em uso. Iniciando em uma porta livre.");
            return createApp().start(0);
        }
    }

    private static Javalin createApp() {
        return Javalin.create(config -> {
            Configuration conf = new Configuration(Configuration.VERSION_2_3_34);
            conf.setClassForTemplateLoading(JavalinUtils.class, "/public");
            config.fileRenderer(new JavalinFreemarker(conf));
            config.requestLogger.http((ctx, ms) ->
                System.out.println(ctx.method() + " " + ctx.fullUrl()));
            config.staticFiles.add("public", Location.CLASSPATH);
        });
    }
}


