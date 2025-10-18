/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package round_robin;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 *
 * @author callo
 */
public class Main {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===== CPU Scheduling Simulator =====");
            System.out.println("1. Round Robin - Preemptive");
            System.out.println("2. Round Robin - Non-Preemptive");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1 -> simulateRoundRobin(true);
                case 2 -> simulateRoundRobin(false);
                case 3 -> {
                    System.out.println("Exiting program...");
                    return;
                }
                default -> System.out.println("Invalid choice. Try again.");
            }
        }
    }

    static void simulateRoundRobin(boolean preemptive) {
        System.out.print("\nEnter number of processes: ");
        int n = sc.nextInt();

        List<Process> processes = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            System.out.println("\nProcess " + (i + 1));
            System.out.print("Process ID: ");
            String pid = sc.next();
            System.out.print("Arrival Time: ");
            int at = sc.nextInt();
            System.out.print("Burst Time: ");
            int bt = sc.nextInt();
            processes.add(new Process(pid, at, bt));
        }

        System.out.print("\nEnter Time Quantum: ");
        int tq = sc.nextInt();

        System.out.println("\n--- Executing " + (preemptive ? "Preemptive" : "Non-Preemptive") + " Round Robin ---");
        executeRoundRobin(processes, tq, preemptive);
    }

    static void executeRoundRobin(List<Process> processes, int tq, boolean preemptive) {
        int time = 0, completed = 0;
        Queue<Process> ready = new LinkedList<>();
        List<String> ganttProc = new ArrayList<>();
        List<Integer> ganttTime = new ArrayList<>();
        ganttTime.add(0);

        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        while (completed < processes.size()) {

            // Add all arrived processes at current time
            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0 && !ready.contains(p))
                    ready.add(p);
            }

            // If no process ready, CPU idle
            if (ready.isEmpty()) {
                ganttProc.add("Idle");
                time++;
                ganttTime.add(time);
                continue;
            }

            Process cur = ready.poll();
            int execute = Math.min(tq, cur.remainingTime);
            int start = time;

            // Execute process
            for (int i = 0; i < execute; i++) {
                cur.remainingTime--;
                time++;
                // add new arrivals during execution
                for (Process p : processes) {
                    if (p.arrivalTime == time && p.remainingTime > 0 && !ready.contains(p)) {
                        ready.add(p);
                    }
                }

                // if preemptive: give only 1 unit if someone else arrived
                if (preemptive && !ready.isEmpty() && cur.remainingTime > 0) {
                    execute = i + 1; // end early
                    break;
                }
            }

            ganttProc.add(cur.pid);
            ganttTime.add(time);

            if (cur.remainingTime == 0) {
                cur.completionTime = time;
                cur.turnaroundTime = cur.completionTime - cur.arrivalTime;
                cur.waitingTime = cur.turnaroundTime - cur.burstTime;
                completed++;
            } else {
                ready.add(cur);
            }
        }

        displayResults(processes, ganttProc, ganttTime);
    }

    static void displayResults(List<Process> processes, List<String> ganttProc, List<Integer> ganttTime) {
        System.out.println("\n--- Condensed Gantt Chart ---");
        for (int i = 0; i < ganttProc.size(); i++) {
            System.out.printf("[%s %d-%d] ", ganttProc.get(i), ganttTime.get(i), ganttTime.get(i + 1));
        }
        System.out.println();

        double totalWT = 0, totalTT = 0, totalBT = 0;
        int maxCT = 0;

        System.out.println("\nPID\tAT\tBT\tCT\tTT\tWT");
        for (Process p : processes) {
            System.out.printf("%s\t%d\t%d\t%d\t%d\t%d%n",
                    p.pid, p.arrivalTime, p.burstTime, p.completionTime, p.turnaroundTime, p.waitingTime);
            totalWT += p.waitingTime;
            totalTT += p.turnaroundTime;
            totalBT += p.burstTime;
            if (p.completionTime > maxCT) maxCT = p.completionTime;
        }

        double awt = totalWT / processes.size();
        double att = totalTT / processes.size();
        double cpuUtil = (totalBT / maxCT) * 100;

        System.out.printf("%nCPU Utilization: %.2f%%%n", cpuUtil);
        System.out.printf("Average Waiting Time (AWT): %.2f%n", awt);
        System.out.printf("Average Turnaround Time (ATT): %.2f%n", att);
    }
}
