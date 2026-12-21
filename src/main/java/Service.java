import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Locale;

public class Service {

    private static final String DB_FILE = "db.txt";
    private static final String REPORT_FILE = "report.txt";

    public void addStudent(Student student) throws IOException {
        if (student == null) {
            throw new IllegalArgumentException("Brak danych studenta.");
        }
        String album = student.getAlbumNumber();
        if (album == null || album.trim().isEmpty()) {
            throw new IllegalArgumentException("Numer albumu nie może być pusty.");
        }
        if (findStudentByAlbumNumber(album) != null) {
            throw new IllegalArgumentException("Student o numerze albumu " + album + " już istnieje.");
        }

        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, true))) {
            b.append(student.ToString());
            b.newLine();
        }
    }

    public Collection<Student> getStudents() throws IOException {
        ArrayList<Student> ret = new ArrayList<>();
        File file = new File(DB_FILE);
        if (!file.exists()) {
            return ret;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    ret.add(Student.Parse(line));
                }
            }
        }
        return ret;
    }

    public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
        Collection<Student> students = this.getStudents();
        for (Student current : students) {
            if (current.getAlbumNumber().equals(albumNumber)) {
                return current;
            }
        }
        return null;
    }

    public boolean deleteStudentByAlbumNumber(String albumNumber) throws IOException {
        ArrayList<Student> students = new ArrayList<>(this.getStudents());
        boolean removed = students.removeIf(s -> s.getAlbumNumber().equals(albumNumber));
        if (removed) {
            saveAll(students);
        }
        return removed;
    }

    public boolean updateStudentByAlbumNumber(String albumNumber, Student updatedStudent) throws IOException {
        ArrayList<Student> students = new ArrayList<>(this.getStudents());
        int targetIndex = -1;

        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getAlbumNumber().equals(albumNumber)) {
                targetIndex = i;
                break;
            }
        }

        if (targetIndex == -1) {
            return false;
        }

        String newAlbum = updatedStudent.getAlbumNumber();
        if (newAlbum == null || newAlbum.trim().isEmpty()) {
            throw new IllegalArgumentException("Nowy numer albumu nie może być pusty.");
        }

        for (int i = 0; i < students.size(); i++) {
            if (i != targetIndex && students.get(i).getAlbumNumber().equals(newAlbum)) {
                throw new IllegalArgumentException("Numer albumu " + newAlbum + " jest już zajęty.");
            }
        }

        students.set(targetIndex, updatedStudent);
        saveAll(students);
        return true;
    }

    public ArrayList<Student> getSortedStudents(Comparator<Student> comparator) throws IOException {
        ArrayList<Student> students = new ArrayList<>(this.getStudents());
        if (comparator != null) {
            students.sort(comparator);
        }
        return students;
    }

    public ArrayList<Student> filterStudentsByAge(int minAge, int maxAge) throws IOException {
        if (minAge > maxAge) {
            throw new IllegalArgumentException("Minimalny wiek nie może być większy od maksymalnego.");
        }

        ArrayList<Student> result = new ArrayList<>();
        Collection<Student> students = this.getStudents();
        for (Student current : students) {
            int age = current.GetAge();
            if (age >= minAge && age <= maxAge) {
                result.add(current);
            }
        }
        return result;
    }

    public String generateReport() throws IOException {
        ArrayList<Student> students = new ArrayList<>(this.getStudents());
        StringBuilder sb = new StringBuilder();
        sb.append("=== RAPORT STUDENTÓW ===").append(System.lineSeparator());
        sb.append("Liczba wszystkich studentów: ").append(students.size()).append(System.lineSeparator());

        if (students.isEmpty()) {
            sb.append("Baza danych jest pusta.").append(System.lineSeparator());
            sb.append("Średni wiek: brak danych").append(System.lineSeparator());
            sb.append("Najmłodszy student: brak danych").append(System.lineSeparator());
            sb.append("Najstarszy student: brak danych").append(System.lineSeparator());
            sb.append("Liczba studentów poniżej 25 lat: 0").append(System.lineSeparator());
            String content = sb.toString();
            saveReportToFile(content);
            return content;
        }

        ArrayList<Student> validStudents = new ArrayList<>();
        for (Student s : students) {
            if (s.GetAge() >= 0) {
                validStudents.add(s);
            }
        }

        if (validStudents.isEmpty()) {
            sb.append("Brak poprawnych danych o wieku studentów.").append(System.lineSeparator());
            String content = sb.toString();
            saveReportToFile(content);
            return content;
        }

        int sumAge = 0;
        int minAge = validStudents.get(0).GetAge();
        int maxAge = validStudents.get(0).GetAge();
        int under25Count = 0;

        for (Student s : validStudents) {
            int age = s.GetAge();
            sumAge += age;
            if (age < minAge) {
                minAge = age;
            }
            if (age > maxAge) {
                maxAge = age;
            }
            if (age < 25) {
                under25Count++;
            }
        }

        double avgAge = (double) sumAge / validStudents.size();

        ArrayList<Student> youngest = new ArrayList<>();
        ArrayList<Student> oldest = new ArrayList<>();
        for (Student s : validStudents) {
            if (s.GetAge() == minAge) {
                youngest.add(s);
            }
            if (s.GetAge() == maxAge) {
                oldest.add(s);
            }
        }

        sb.append(String.format(Locale.US, "Średni wiek studentów: %.2f", avgAge)).append(System.lineSeparator());
        sb.append("Najmłodszy student (wiek ").append(minAge).append("):").append(System.lineSeparator());
        for (Student s : youngest) {
            sb.append("  - ").append(s.ToString()).append(System.lineSeparator());
        }

        sb.append("Najstarszy student (wiek ").append(maxAge).append("):").append(System.lineSeparator());
        for (Student s : oldest) {
            sb.append("  - ").append(s.ToString()).append(System.lineSeparator());
        }

        sb.append("Liczba studentów w wieku poniżej 25 lat: ").append(under25Count).append(System.lineSeparator());

        String content = sb.toString();
        saveReportToFile(content);
        return content;
    }

    private void saveReportToFile(String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REPORT_FILE, false))) {
            writer.write(content);
        }
    }

    private void saveAll(Collection<Student> students) throws IOException {
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (Student s : students) {
                b.append(s.ToString());
                b.newLine();
            }
        }
    }
}
