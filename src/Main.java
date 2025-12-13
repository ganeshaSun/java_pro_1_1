package src;

import java.lang.reflect.InvocationTargetException;

import static src.TestRunner.runTests;

public class Main {
    public static void main(String[] args) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, InstantiationException {
        runTests(TestClass.class);
    }


}