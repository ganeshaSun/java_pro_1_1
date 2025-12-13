package src;

import src.errors.BadTestClassError;
import src.errors.TestAssertionsError;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestRunner {
    public static Map<TestResult, List<Test>> runTests(Class<?> c) throws InvocationTargetException, IllegalAccessException, NoSuchMethodException, InstantiationException {
        Map<TestResult, List<Test>> result = new HashMap<TestResult, List<Test>>();
        Map<Integer, List<Method>> testList = new HashMap<Integer, List<Method>>();
        Object testInstance;


        Method[] testMethods = Arrays.stream(c.getDeclaredMethods())
                                     .filter(m -> m.isAnnotationPresent(src.annotations.Test.class))
                                     .toArray(Method[]::new);

        for (Method m : testMethods) {
            if (m.isAnnotationPresent(src.annotations.Order.class)) {
                testList.computeIfAbsent(m.getAnnotation(src.annotations.Order.class).value(),
                                         k -> new ArrayList<>()).add(m);
            } else {
                testList.computeIfAbsent(m.getAnnotation(src.annotations.Test.class).priority(),
                                         k -> new ArrayList<>()).add(m);
            }
        }
        for (List<Method> methods : testList.values()) {
            methods.sort(new CustomMethodComparator());
        }
        runBeforeSuiteMethods(c);

        try {
            testInstance = c.getDeclaredConstructor().newInstance();

            for (int i = 10; i >= 0; i--) {
                try {
                    List<Method> methods = testList.get(i);
                    for (Method m : methods) {
                        src.annotations.Test annotationTest = m.getAnnotation(src.annotations.Test.class);
                        String testName = annotationTest.value().isEmpty() ? m.getName() : annotationTest.value();
                        Test runTest = new Test();
                        runTest.setTestName(testName);
                        if (!m.isAnnotationPresent(src.annotations.Disabled.class)) {
                            try {
                                runBeforeEachMethods(c);
                                m.invoke(testInstance);
                                runTest.setTestResult(TestResult.SUCCESS);
                                result.computeIfAbsent(TestResult.SUCCESS, k -> new ArrayList<>()).add(runTest);
                            } catch (Exception e) {
                                if (e.getCause().getClass().getName().equals(TestAssertionsError.class.getName())) {
                                    runTest.setTestResult(TestResult.FAILED);
                                    runTest.setException(e.getCause().toString());
                                    result.computeIfAbsent(TestResult.FAILED, k -> new ArrayList<>()).add(runTest);
                                } else {
                                    runTest.setTestResult(TestResult.ERROR);
                                    runTest.setException(e.getCause().toString());
                                    result.computeIfAbsent(TestResult.ERROR, k -> new ArrayList<>()).add(runTest);
                                }

                            } finally {
                                runAfterEachMethods(c);
                            }
                        } else {
                            runTest.setTestResult(TestResult.SKIPPED);
                            result.computeIfAbsent(TestResult.SKIPPED, k -> new ArrayList<>()).add(runTest);
                        }
                    }
                } catch (Exception e) {
                }
            }
            runAfterSuiteMethods(c);
            return result;
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            throw new BadTestClassError(String.format("Невозможно создать объект класса %s", c.getName()));
        }
    }

    static class CustomMethodComparator implements Comparator<Method> {
        @Override
        public int compare(Method m1, Method m2) {
            String value1 = m1.getAnnotation(src.annotations.Test.class).value().isEmpty() ? m1.getName() :
                    m1.getAnnotation(src.annotations.Test.class).value();
            String value2 = m2.getAnnotation(src.annotations.Test.class).value().isEmpty() ? m2.getName() :
                    m2.getAnnotation(src.annotations.Test.class).value();

            return value1.compareTo(value2);
        }
    }

    private static void runBeforeEachMethods(Class<?> c) {
        Method[] beforeEachMethods = Arrays.stream(c.getDeclaredMethods())
                                           .filter(m -> m.isAnnotationPresent(src.annotations.BeforeEach.class))
                                           .toArray(Method[]::new);
        runEach(beforeEachMethods, c, "AfterEach");
    }

    private static void runAfterEachMethods(Class<?> c) {
        Method[] afterEachMethods = Arrays.stream(c.getDeclaredMethods())
                                          .filter(m -> m.isAnnotationPresent(src.annotations.AfterEach.class))
                                          .toArray(Method[]::new);
        runEach(afterEachMethods, c, "AfterEach");
    }

    private static void runBeforeSuiteMethods(Class<?> c) {
        Method[] beforeSuiteMethods = Arrays.stream(c.getDeclaredMethods())
                                            .filter(m -> m.isAnnotationPresent(src.annotations.BeforeSuite.class))
                                            .toArray(Method[]::new);
        runSuite(beforeSuiteMethods, c, "BeforeSuite");
    }

    private static void runAfterSuiteMethods(Class<?> c) {
        Method[] afterSuiteMethods = Arrays.stream(c.getDeclaredMethods())
                                           .filter(m -> m.isAnnotationPresent(src.annotations.AfterSuite.class))
                                           .toArray(Method[]::new);
        runSuite(afterSuiteMethods, c, "AfterSuite");
    }

    private static void runSuite(Method[] methodsList, Class<?> c, String annotationName) {
        Object testInstance;

        try {
            testInstance = c.getDeclaredConstructor().newInstance();
            for (Method m : methodsList) {
                if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                    throw new BadTestClassError(String.format("Method " + m.getName()
                                                                      + " annotated with @%s must be static",
                                                              annotationName));
                }
                m.invoke(testInstance);
            }
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            throw new BadTestClassError(String.format("Невозможно создать объект класса %s", c.getName()));
        }
    }

    private static void runEach(Method[] methodsList, Class<?> c, String annotationName) {
        Object testInstance;

        try {
            testInstance = c.getDeclaredConstructor().newInstance();
            for (Method m : methodsList) {
                if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                    throw new BadTestClassError(String.format("Method " + m.getName()
                                                                      + " annotated with @%s must not be static",
                                                              annotationName));
                }
                m.invoke(testInstance);
            }
        } catch (InvocationTargetException | InstantiationException | IllegalAccessException |
                 NoSuchMethodException e) {
            throw new BadTestClassError(String.format("Невозможно создать объект класса %s", c.getName()));
        }
    }
}


