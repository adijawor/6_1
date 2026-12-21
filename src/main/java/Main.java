import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Scanner;

class WrongStudentName extends Exception { }
class WrongAge extends Exception { }
class WrongDateOfBirth extends Exception { }

class Main {
    public static Scanner scan = new Scanner(System.in);

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);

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
                    case 6: exercise6(); break;
                    case 7: exercise7(); break;
                    case 8: exercise8(); break;
                    default: return;
                }
            } catch (IOException e) {
                System.out.println("Błąd wejścia/wyjścia: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Błąd: " + e.getMessage());
            }
        }
    }

    public static int menu() {
        while (true) {
            System.out.println("Wciśnij:");
            System.out.println("1 - aby dodać studenta");
            System.out.println("2 - aby wypisać wszystkich studentów");
            System.out.println("3 - aby wyszukać studenta po numerze albumu");
            System.out.println("4 - aby usunąć studenta po numerze albumu");
            System.out.println("5 - aby zaktualizować studenta po numerze albumu");
            System.out.println("6 - aby wyświetlić posortowaną listę studentów");
            System.out.println("7 - aby filtrować studentów");
            System.out.println("8 - aby wygenerować raport");
            System.out.println("0 - aby wyjść z programu");

            String line = scan.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Błąd: podaj liczbę całkowitą z menu.");
            }
        }
    }

    public static String readUniqueAlbumNumber(Service service, String currentAlbumToIgnore) throws IOException {
        while (true) {
            System.out.println("Podaj numer albumu: ");
            String album = scan.nextLine().trim();
            if (album.isEmpty() || album.contains(" ")) {
                System.out.println("Błąd: numer albumu nie może być pusty ani zawierać spacji.");
                continue;
            }
            Student existing = service.findStudentByAlbumNumber(album);
            if (existing != null && (currentAlbumToIgnore == null || !existing.getAlbumNumber().equals(currentAlbumToIgnore))) {
                System.out.println("Błąd: student o numerze albumu " + album + " już istnieje.");
                continue;
            }
            return album;
        }
    }

    public static String readName() {
        while (true) {
            try {
                System.out.println("Podaj imię (bez spacji): ");
                String name = scan.nextLine().trim();
                if (name.isEmpty() || name.contains(" ")) {
                    throw new WrongStudentName();
                }
                return name;
            } catch (WrongStudentName e) {
                System.out.println("Błędne imię studenta! Nie może być puste ani zawierać spacji.");
            }
        }
    }

    public static int readAge() {
        while (true) {
            try {
                System.out.println("Podaj wiek (16-100): ");
                String input = scan.nextLine().trim();
                int age;
                try {
                    age = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    throw new WrongAge();
                }
                if (age < 16 || age > 100) {
                    throw new WrongAge();
                }
                return age;
            } catch (WrongAge e) {
                System.out.println("Błędny wiek! Podaj liczbę całkowitą z przedziału od 16 do 100.");
            }
        }
    }

    public static String readDateOfBirth() {
        while (true) {
            try {
                System.out.println("Podaj datę urodzenia (YYYY-MM-DD): ");
                String date = scan.nextLine().trim();
                if (date.length() != 10) {
                    throw new WrongDateOfBirth();
                }
                LocalDate parsed = LocalDate.parse(date, DATE_FORMAT);
                if (parsed.isAfter(LocalDate.now())) {
                    throw new WrongDateOfBirth();
                }
                return date;
            } catch (DateTimeParseException | WrongDateOfBirth e) {
                System.out.println("Błędna data urodzenia! Wymagany format YYYY-MM-DD oraz poprawna data.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.println(prompt);
            String input = scan.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value < min || value > max) {
                    System.out.println("Błąd: podaj liczbę całkowitą z zakresu " + min + "–" + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Błąd: podaj poprawną liczbę całkowitą.");
            }
        }
    }

    public static void exercise1() throws IOException {
        Service service = new Service();
        String albumNumber = readUniqueAlbumNumber(service, null);
        String name = readName();
        int age = readAge();
        String date = readDateOfBirth();
        service.addStudent(new Student(albumNumber, name, age, date));
        System.out.println("Dodano studenta.");
    }

    public static void exercise2() throws IOException {
        Collection<Student> students = (new Service()).getStudents();
        for (Student current : students) {
            System.out.println(current.ToString());
        }
    }

    public static void exercise3() throws IOException {
        System.out.println("Podaj numer albumu: ");
        String albumNumber = scan.nextLine().trim();
        Student wanted = (new Service()).findStudentByAlbumNumber(albumNumber);
        if (wanted == null)
            System.out.println("Nie znaleziono...");
        else {
            System.out.println("Znaleziono: ");
            System.out.println(wanted.ToString());
        }
    }

    public static void exercise4() throws IOException {
        System.out.println("Podaj numer albumu: ");
        String albumNumber = scan.nextLine().trim();
        boolean removed = (new Service()).deleteStudentByAlbumNumber(albumNumber);
        if (removed)
            System.out.println("Usunięto studenta.");
        else
            System.out.println("Nie znaleziono studenta o takim numerze albumu.");
    }

    public static void exercise5() throws IOException {
        Service service = new Service();
        System.out.println("Podaj numer albumu studenta do aktualizacji: ");
        String albumNumber = scan.nextLine().trim();
        Student existing = service.findStudentByAlbumNumber(albumNumber);
        if (existing == null) {
            System.out.println("Nie znaleziono studenta o takim numerze albumu.");
            return;
        }

        String newAlbum = readUniqueAlbumNumber(service, albumNumber);
        String name = readName();
        int age = readAge();
        String date = readDateOfBirth();

        boolean updated = service.updateStudentByAlbumNumber(
                albumNumber,
                new Student(newAlbum, name, age, date)
        );
        if (updated)
            System.out.println("Zaktualizowano dane studenta.");
        else
            System.out.println("Nie udało się zaktualizować danych.");
    }

    public static void exercise6() throws IOException {
        System.out.println("Wybierz kryterium sortowania:");
        System.out.println("1 - alfabetycznie według imienia i nazwiska");
        System.out.println("2 - według wieku - rosnąco");
        System.out.println("3 - według wieku - malejąco");
        System.out.println("4 - według numeru albumu");

        Comparator<Student> comparator = null;
        while (comparator == null) {
            String choice = scan.nextLine().trim();
            switch (choice) {
                case "1":
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student a, Student b) {
                            int byName = a.GetName().compareToIgnoreCase(b.GetName());
                            if (byName != 0) {
                                return byName;
                            }
                            return a.getAlbumNumber().compareToIgnoreCase(b.getAlbumNumber());
                        }
                    };
                    break;
                case "2":
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student a, Student b) {
                            int byAge = Integer.compare(a.GetAge(), b.GetAge());
                            if (byAge != 0) {
                                return byAge;
                            }
                            return a.getAlbumNumber().compareToIgnoreCase(b.getAlbumNumber());
                        }
                    };
                    break;
                case "3":
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student a, Student b) {
                            int byAge = Integer.compare(b.GetAge(), a.GetAge());
                            if (byAge != 0) {
                                return byAge;
                            }
                            return a.getAlbumNumber().compareToIgnoreCase(b.getAlbumNumber());
                        }
                    };
                    break;
                case "4":
                    comparator = new Comparator<Student>() {
                        @Override
                        public int compare(Student a, Student b) {
                            return a.getAlbumNumber().compareToIgnoreCase(b.getAlbumNumber());
                        }
                    };
                    break;
                default:
                    System.out.println("Błędny wybór. Podaj liczbę od 1 do 4:");
            }
        }

        ArrayList<Student> sorted = (new Service()).getSortedStudents(comparator);
        if (sorted.isEmpty()) {
            System.out.println("Brak studentów do wyświetlenia.");
            return;
        }
        for (Student current : sorted) {
            System.out.println(current.ToString());
        }
    }

    public static void exercise7() throws IOException {
        int minAge;
        int maxAge;
        while (true) {
            minAge = readIntInRange("Podaj minimalny wiek (0-120): ", 0, 120);
            maxAge = readIntInRange("Podaj maksymalny wiek (0-120): ", 0, 120);
            if (minAge <= maxAge) {
                break;
            }
            System.out.println("Błąd: minimalny wiek nie może być większy od maksymalnego. Spróbuj ponownie.");
        }

        ArrayList<Student> filtered = (new Service()).filterStudentsByAge(minAge, maxAge);
        if (filtered.isEmpty()) {
            System.out.println("Brak studentów w podanym przedziale wiekowym.");
            return;
        }
        for (Student current : filtered) {
            System.out.println(current.ToString());
        }
    }

    public static void exercise8() throws IOException {
        String report = (new Service()).generateReport();
        System.out.print(report);
        System.out.println("Raport zapisano do pliku report.txt.");
    }
}
