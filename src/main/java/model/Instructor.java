package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <isim>, <tarih> — <review sonrası ne değişti>
public class Instructor extends User {
    private final ArrayList<Section> givenSection;

    public Instructor(String id, String name, String surname, short year) {
        super(id, name, surname, year);
        this.givenSection = new ArrayList<>();
    }

    public List<Section> getGivenSection() { return Collections.unmodifiableList(givenSection); }

    public void addGivenSection(Section section) {
        if (section != null && !givenSection.contains(section)) {
            givenSection.add(section);
        }
    }

    public void removeGivenSection(Section section) {
        givenSection.remove(section);
    }

    // TODO karar bekliyor: not girilince Enrollment'a ne olacak (silinecek mi, durumu değişecek mi)?
    // Not, öğrencinin Transcript'ine CWG olarak eklenecek; ama hangi durumda ve kim tarafından kararlaştırılmadı.
    public void enterGrades(ArrayList<Section> sections, String sectionId, ArrayList<SWG> swg) {
        throw new UnsupportedOperationException("Not girişi akışı henüz kararlaştırılmadı");
    }
}
