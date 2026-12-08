
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Exam Timetable Scheduler.
 *
 * <p>Assign every exam to a timeslot so that two exams sharing at least one
 * student are never in the same timeslot, while using as few timeslots as
 * possible.
 *
 * <p><b>What you implement:</b> the {@link #schedule(int, List)} method below.
 * Reading the input and printing the answer is already done for you in {@code main} and {@code printAnswer}.
 * You must <b>not</b> rename {@code schedule} or change its signature.
 */
public class Main {

    /**
     * <p><b>This is the method you implement.</b> Two exams that share at least
     * one student conflict and must be given different timeslots; use as few
     * timeslots as you can.
     *
     * @param n            the number of exams. Exams are identified {@code 0..n-1}.
     * @param studentExams one list per student, each holding the exam ids
     *                     ({@code 0..n-1}) that student is enrolled in. A
     *                     student may sit any number
     *                     of exams (including none, i.e. an empty list), the ids
     *                     may be in any order, and an id may appear more than
     *                     once.
     * @return an array {@code timeslot} of length {@code n} where
     *         {@code timeslot[i]} is the timeslot given to exam {@code i}.
     *         Timeslots must be labelled {@code 0..k-1} with no gaps, where
     *         {@code k} is the number of timeslots you use.
     */
    
     static int[] schedule(int n, List<List<Integer>> studentExams) {
        
        // Handle a null studentExams list.
        if (studentExams == null) {
            return new int[n];
        }

        // timeslot[i] is the timeslot given to exam i.
        int[] timeslot = new int[n]; // create  an array where timeslot[i] stores

        // conflict [a][b] is true if exam a and b share at least one student.
        boolean[][]conflict = new boolean[n][n]; // create a 2D array to store conflicts between exams
       
        // TODO: replace this placeholder with your algorithm.

        // the greedy algorithm is processing the exams based on which is the most conflicting exam

        // List<List<Integer>> slots = new ArrayList<>(); //create a list containing all the timeslots

        for (List<Integer> exams : studentExams) { // see each students exam list
            
            // Skip this student if their exam list is null.
            if (exams == null) {
                continue;
            }

            for (int i = 0; i < exams.size(); i++) { // compare the exams
                for (int j = i + 1; j < exams.size(); j++) { // check if any two exams share a student
                    int exam1 = exams.get(i);
                    int exam2 = exams.get(j);
                    if (exam1 != exam2) {
                        conflict[exam1][exam2] = true; // if they do, mark them as conflicting
                        conflict[exam2][exam1] = true; // mark the other way too
                    }
                }
            }
        }

        int [] saturation = new int[n]; // saturation[i] is the number of timeslots that are already taken by exams that conflict with exam i
        // neighbourSlot helps to remember which timeslot has been assigned to the exams that conflict with exam i(track of slot)
        List<List<Integer>> neighbourSlots = new ArrayList<>(); // stores the timeslot already seen by each exams neighbours
        // process each exam one at a time
        for (int exam = 0; exam < n; exam++ ) {
           neighbourSlots.add(new ArrayList<>()); // add a new list for each exam
        }

        java.util.Arrays.fill(timeslot, -1); // no exam assigned
        boolean[] assigned = new boolean[n]; // keep track of which exams have been assigned a timeslot
        int slotUsed = 0; // keep track of the number of timeslots used

        // Greedy algorithm: assign each exam to a timeslot one at a time, choosing the next exam based on the Dsatur rule
        for (int step = 0; step < n; step++) { // process each exam one at a time
            // find the next exam using Dsatur rule
            int best = -1;
            int bestSaturation = -1;

        for (int exam = 0; exam < n; exam++) {
            //skip the exam if it has already been assigned a timeslot
            if (assigned[exam]) {
                continue;
            }

            //saturation is already updated whenever one of this exam's neighbours was assigned
            int currentSaturation = saturation[exam];

            // Choose the exam with the highest saturation.
            // If there is a tie, choose the exam with the lowest exam ID.
           
            if (currentSaturation > bestSaturation
                || (currentSaturation == bestSaturation && exam < best)) {
                    best = exam;
                    bestSaturation = currentSaturation;
                }
        }

        int chosen = 0; // the timeslot to assign to the best exam

        while (neighbourSlots.get(best).contains(chosen)) { // find the lowest timeslot that is not already taken by a conflicting exam
            chosen++;
        }

            timeslot[best] = chosen; // assign the exam to the chosen timeslot
            assigned[best] = true; // mark the exam as assigned

            if (chosen + 1 > slotUsed) { // update the number of timeslots used if necessary
                slotUsed = chosen + 1;
            }

            // update the saturation of the unassigned neighbours
            for (int otherExam = 0; otherExam < n; otherExam++) {
                if (conflict[best][otherExam] && !assigned[otherExam]) { // if the other exam conflicts with the best exam and is not assigned
                   List<Integer> slots = neighbourSlots.get(otherExam); // get the list of taken timeslots for the other exam
                   boolean alreadySeen = false; // check if the chosen timeslot is already in the list of taken timeslots
                   for (int i = 0; i < slots.size(); i++) {
                       if (slots.get(i) == chosen) {
                           alreadySeen = true;
                           break;
                       }
                   }
                   if (!alreadySeen) { // if the chosen timeslot is not already in the list
                       slots.add(chosen); // add the chosen timeslot to the list of taken timeslots
                       saturation[otherExam]++; // increase the saturation of the other exam
                   }
                }
            }
        }
                    
        return timeslot;
    }

    // ------------------------------------------------------------------------
    // Input and output are provided for you. Do not change the code below. When
    // you run the program yourself it reads input and prints your answer;
    // the automarker ignores this and calls schedule(...) directly.
    // ------------------------------------------------------------------------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("Enter the number of exams:");
        int n = sc.nextInt();

        System.out.println("Enter the number of students:");
        int s = sc.nextInt();

        System.out.println(
                "Enter the list of exams taken by each student (one per line, terminated by -1):");

        List<List<Integer>> studentExams = new ArrayList<>();
        for (int student = 0; student < s; student++) {
            // One student's exams: the integers up to the terminating -1.
            List<Integer> exams = new ArrayList<>();
            int exam = sc.nextInt();
            while (exam != -1) {
                exams.add(exam);
                exam = sc.nextInt();
            }
            studentExams.add(exams);
        }
        printAnswer(schedule(n, studentExams));
    }

    /**
     * Prints the answer in the format shown in the specification: the number of
     * timeslots used, then the timeslot of exam 0, exam 1, ..., exam n-1.
     *
     * <p>Timeslots must be labelled 0..k-1 with no gaps, so the number used is
     * the largest label plus one.
     *
     * @param timeslot timeslot[i] = the timeslot given to exam i
     */
   
     static void printAnswer(int[] timeslot) {
        int timeslotsUsed = 0;
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < timeslot.length; i++) {
            if (i > 0) {
                line.append(' ');
            }
            line.append(timeslot[i]);
            timeslotsUsed = Math.max(timeslotsUsed, timeslot[i] + 1);
        }

        System.out.println(
                "The number of timeslots used, followed by the timeslot of each exam (0..n-1):");
        System.out.println(timeslotsUsed);
        System.out.println(line);
    }
}
