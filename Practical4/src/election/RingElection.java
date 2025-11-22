package election;
import java.util.*;
class Process {
    int id;
    boolean active;
    Process(int id) {
        this.id = id;
        this.active = true;
    }
}
public class RingElection {
    static List<Process> ring = new ArrayList<>();
    static int coordinator = -1;
    static void startElection(int startId) {
        System.out.println("\nProcess " + startId + " starts election...");
        List<Integer> activeIds = new ArrayList<>();
        int n = ring.size();
        int current = startId;
        do {
            Process p = ring.get(current);
            if (p.active) {
                activeIds.add(p.id + 1); 
                System.out.println("Election message at process " + (p.id + 1));
            }
            current = (current + 1) % n;
        } while (current != startId);

      
        int newCoordinator = Collections.max(activeIds);
        coordinator = newCoordinator;
        System.out.println("New Coordinator is Process " + coordinator);
        current = startId;
        do {
            Process proc = ring.get(current);
            if (proc.active) {
                System.out.println("Coordinator message at Process " + (proc.id + 1));
            }
            current = (current + 1) % n;
        } while (current != startId);
    }
    public static void main(String[] args) {  
        for (int i = 0; i < 5; i++) {
            ring.add(new Process(i));
        }
        coordinator = 5;
        System.out.println("Initial Coordinator: Process " + coordinator);
        ring.get(4).active = false;
        System.out.println("\nProcess 5 (Coordinator) has Crashed...");
        startElection(1); 
        ring.get(4).active = true; 
        System.out.println("\nProcess 5 has recovered.");
        System.out.println("Process 5 inquires: Current coordinator is Process " + coordinator);
    }
}
