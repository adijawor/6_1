import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;

public class Service {

    private static final String DB_FILE = "db.txt";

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

    private void saveAll(Collection<Student> students) throws IOException {
        try (BufferedWriter b = new BufferedWriter(new FileWriter(DB_FILE, false))) {
            for (Student s : students) {
                b.append(s.ToString());
                b.newLine();
            }
        }
    }
}
