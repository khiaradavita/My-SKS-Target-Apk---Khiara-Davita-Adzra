package id.khiaradavita.myskstarget;

public class ArsipNilai {
    private String namaMatkul;
    private int sks;
    private String nilaiHuruf; // Menyimpan grade seperti A, B+, C, dll.
    private int semester;      // Menggunakan int agar bisa dihitung langsung di grafik
    private double nilaiAngka;
    public double getNilaiAngka() {
        return nilaiAngka;
    }

    public void setNilaiAngka(double nilaiAngka) {
        this.nilaiAngka = nilaiAngka;
    }
    private int skorNumerik;   // Menggunakan int riil (0-100) dari form input agar data lebih akurat

    public ArsipNilai(String namaMatkul, int sks, String nilaiHuruf, int semester, int skorNumerik) {
        this.namaMatkul = namaMatkul;
        this.sks = sks;
        this.nilaiHuruf = nilaiHuruf;
        this.semester = semester;
        this.skorNumerik = skorNumerik;
    }

    // --- GETTER & SETTER ---
    public String getNamaMatkul() {
        return namaMatkul;
    }

    public void setNamaMatkul(String namaMatkul) {
        this.namaMatkul = namaMatkul;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public String getNilaiHuruf() {
        return nilaiHuruf;
    }

    public void setGrade(String nilaiHuruf) {
        this.nilaiHuruf = nilaiHuruf;
    }

    public String getGrade() {
        return nilaiHuruf;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }

    public int getSkorNumerik() {
        return skorNumerik;
    }

    public void setSkorNumerik(int skorNumerik) {
        this.skorNumerik = skorNumerik;
    }

    // Custom getter untuk menggantikan variabel deskripsiKode di Item Layout XML / Adapter
    public String getDeskripsiKode() {
        return "Semester " + semester + " • " + sks + " SKS";
    }
}