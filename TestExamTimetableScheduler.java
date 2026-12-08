import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

/**
 * Exam Timetable Scheduler - <b>sample</b> tests for your solution.
 *
 * This file contains all the tests from the previous test run.
 *
 * <p>This file also contains <b>optimality</b> tests. Each of those calls
 * {@code schedule(...)} on one input and requires the answer to be <b>valid</b>
 * ({@link Timetable#assertValid(int[][])}) and to use no more than a stated
 * number of timeslots ({@link Timetable#assertUsesAtMost(int)}).
 *
 * <p><b>Passing every test here does not guarantee complete coverage, as there may be additional test cases.
 */
@DisplayName("Exam Timetable Scheduler - sample tests")
class TestExamTimetableScheduler {


    @Test
    @DisplayName("3 exams, each pair of them shares a student")
    void threeExamsAllConflicting() {
        Timetable t = run(3, "0 1 -1", "1 2 -1", "0 2 -1");
        t.assertValid(conflicts(0, 1, 1, 2, 0, 2));
        t.noteIfMoreThan(3);
    }

    @Test
    @DisplayName("4 exams, no student sits two of them")
    void fourExamsNoConflicts() {
        Timetable t = run(4, "0 -1", "1 -1", "2 -1", "3 -1");
        t.assertValid(conflicts());
        t.noteIfMoreThan(1);
    }

    @Test
    @DisplayName("2 exams sharing one student")
    void twoExamsOneSharedStudent() {
        Timetable t = run(2, "0 1 -1");
        t.assertValid(conflicts(0, 1));
        t.noteIfMoreThan(2);
    }

    @Test
    @DisplayName("one student sits all 4 exams")
    void oneStudentSitsEveryExam() {
        Timetable t = run(4, "0 1 2 3 -1");
        t.assertValid(conflicts(0, 1, 0, 2, 0, 3, 1, 2, 1, 3, 2, 3));
        t.noteIfMoreThan(4);
    }

    @Test
    @DisplayName("6 exams, 6 students - 2 timeslots are enough")
    void sixExamsTwoTimeslotsAchievable() {
        Timetable t = run(6, "0 3 -1", "0 5 -1", "1 2 -1", "1 4 -1", "2 5 -1", "3 4 -1");
        t.assertValid(conflicts(0, 3, 0, 5, 1, 2, 1, 4, 2, 5, 3, 4));
        // Exams 0, 2 and 4 never conflict with each other, and neither do 1, 3
        // and 5, so two timeslots suffice. Processing the exams in id order and
        // giving each one the lowest free timeslot uses three instead.
        t.noteIfMoreThan(2);
    }

    @Test
    @DisplayName("a student sitting one exam, and a student sitting none")
    void studentsWithOneOrNoExams() {
        // The third line is a student enrolled in no exam at all (an empty
        // list). Exam 2 conflicts with nothing, so it may share a timeslot with
        // any exam.
        Timetable t = run(3, "0 1 -1", "2 -1", "-1");
        t.assertValid(conflicts(0, 1));
        t.noteIfMoreThan(2);
    }

    @Test
    @DisplayName("one student listing the same exam twice")
    void repeatedExamOnOneLine() {
        // Exam 0 does not conflict with itself, so this is the same as "0 1 -1".
        Timetable t = run(2, "0 0 1 1 -1");
        t.assertValid(conflicts(0, 1));
        t.noteIfMoreThan(2);
    }

    @Test
    @DisplayName("8 exams and overlapping students - 3 timeslots are enough")
    void denserGraphThreeTimeslotsAchievable() {
        // Six students, four of them sitting three exams each, so most exams
        // conflict with four others.
        Timetable t = run(8, "0 1 2 -1", "2 3 4 -1", "4 5 6 -1", "6 7 0 -1",
                "1 5 -1", "3 7 -1");
        t.assertValid(conflicts(0, 1, 0, 2, 1, 2, 2, 3, 2, 4, 3, 4, 4, 5,
                4, 6, 5, 6, 6, 7, 0, 6, 0, 7, 1, 5, 3, 7));
        // Three timeslots are enough for these conflicts. Taking the exams in id
        // order and giving each one the lowest free timeslot uses four.
        t.noteIfMoreThan(3);
    }


    @Test
    @Timeout(value = 5, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
    @DisplayName("scale: 5000 exams but only two real conflicts must schedule quickly")
    void scaleManyIsolatedExamsFewConflicts() {
        // Only two students, each sitting one conflicting pair; the other 4996
        // exams are never sat by anyone, so two timeslots are both necessary and
        // sufficient.
        Timetable t = run(5000, "0 1 -1", "2 3 -1");
        t.assertValid(conflicts(0, 1, 2, 3));
        t.assertUsesAtMost(2);
    }

    // ========================================================================
    // New tests
    // ========================================================================


    @Test
    @DisplayName("optimal: crown 8 - 2 timeslots")
    void crownGraph8() {
        String[] lines = crown(4);
        Timetable t = run(8, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(2);
    }

    @Test
    @DisplayName("relaxed: crown 8 - at most 3 (opt 2)")
    void crownGraph8_atMost3() {
        String[] lines = crown(4);
        Timetable t = run(8, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(3);
    }

    @Test
    @DisplayName("optimal: crown 14 - 2 timeslots")
    void crownGraph14() {
        String[] lines = crown(7);
        Timetable t = run(14, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(2);
    }

    @Test
    @DisplayName("relaxed: crown 14 - at most 3 (opt 2)")
    void crownGraph14_atMost3() {
        String[] lines = crown(7);
        Timetable t = run(14, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(3);
    }

    @Test
    @DisplayName("relaxed: crown 14 - at most 5 (opt 2)")
    void crownGraph14_atMost5() {
        String[] lines = crown(7);
        Timetable t = run(14, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(5);
    }


    @Test
    @DisplayName("optimal: crown 10+1U - 3 timeslots")
    void crownGraph10PlusUniversal() {
        String[] lines = plusUniversal(crown(5), 10);
        Timetable t = run(11, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(3);
    }

    @Test
    @DisplayName("relaxed: crown 10+1U - at most 4 (opt 3)")
    void crownGraph10PlusUniversal_atMost4() {
        String[] lines = plusUniversal(crown(5), 10);
        Timetable t = run(11, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(4);
    }

    @Test
    @DisplayName("relaxed: crown 10+1U - at most 5 (opt 3)")
    void crownGraph10PlusUniversal_atMost5() {
        String[] lines = plusUniversal(crown(5), 10);
        Timetable t = run(11, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(5);
    }

    @Test
    @DisplayName("optimal: crown 10+2U - 4 timeslots")
    void crownGraph10PlusTwoUniversals() {
        String[] lines = plusUniversal(plusUniversal(crown(5), 10), 11);
        Timetable t = run(12, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(4);
    }

    @Test
    @DisplayName("relaxed: crown 10+2U - at most 5 (opt 4)")
    void crownGraph10PlusTwoUniversals_atMost5() {
        String[] lines = plusUniversal(plusUniversal(crown(5), 10), 11);
        Timetable t = run(12, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(5);
    }

    @Test
    @DisplayName("relaxed: crown 10+2U - at most 6 (opt 4)")
    void crownGraph10PlusTwoUniversals_atMost6() {
        String[] lines = plusUniversal(plusUniversal(crown(5), 10), 11);
        Timetable t = run(12, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(6);
    }

    @Test
    @DisplayName("optimal: crown 8+3U - 5 timeslots")
    void crownGraph8PlusThreeUniversals() {
        String[] lines = plusUniversal(plusUniversal(plusUniversal(crown(4), 8), 9), 10);
        Timetable t = run(11, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(5);
    }

    @Test
    @DisplayName("relaxed: crown 8+3U - at most 6 (opt 5)")
    void crownGraph8PlusThreeUniversals_atMost6() {
        String[] lines = plusUniversal(plusUniversal(plusUniversal(crown(4), 8), 9), 10);
        Timetable t = run(11, lines);
        t.assertValid(conflictsOf(lines));
        t.assertUsesAtMost(6);
    }



    static String[] crown(int m) {
        List<String> lines = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < m; j++) {
                if (i != j) {
                    lines.add((2 * i) + " " + (2 * j + 1) + " -1"); // L_i shares a student with R_j
                }
            }
        }
        return lines.toArray(new String[0]);
    }


    static String[] plusUniversal(String[] base, int nBefore) {
        List<String> lines = new ArrayList<>(Arrays.asList(base));
        for (int v = 0; v < nBefore; v++) {
            lines.add(nBefore + " " + v + " -1");
        }
        return lines.toArray(new String[0]);
    }


    static Timetable run(int exams, String... studentLines) {
        List<List<Integer>> studentExams = new ArrayList<>();
        for (String line : studentLines) {
            List<Integer> oneStudent = new ArrayList<>();
            for (String token : line.trim().split("\\s+")) {
                int id = Integer.parseInt(token);
                if (id == -1) {
                    break; // -1 terminates the student's line
                }
                oneStudent.add(id);
            }
            studentExams.add(oneStudent);
        }

        String input = describe(exams, studentLines);
        int[] slots;
        try {
            slots = Main.schedule(exams, studentExams);
        } catch (Exception e) {
            slots = fail("your schedule(...) threw " + e + " on this input:\n" + input);
        }
        if (slots == null) {
            fail("your schedule(...) returned null instead of the timeslots of "
                    + exams + " exams on this input:\n" + input);
        }
        return new Timetable(exams, slots, input);
    }

    /** A readable form of one input, appended to every failure message. */
    static String describe(int exams, String[] studentLines) {
        StringBuilder sb = new StringBuilder();
        sb.append(exams).append(" exams, ").append(studentLines.length)
                .append(" students:\n");
        for (String line : studentLines) {
            sb.append("  ").append(line).append('\n');
        }
        return sb.toString();
    }

    /** Builds the list of conflicting pairs from {@code u1, v1, u2, v2, ...}. */
    static int[][] conflicts(int... examIds) {
        int[][] pairs = new int[examIds.length / 2][2];
        for (int i = 0; i < pairs.length; i++) {
            pairs[i][0] = examIds[2 * i];
            pairs[i][1] = examIds[2 * i + 1];
        }
        return pairs;
    }


    static int[][] conflictsOf(String... studentLines) {
        Set<Long> seen = new LinkedHashSet<>();
        List<int[]> pairs = new ArrayList<>();
        for (String line : studentLines) {
            List<Integer> exams = new ArrayList<>();
            for (String token : line.trim().split("\\s+")) {
                int id = Integer.parseInt(token);
                if (id == -1) {
                    break; // -1 terminates the student's line
                }
                exams.add(id);
            }
            for (int a = 0; a < exams.size(); a++) {
                for (int b = a + 1; b < exams.size(); b++) {
                    int u = Math.min(exams.get(a), exams.get(b));
                    int v = Math.max(exams.get(a), exams.get(b));
                    if (u != v && seen.add(((long) u << 32) | v)) {
                        pairs.add(new int[] {u, v});
                    }
                }
            }
        }
        return pairs.toArray(new int[0][]);
    }


    /** One answer from your method: the timeslot of each exam. */
    static final class Timetable {
        final int exams;
        final int[] slots;
        final String input;

        Timetable(int exams, int[] slots, String input) {
            this.exams = exams;
            this.slots = slots;
            this.input = input;
        }

        /** Fails the test unless this is a valid timetable. */
        void assertValid(int[][] conflictingPairs) {
            assertEquals(exams, slots.length,
                    () -> "you returned " + slots.length + " timeslots but there are "
                            + exams + " exams" + where());

            int highest = -1;
            for (int i = 0; i < slots.length; i++) {
                int exam = i;
                if (slots[i] < 0) {
                    fail("exam " + exam + " got timeslot " + slots[i]
                            + ", but timeslots start at 0" + where());
                }
                highest = Math.max(highest, slots[i]);
            }

            boolean[] usedBySomeExam = new boolean[highest + 1];
            for (int s : slots) {
                usedBySomeExam[s] = true;
            }
            for (int slot = 0; slot <= highest; slot++) {
                if (!usedBySomeExam[slot]) {
                    fail("timeslots must be labelled 0.." + highest + " with no gaps, "
                            + "but no exam is in timeslot " + slot + " while timeslot "
                            + highest + " is in use" + where());
                }
            }

            for (int[] pair : conflictingPairs) {
                int u = pair[0];
                int v = pair[1];
                if (slots[u] == slots[v]) {
                    fail("exams " + u + " and " + v + " share a student, so they "
                            + "cannot both be in timeslot " + slots[u] + where());
                }
            }
        }


        void noteIfMoreThan(int achievable) {
            int k = highest() + 1;
            if (k > achievable) {
                System.out.println("[NOTE] " + exams + " exams: your answer is valid, "
                        + "but it uses " + k + " timeslots where " + achievable
                        + " can be achieved.");
            }
        }


        void assertUsesAtMost(int max) {
            int k = highest() + 1;
            if (k > max) {
                fail("this input can be scheduled in " + max + " timeslot(s), but "
                        + "your answer uses " + k + where());
            }
        }

        private int highest() {
            int highest = -1;
            for (int s : slots) {
                highest = Math.max(highest, s);
            }
            return highest;
        }

        /** The input and answer, appended to every failure message. */
        private String where() {
            return "\n--- input given to schedule(...) ---\n" + input
                    + "--- the timeslots your solution returned ---\n"
                    + Arrays.toString(slots) + "\n";
        }
    }
}
