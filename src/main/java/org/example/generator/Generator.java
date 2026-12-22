package org.example.generator;

import org.example.annotations.Generatable;
import org.example.annotations.GeneratableWithDepth;
import org.example.exceptions.GenerationException;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import static java.lang.reflect.Modifier.isAbstract;
import static java.lang.reflect.Modifier.isPublic;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;
import static java.util.Optional.ofNullable;

public class Generator {

    private static final int INIT_SEED = 37;
    private static final int DEFAULT_GENERATION_DEPTH = 1;
    private static final int MAX_RANDOM_STR_LEN = 255;
    private static final String STRING_SIGNATURE = "";
    private static final List<?> LIST_SIGNATURE = List.of();
    private static final Map<?, ?> MAP_SIGNATURE = Map.of();
    private static final Boolean BOOLEAN_WRAP_SIGNATURE = false;
    private static final Character CHAR_WRAP_SIGNATURE = 1;
    private static final Byte BYTE_WRAP_SIGNATURE = 1;
    private static final Short SHORT_WRAP_SIGNATURE = 1;
    private static final Integer INTEGER_WRAP_SIGNATURE = 1;
    private static final Long LONG_WRAP_SIGNATURE = 1L;
    private static final Float FLOAT_WRAP_SIGNATURE = 1.0f;
    private static final Double DOUBLE_WRAP_SIGNATURE = 1.0;
    private static final int INIT_DEPTH = 1;

    private final Random randPrimitiveGenerator = new Random(INIT_SEED);

    public Object generateValueOfType(Class<?> clazz) {
        try {
            if (clazz.isInstance(STRING_SIGNATURE)) {
                return generateStringValue();
            }
            if (clazz.isArray()) {
                return generateArrayValues(clazz);
            }
            if (clazz.isInstance(LIST_SIGNATURE)) {
                throw new GenerationException("Cannot generate list from stack, because cannot find element type");
            }
            if (clazz.isInstance(MAP_SIGNATURE)) {
                throw new GenerationException("Cannot generate map from stack, because cannot find element type");
            }
            var commonGenerations = generateCommonValues(clazz);
            if (commonGenerations.isPresent()) {
                return commonGenerations.get();
            }
        } catch (GenerationException e) {
            throw e;
        } catch (Exception e) {
            throw new GenerationException("Unexpected error for generation with message: %s".formatted(e.getMessage()));
        }
        return new Object();
    }

    private Object generateStringValue() {
        return generateStringValue(randPrimitiveGenerator.nextInt() % MAX_RANDOM_STR_LEN);
    }

    private Object generateStringValue(int strLen) {
        StringBuilder randomStringBuilder = new StringBuilder();
        for (int i = 0; i < strLen; i++) {
            randomStringBuilder.append(generatePrimitiveValue(char.class));
        }

        return randomStringBuilder.toString();
    }

    private <T> Optional<Object> generatePrimitiveWrapperValue(Class<T> clazz) {
        return ofNullable(generateWrapper(clazz, boolean.class, BOOLEAN_WRAP_SIGNATURE))
                .or(() -> ofNullable(generateWrapper(clazz, char.class, CHAR_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, byte.class, BYTE_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, short.class, SHORT_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, int.class, INTEGER_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, long.class, LONG_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, float.class, FLOAT_WRAP_SIGNATURE)))
                .or(() -> ofNullable(generateWrapper(clazz, double.class, DOUBLE_WRAP_SIGNATURE)));
    }

    private Object generatePrimitiveValue(Class<?> primitiveClazz) {
        return switch (primitiveClazz.getName()) {
            case "boolean" -> randPrimitiveGenerator.nextBoolean();
            case "char" -> (char) (randPrimitiveGenerator.nextInt(256) - 1);
            case "byte" -> (byte) randPrimitiveGenerator.nextInt();
            case "short" -> (short) randPrimitiveGenerator.nextInt();
            case "int" -> randPrimitiveGenerator.nextInt();
            case "long" -> randPrimitiveGenerator.nextLong();
            case "float" -> randPrimitiveGenerator.nextFloat();
            case "double" -> randPrimitiveGenerator.nextDouble();
            case "void" -> throw new GenerationException("Cannot generate instance of void type");
            default -> throw new GenerationException("Unknown generation primitive");
        };
    }


    private Object generateEnumValue(Class<?> enumClazz) {
        Object[] enumTypes = enumClazz.getEnumConstants();
        return enumTypes[randPrimitiveGenerator.nextInt(enumTypes.length) % enumTypes.length];
    }

    public Object generateValueOfField(Field field) {
        Class<?> fieldType = field.getType();
        GeneratableWithDepth generationMetaInfo = field.getAnnotation(GeneratableWithDepth.class);
        int generationDepth = isNull(generationMetaInfo) ? DEFAULT_GENERATION_DEPTH : generationMetaInfo.generationDepth();
        try {
            if (fieldType.isArray()) {
                return generateArrayValues(fieldType, generationDepth);
            }
            if (fieldType.isInstance(LIST_SIGNATURE)) {
                return generateListValues(field.getGenericType().getClass(), generationDepth);
            }
            if (fieldType.isInstance(STRING_SIGNATURE)) {
                return generateStringValue(generationDepth);
            }
            if (fieldType.isInstance(MAP_SIGNATURE)) {
                Type[] mapTypes = ((ParameterizedType) field.getGenericType()).getActualTypeArguments();
                var keyType = Class.forName(mapTypes[0].getTypeName());
                var valueType = Class.forName(mapTypes[1].getTypeName());
                return generateMapValues(keyType, valueType, generationDepth);
            }
            var commonGenerations = generateCommonValues(fieldType);
            if (commonGenerations.isPresent()) {
                return commonGenerations.get();
            }
            return generateValueOfType(fieldType);
        } catch (GenerationException e) {
            throw e;
        } catch (Exception e) {
            throw new GenerationException("Unexpected error for generation with message: %s".formatted(e.getMessage()));
        }
    }

    private Object generateClassValue(Class<?> classClazz) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        List<Constructor<?>> classConstructors = Arrays.stream(classClazz.getConstructors())
                                                       .filter(constructor -> isPublic(constructor.getModifiers()))
                                                       .toList();
        if (classConstructors.isEmpty()) {
            throw new GenerationException("Cannot generate class value for class without public constructors");
        }
        List<Field> recursiveRefs = Arrays.stream(classClazz.getDeclaredFields())
                                          .filter(field -> field.getType().isAssignableFrom(classClazz))
                                          .toList();
        if (!recursiveRefs.stream().allMatch(field -> nonNull(field.getAnnotation(Generatable.class)))) {
            throw new GenerationException("Cannot generate class value with fields without @Generatable annotation");
        }


        Map<String, Object> generatedFields = Arrays.stream(classClazz.getDeclaredFields())
                                                    .filter(field -> !recursiveRefs.contains(field))
                                                    .map(field -> Map.entry(field.getName(), generateValueOfField(field)))
                                                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Field recursiveField : recursiveRefs) {
            GeneratableWithDepth generationMetaInfo = recursiveField.getAnnotation(GeneratableWithDepth.class);
            Object recursiveVal = generateRecursiveField(recursiveField.getType(), generationMetaInfo.generationDepth(), INIT_DEPTH);
            generatedFields.put(recursiveField.getName(), recursiveVal);

        }

        Constructor<?> constructor = classConstructors.get(randPrimitiveGenerator.nextInt(classConstructors.size()));
        Object[] listParameters = Arrays.stream(constructor.getParameters())
                                        .map(parameter -> generatedFields.containsKey(parameter.getName()) ?
                                                generatedFields.get(parameter.getName()) :
                                                generateValueOfType(parameter.getType()))
                                        .toArray();
        return constructor.newInstance(listParameters);
    }

    // TODO: проблема при использовании системного стека
    // TODO: проблема при рекурсивности с шагом между зависимостями > 1
    private Object generateRecursiveField(Class<?> recursiveFieldClazz,
                                          int generationDepth,
                                          int currentDepth) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        List<Constructor<?>> classConstructors = Arrays.stream(recursiveFieldClazz.getConstructors())
                                                       .filter(constructor -> isPublic(constructor.getModifiers()))
                                                       .toList();

        List<Field> recursiveRefs = Arrays.stream(recursiveFieldClazz.getDeclaredFields())
                                          .filter(field -> field.getType().isAssignableFrom(recursiveFieldClazz))
                                          .toList();
        if (classConstructors.isEmpty()) {
            throw new GenerationException("Cannot generate class value for class without public constructors");
        }

        Map<String, Object> generatedFields = Arrays.stream(recursiveFieldClazz.getDeclaredFields())
                                                    .filter(field -> !recursiveRefs.contains(field))
                                                    .map(field -> Map.entry(field.getName(), generateValueOfField(field)))
                                                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        for (Field recursiveField : recursiveRefs) {
            Object recursiveVal = currentDepth < generationDepth ?
                    generateRecursiveField(recursiveField.getType(), generationDepth, currentDepth + 1) :
                    null;
            generatedFields.put(recursiveField.getName(), recursiveVal);

        }
        Constructor<?> constructor = classConstructors.get(randPrimitiveGenerator.nextInt(classConstructors.size()));
        Object[] listParameters = Arrays.stream(constructor.getParameters())
                                        .map(parameter -> generatedFields.containsKey(parameter.getName()) ?
                                                generatedFields.get(parameter.getName()) :
                                                generateValueOfType(parameter.getType()))
                                        .toArray();
        return constructor.newInstance(listParameters);
    }

    private Object generateInterfaceImplementor(Class<?> interfaceClazz,
                                                List<Class<?>> annotatedClasses) throws InvocationTargetException, InstantiationException,
            IllegalAccessException {
        List<Class<?>> implementors = annotatedClasses.stream()
                .filter(interfaceClazz::isAssignableFrom)
                .filter(clazz -> !clazz.isInterface())
                .filter(clazz -> !isAbstract(clazz.getModifiers()))
                .toList();
        if (implementors.isEmpty()) {
            throw new GenerationException("Cannot generate interface %s without implementors in base dir".formatted(interfaceClazz));
        }

        return generateClassValue(implementors.get(randPrimitiveGenerator.nextInt(implementors.size())));
    }

    private Object generateAbstractClass(Class<?> abstractClassClazz,
                                         List<Class<?>> annotatedClasses) throws InvocationTargetException, InstantiationException,
            IllegalAccessException {
        List<Class<?>> extenders = annotatedClasses.stream()
                                                   .filter(clazz -> nonNull(clazz.getSuperclass()))
                                                   .filter(clazz -> clazz.getSuperclass().equals(abstractClassClazz)
                                                           && !isAbstract(clazz.getModifiers()))
                                                   .toList();
        if (extenders.isEmpty()) {
            throw new GenerationException("Cannot generate abstract class %s without extenders in base dir".formatted(abstractClassClazz));
        }

        return generateClassValue(extenders.get(randPrimitiveGenerator.nextInt(extenders.size())));
    }

    private Object generateArrayValues(Class<?> arrayClazz) {
        GeneratableWithDepth generationMetaInfo = arrayClazz.getAnnotation(GeneratableWithDepth.class);
        int generationDepth = isNull(generationMetaInfo) ? DEFAULT_GENERATION_DEPTH : generationMetaInfo.generationDepth();
        return generateArrayValues(arrayClazz.componentType(), generationDepth);
    }

    private Object[] generateArrayValues(Class<?> componentType, int generationDepth) {
        Object[] arrayValues = new Object[generationDepth];
        for (int i = 0; i < generationDepth; i++) {
            arrayValues[i] = generateValueOfType(componentType);
        }

        return arrayValues;
    }

    private Object generateMapValues(Class<?> keyClazz,
                                     Class<?> valClazz,
                                     int generationDepth) {
        Map<Object, Object> randomMap = new HashMap<>();
        for (int i = 0; i < generationDepth; i++) {
            randomMap.put(generateValueOfType(keyClazz), generateValueOfType(valClazz));
        }

        return Map.copyOf(randomMap);
    }


    private Object generateListValues(Class<?> listValClazz,
                                      int generationDepth) {
        return Arrays.stream(generateArrayValues(listValClazz, generationDepth)).toList();
    }

    private Optional<?> generateCommonValues(Class<?> clazz) throws InvocationTargetException, InstantiationException, IllegalAccessException {
        if (clazz.isPrimitive()) {
            return Optional.of(generatePrimitiveValue(clazz));
        }
        if (clazz.isEnum()) {
            return Optional.of(generateEnumValue(clazz));
        }
        if (clazz.isInterface()) {
            List<Class<?>> annotatedClasses = AnnotationScanner.findAnnotated(Generatable.class);
            return Optional.of(generateInterfaceImplementor(clazz, annotatedClasses));
        }
        if (isAbstract(clazz.getModifiers())) {
            List<Class<?>> annotatedClasses = AnnotationScanner.findAnnotated(Generatable.class);
            return Optional.of(generateAbstractClass(clazz, annotatedClasses));
        }
        var wrapperInstanceOpt = generatePrimitiveWrapperValue(clazz);
        if (wrapperInstanceOpt.isPresent()) {
            return wrapperInstanceOpt;
        }
        if (clazz.getConstructors().length > 0) {
            return Optional.of(generateClassValue(clazz));
        }
        return Optional.empty();
    }

    private <T> Object generateWrapper(Class<?> wrapperClazz, Class<?> primitiveClazz, T signature) {
        if (wrapperClazz.isInstance(signature)) {
            return generatePrimitiveValue(primitiveClazz);
        }
        return null;
    }
}
