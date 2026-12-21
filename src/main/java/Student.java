public class Student {

    private final String albumNumber;
    private final String Name;
    private final int Age;
    private final String Date;

    public Student(String albumNumber, String name, int age, String date) {
        this.albumNumber = albumNumber;
        Name = name;
        Age = age;
        Date = date;
    }

    public String getAlbumNumber() { return albumNumber; }
    public String GetName() { return Name; }
    public int GetAge() { return Age; }
    public String GetDate() { return Date; }

    public String ToString() {
        return albumNumber + " " + Name + " " + Integer.toString(Age) + " " + Date;
    }

    public static Student Parse(String str) {
        String[] data = str.split(" ");
        if (data.length != 4)
            return new Student("", "Parse Error", -1, "");
        try {
            int age = Integer.parseInt(data[2]);
            return new Student(data[0], data[1], age, data[3]);
        } catch (NumberFormatException e) {
            return new Student("", "Parse Error", -1, "");
        }
    }
}
