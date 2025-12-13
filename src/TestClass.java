package src;

import src.annotations.Disabled;
import src.annotations.Order;
import src.errors.BadTestClassError;
import src.errors.TestAssertionsError;

public class TestClass {
    @src.annotations.BeforeEach
    public void beforeEach(){
        System.out.println("***Before Each***");
    }

    @src.annotations.AfterEach
    public void afterEach(){
        System.out.println("***After Each***");
    }

    @src.annotations.BeforeSuite
    public static void beforeSuite(){
        System.out.println("***********Before Suite***********");
    }

    @src.annotations.AfterSuite
    public static void afterSuite(){
        System.out.println("***********After Suite***********");
    }

    @src.annotations.Test
    public void test1(){
        System.out.println("Hello Test1");

    }

    @src.annotations.Test("1updatedTest2")
    public void test2(){
        System.out.println("Hello Test2");
    }

    @src.annotations.Test(priority = 9)
    public void test3(){
        System.out.println("Hello test3");
    }


    @src.annotations.Test(priority = 9)
    @Disabled
    public void test4(){
        System.out.println("Hello test4");
    }

    @src.annotations.Test(value = "atest5",priority = 9)
    public void test5(){
        System.out.println("Hello test5");
    }

    @src.annotations.Test(value = "btest88",priority = 4)
    public void test88(){
        System.out.println("Hello test88");
    }

    @src.annotations.Test(value = "ctest10")
    @Order
    public void test10(){
        AsserEquals(1, 0);
    }

    @src.annotations.Test(value = "badClassErrorTest",priority = 10)
    public void test11(){
        throw new BadTestClassError("BadTestClassError");
    }

    @src.annotations.Test(value = "1First")
    @Order(10)
    public void test12(){
        System.out.println("First test!");
    }


    private void AsserEquals(int i, int i1) {
        if(i != i1){
            throw new TestAssertionsError("Assertion failed");
        }
    }
}
