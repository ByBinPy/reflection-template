package org.example.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface GeneratableWithDepth {
    // TODO: запретить использовать с примением на тип
    // TODO: отправить с тестами и правкой сверху
    int generationDepth() default 1;
}
