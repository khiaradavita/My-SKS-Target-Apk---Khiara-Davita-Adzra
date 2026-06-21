package id.khiaradavita.myskstarget;

public class MatkulSimulasi {
    private String nama;
    private int sks;
    private String grade;

    // Konstruktor disederhanakan menjadi 3 parameter
    public MatkulSimulasi(String nama, int sks, String grade) {
        this.nama = nama;
        this.sks = sks;
        this.grade = grade;
    }

    public String getNama() {
        return nama;
    }

    public int getSks() {
        return sks;
    }

    // Method ini sekarang bernama getGrade() agar klop dengan hitungIpsSimulasi()
    public String getGrade() {
        return grade;
    }
}