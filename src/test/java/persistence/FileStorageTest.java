package persistence;

import model.Course;
import model.Section;
import model.TimeSlot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import service.Lookup;

import javax.xml.crypto.Data;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// AI: Claude Opus 5.5 (claude.ai) — reviewed by Emin, 23.12.2026 — fixture kept, all test cases written by Emin
public class FileStorageTest {
    @TempDir
    Path dir;

    @Test
    @DisplayName("Course title with a line break survives save and load")
    void doesFileStorageWritesTrue() throws IOException {
        FileStorage fs = new FileStorage(dir);
        DataStore ds  = new DataStore();
        Course course = new Course("BLM1001","C\nProggramming",4,"CE",2);
        ds.getCourses().add(course);
        fs.save(ds);
        DataStore ds2 = new DataStore();
        ds2 = fs.load();
        assertEquals(course.getTitle(),ds2.getCourses().get(0).getTitle());
    }

    @Test
    @DisplayName("Prerequisite cycle in courses.csv gives IOException naming the file")
    void prerequisiteCycleGivesIOExceptionWithFileName() throws IOException{
        String content = "courseCode,title,credits,department,year,prerequisites\n"+"BLM1001,First,3,CE,1,BLM2002\n"+"BLM2002,Second,3,CE,2,BLM1001";
        Files.writeString(dir.resolve("courses.csv"), content);
        FileStorage fs = new FileStorage(dir);
        IOException e = assertThrows(IOException.class, ()-> fs.load());
        assertTrue(e.getMessage().contains("courses.csv"));
    }
}
