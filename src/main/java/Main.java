import java.io.IOException;
import java.util.Collection;
import java.util.Scanner;

class WrongStudentName extends Exception { }

class Main {
    public static Scanner scan = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            try {
                int ex = menu();
                switch (ex) {
                    case 1: exercise1(); break;
                    case 2: exercise2(); break;
                    case 3: exercise3(); break;
                    case 4: exercise4(); break;
                    case 5: exercise5(); break;
                    default: return;
                }
            } catch (IOException e) {
                System.out.println("Błąd wejścia/wyjścia: " + e.getMessage());
            } catch (WrongStudentName e) {
                System.out.println("Błędne imię studenta!");
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    public static int menu() {
        System.out.println("Wciśnij:");
        System.out.println("1 - aby dodać studenta");
        System.out.println("2 - aby wypisać wszystkich studentów");
        System.out.println("3 - aby wyszukać studenta po numerze albumu");
        System.out.println("4 - aby usunąć studenta po numerze albumu");
        System.out.println("5 - aby zaktualizować studenta po numerze albumu");
        System.out.println("0 - aby wyjść z programu");
        int choice = scan.nextInt();
        scan.nextLine();
        return choice;
    }

    public static String ReadAlbumNumber() {
        System.out.println("Podaj numer albumu: ");
        return scan.nextLine().trim();
    }

    public static String ReadName() throws WrongStudentName {
        System.out.println("Podaj imię: ");
        String name = scan.nextLine();
        if (name.contains(" "))
            throw new WrongStudentName();

        return name;
    }

    public static void exercise1() throws IOException, WrongStudentName {
        String albumNumber = ReadAlbumNumber();
        String name = ReadName();
        System.out.println("Podaj wiek: ");
        int age = scan.nextInt();
        scan.nextLine();
        System.out.println("Podaj datę urodzenia DD-MM-YYYY");
        String date = scan.nextLine();
        (new Service()).addStudent(new Student(albumNumber, name, age, date));
    }

    public static void exercise2() throws IOException {
        Collection<Student> students = (new Service()).getStudents();
        for (Student current : students) {
            System.out.println(current.ToString());
        }
    }

    public static void exercise3() throws IOException {
        String albumNumber = ReadAlbumNumber();
        Student wanted = (new Service()).findStudentByAlbumNumber(albumNumber);
        if (wanted == null)
            System.out.println("Nie znaleziono...");
        else {
            System.out.println("Znaleziono: ");
            System.out.println(wanted.ToString());
        }
    }

    public static void exercise4() throws IOException {
        String albumNumber = ReadAlbumNumber();
        boolean removed = (new Service()).deleteStudentByAlbumNumber(albumNumber);
        if (removed)
            System.out.println("Usunięto studenta.");
        else
            System.out.println("Nie znaleziono studenta o takim numerze albumu.");
    }

    public static void exercise5() throws IOException, WrongStudentName {
        String albumNumber = ReadAlbumNumber();
        Service service = new Service();
        Student existing = service.findStudentByAlbumNumber(albumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            return;
        }

        System.out.println("Podaj nowy numer albumu (lub ten sam): ");
        String newAlbum = scan.nextLine().trim();
        String name = ReadName();
        System.out.println("Podaj nowy wiek: ");
        int age = scan.nextInt();
        scan.nextLine();
        System.out.println("Podaj nową datę urodzenia DD-MM-YYYY");
        String date = scan.nextLine();

        boolean updated = service.updateStudentByAlbumNumber(
                albumNumber,
                new Student(newAlbum, name, age, date)
        );
        if (updated)
            System.out.println("Zaktualizowano dane studenta.");
        else
            System.out.println("Nie udało się zaktualizować danych.");
    }
}
