package org.example;


import org.example.annotations.GeneratableWithDepth;
import org.example.classes.AbstractExample;
import org.example.generator.Generator;

import java.util.Map;

public class GenerateExample {

    @GeneratableWithDepth(generationDepth = 4)
    private static final Map<String, Object> types = Map.of();

    public static void main(String[] args) {
        var gen = new Generator();
        try {
            var generated = gen.generateValueOfType(AbstractExample.class);
            System.out.println(generated);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}