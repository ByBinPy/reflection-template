package generator;

import org.example.annotations.Generatable;
import org.example.annotations.GeneratableWithDepth;
import org.example.classes.AbstractExample;
import org.example.classes.Shape;
import org.example.generator.Generator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeneratorTest {

    private Generator generator;

    @BeforeEach
    void initGenerator() {
        generator = new Generator();
    }

    @Test
    void testGeneratePrimitiveInt() {
        var result = generator.generateValueOfType(int.class);
        assertEquals(Integer.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperInt() {
        var result = generator.generateValueOfType(Integer.class);
        assertEquals(Integer.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveBoolean() {
        var result = generator.generateValueOfType(boolean.class);
        assertEquals(Boolean.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperBoolean() {
        var result = generator.generateValueOfType(Boolean.class);
        assertEquals(Boolean.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveChar() {
        var result = generator.generateValueOfType(char.class);
        assertEquals(Character.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperChar() {
        var result = generator.generateValueOfType(Character.class);
        assertEquals(Character.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveByte() {
        var result = generator.generateValueOfType(byte.class);
        assertEquals(Byte.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperByte() {
        var result = generator.generateValueOfType(Byte.class);
        assertEquals(Byte.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveShort() {
        var result = generator.generateValueOfType(short.class);
        assertEquals(Short.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperShort() {
        var result = generator.generateValueOfType(Short.class);
        assertEquals(Short.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveLong() {
        var result = generator.generateValueOfType(long.class);
        assertEquals(Long.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperLong() {
        var result = generator.generateValueOfType(Long.class);
        assertEquals(Long.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveFloat() {
        var result = generator.generateValueOfType(float.class);
        assertEquals(Float.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperFloat() {
        var result = generator.generateValueOfType(Float.class);
        assertEquals(Float.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveDouble() {
        var result = generator.generateValueOfType(double.class);
        assertEquals(Double.class, result.getClass());
    }

    @Test
    void testGeneratePrimitiveWrapperDouble() {
        var result = generator.generateValueOfType(Double.class);
        assertEquals(Double.class, result.getClass());
    }

    @Test
    void testGenerateStringFromType() {
        var result = generator.generateValueOfType(String.class);
        assertEquals(String.class, result.getClass());
        assertTrue(((String) result).length() < 255);
    }

    @Test
    void testGenerateStringFromField() throws NoSuchFieldException {
        var testStrField = InnerClassFotTests.class.getField("stringField");
        var result = generator.generateValueOfField(testStrField);
        assertEquals(String.class, result.getClass());
        assertEquals(67, ((String) result).length());
    }

    @Test
    void testGenerateInterface() {
        var result = generator.generateValueOfType(Shape.class);

        assertInstanceOf(Shape.class, result);
    }


    @Generatable
    private static class InnerClassFotTests extends AbstractExample implements Shape {
        @GeneratableWithDepth(generationDepth = 67)
        public String stringField;

        @Override
        public double getArea() {
            return 0;
        }

        @Override
        public double getPerimeter() {
            return 0;
        }

        @Override
        protected void print() {

        }
    }

}
