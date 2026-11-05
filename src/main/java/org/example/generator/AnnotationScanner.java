package org.example.generator;

import org.example.exceptions.GenerationException;

import java.io.File;
import java.io.IOException;
import java.lang.annotation.Annotation;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static java.util.Objects.isNull;

public class AnnotationScanner {
    private static final String BASE_DIR = "org.example.classes";

    private AnnotationScanner() {}

    public static List<Class<?>> findAnnotated(Class<? extends Annotation> annotation) {
        try {
            return scanPackage().stream().filter(clazz -> clazz.isAnnotationPresent(annotation)).toList();
        } catch (IOException | URISyntaxException e) {
            throw new GenerationException("Error scan base classes dir with message %s".formatted(e.getMessage()));
        }
    }

    private static List<Class<?>> scanPackage() throws IOException, URISyntaxException {
        List<Class<?>> classes = new ArrayList<>();
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        String scanDirPath = BASE_DIR.replace('.', '/');

        for (URL url : Collections.list(classLoader.getResources(scanDirPath))) {
            classes.addAll(scanDir(new File(url.toURI()), BASE_DIR));
        }

        return classes;
    }

    private static List<Class<?>> scanDir(File dir, String pkg) {
        File[] files = dir.listFiles();
        List<Class<?>> resultClasses = new ArrayList<>();
        if (isNull(files)) {
            return List.of();
        }

        for (File f : files) {
            if (f.isDirectory()) {
                resultClasses.addAll(scanDir(f, pkg + "." + f.getName()));
            } else if (f.getName().endsWith(".class")) {
                String name = pkg + "." + f.getName().replace(".class", "");
                try {
                    resultClasses.add(Class.forName(name, false, Thread.currentThread().getContextClassLoader()));
                } catch (Exception ignored) {
                    // empty for ignore
                }
            }
        }

        return resultClasses;
    }
}
