package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Transcript {
    // Sıra önemli: aynı ders tekrar alındıysa sonradan eklenen kayıt "son not" kabul edilebilir.
    // TODO karar bekliyor: "son not" listedeki sıraya göre mi belirleniyor (Arda / GpaCalculator)?
    private final ArrayList<CWG> courses;
    private double gpa;

    public Transcript() {
        this.courses = new ArrayList<>();
    }

    public void addCourse(CWG cwg) {
        if (cwg == null) {
            throw new IllegalArgumentException("cwg boş olamaz");
        }
        courses.add(cwg);
    }

    public List<CWG> getCourses() { return Collections.unmodifiableList(courses); }

    public double getGpa() { return gpa; }

    // TODO karar bekliyor: GPA hem burada hem GpaCalculator'da. Hesabı kim yapıyor?
    // Şimdilik bu metot hesap yapmıyor; kararınıza göre doldurulacak ya da kaldırılacak.
    public void setGPA(ArrayList<CWG> cwgs) {
        throw new UnsupportedOperationException("GPA hesabının yeri henüz kararlaştırılmadı");
    }
}
