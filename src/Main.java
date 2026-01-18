package src;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class Main {
    public static void main(String[] args) {
        // Задание 1 runTests(TestClass.class);

        // Задание 2
        /*Задание 2. Применение Stream API.
        1) Дан список строк. Сформируйте такую версию списка, где не будет null, пустых строк и дубликатов.
           [null, “”, “ABC”, “ABC”,”QQ”]  => [“ABC”,”QQ”] */
        List<String> taskList1 = new ArrayList<>(List.of("", "ABC", "ABC", "QQ"));
        taskList1.add(0, null);
        var res = taskList1.stream().filter(Objects::nonNull).filter(a -> !a.isEmpty()).collect(Collectors.toSet());
       /* 2) Дан список строк. Посчитайте количество разных букв во всех строках.
            [“ABC”,”CDE”, “EE”] => 5 (так как уникальные буквы это ABCDE)*/
        List<String> taskList2 = List.of("ABC", "CDE", "EE");
        var res2 = taskList2.stream().flatMapToInt(String::chars).mapToObj(c -> (char) c).collect(Collectors.toSet()).size();
      /*  3) Дан список строк. Верните самое длинное слово из списка.
        [“ABC”,”CDEF”, “EE”] => “CDEF”*/
        List<String> taskList3 = List.of("ABC", "CDEF", "EE");
        var res3 = taskList3.stream().max(Comparator.comparing(String::length)).orElseThrow();

       /* 4) Дан список чисел. Найдите в списке 3-е наибольшее число
        [5, 2, 10, 9, 4, 3, 10, 1, 13] => 10*/
        List<Integer> taskList4 = List.of(5, 2, 10, 9, 4, 3, 10, 1, 13);
        var res4 = taskList4.stream().sorted(Comparator.reverseOrder()).toList().get(2);

       /* 5) Дан список объектов типа Сотрудник (имя, возраст, должность),
       необходимо получить список имен 3 самых старших сотрудников с должностью «Инженер», в порядке убывания возраста
       */
        class Employee {
            final String name;
            final Integer age;
            final String profession;

            Employee(String name, Integer age, String profession) {
                this.age = age;
                this.name = name;
                this.profession = profession;
            }

            public Integer getAge() {
                return age;
            }

            public String getName() {
                return name;
            }

            public String getProfession() {
                return profession;
            }
        }

        Employee employee1 = new Employee("Kate", 23, "Студент");
        Employee employee5 = new Employee("Pete", 46, "Инженер");
        Employee employee2 = new Employee("Dima", 48, "Менеджер");
        Employee employee3 = new Employee("Ivan", 33, "Инженер");
        Employee employee4 = new Employee("Nicolas", 26, "Инженер");
        Employee employee6 = new Employee("Elena", 30, "Инженер");
        List<Employee> employeesList = List.of(employee1, employee2, employee3, employee4, employee6, employee5);
        var res5 = employeesList.stream()
                .filter(e -> e.getProfession().equals("Инженер"))
                .sorted(Comparator.comparing(Employee::getAge)
                        .reversed())
                .map(Employee::getName)
                .limit(3)
                .toList();
        /*6) Дан список объектов типа Сотрудник (имя, возраст, должность),
        посчитайте средний возраст сотрудников с должностью «Инженер»*/
        var res6 = employeesList.stream()
                .map(Employee::getAge)
                .mapToInt(Integer::intValue)
                .average()
                .orElseThrow();
       /* 7) Дана строка, которая представляет собой предложение из нескольких слов.
       Необходимо получить Map, в которой ключом будет число,
       означающее длину слова, а значение это список слов указанной длины.
       Пробелы и другие разделители необходимо убрать.
       Слова в разном регистре считаются одним и тем же словом.
        “Мама мыла Окно, окно было довольно” => [4: мама, мыла, окно, было; 8: довольно]*/

        String task7 = "Мама мыла Окно, окно было довольно";
        var res7 = Arrays.stream(task7.replace(",", "").split(" "))
                .map(String::toLowerCase)
                .collect(Collectors.toSet()).stream()
                .collect(
                        HashMap<Integer, List<String>>::new, // 1. Создание мапы
                        (map, s) -> {                        // 2. Аккумулятор (логика добавления)
                            map.computeIfAbsent(s.length(), k -> new ArrayList<>()).add(s);
                        },
                        HashMap::putAll                      // 3. Комбайнер (слияние мап)
                );
        var res77 = Arrays.stream(task7.replace(",", "").split(" "))
                .map(String::toLowerCase)
                .collect(Collectors.toSet()).stream()
                .collect(Collectors.groupingBy(String::length));

     /*   8) Дан список строк. Каждая строка содержит предложение. Верните список самых длинных слов.
        [“Мама мыла Окно, окно было довольно”, “кровать”] => [довольно]
        (довольно – самое длинное слово и оно одно)*/

        List<String> task8 = List.of("Мама мыла Окно, окно было довольно", "кровать");
        var res8 = Arrays.stream(task8.stream()
                        .collect(Collectors.joining(" "))
                        .replace(",", "")
                        .split(" "))
                .max(Comparator.comparingInt(String::length)).orElseThrow();
    }


}