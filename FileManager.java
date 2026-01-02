package joufuniversitygym;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    private static final String FILE_NAME = "students_data.csv";

    // --- CREATE / ADD ---
    public static void saveStudent(String id, String name, String year, String major, String club) throws IOException {
        File file = new File(FILE_NAME);
        boolean fileExists = file.exists();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (!fileExists) {
                writer.write("\ufeff"); // Excel BOM for Arabic
                writer.write("الرقم الجامعي,الاسم,السنة,التخصص,النادي");
                writer.newLine();
            }
            String record = id + "," + name + "," + year + "," + major + "," + club;
            writer.write(record);
            writer.newLine();
        }
    }

    // --- READ ---
    public static List<String> readAllStudents() throws IOException {
        List<String> students = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return students;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) { firstLine = false; continue; } // Skip Header
                if (!line.trim().isEmpty()) students.add(line);
            }
        }
        return students;
    }

    // --- UPDATE ---
    public static boolean updateStudent(String targetId, String name, String year, String major, String club) throws IOException {
        List<String> allLines = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return false;
        
        boolean found = false;

        // 1. Read all lines
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // Keep header as is
                if (line.startsWith("الرقم الجامعي") || line.startsWith("\ufeff")) {
                    allLines.add(line);
                    continue;
                }

                // Split line to check ID (ID is at index 0)
                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].equals(targetId)) {
                    // FOUND IT! Replace with new data
                    String newRecord = targetId + "," + name + "," + year + "," + major + "," + club;
                    allLines.add(newRecord);
                    found = true;
                } else {
                    // Keep existing line
                    allLines.add(line);
                }
            }
        }

        // 2. Rewrite the file if found
        if (found) {
            overwriteFile(allLines);
        }
        return found;
    }

    // --- DELETE ---
    public static boolean deleteStudent(String targetId) throws IOException {
        List<String> allLines = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return false;

        boolean found = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("الرقم الجامعي") || line.startsWith("\ufeff")) {
                    allLines.add(line);
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length > 0 && parts[0].equals(targetId)) {
                    found = true; // Found it, so we DO NOT add it to allLines (Removing it)
                } else {
                    allLines.add(line);
                }
            }
        }

        if (found) {
            overwriteFile(allLines);
        }
        return found;
    }

    // Helper to overwrite file
    private static void overwriteFile(List<String> lines) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }
}