package model.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by <name>, <date> — <what was changed after review>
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

    // TODO (decision pending): what happens to the Enrollment once a grade is entered (removed? status changed?)
    // The grade goes into the student's Transcript as a CWG; when and by whom is not decided yet.
    public void enterGrades(ArrayList<Section> sections, String sectionId, ArrayList<SWG> swg) {
        throw new UnsupportedOperationException("Grade entry flow is not decided yet");
    }
}
