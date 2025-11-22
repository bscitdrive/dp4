package me3;

import java.util.Random;

class TokenMonitor extends Thread {
    private volatile long lastTokenTime;
    private final long TIMEOUT = 10000; // 10 seconds
    private final Process[] processes;
    private volatile boolean tokenExists;

    public TokenMonitor(Process[] processes) {
        this.processes = processes;
        this.tokenExists = false;
        this.lastTokenTime = System.currentTimeMillis();
    }

    public synchronized void tokenSeen() {
        lastTokenTime = System.currentTimeMillis();
        tokenExists = true;
    }

    public synchronized void tokenLost() {
        tokenExists = false;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(2000); // check every 2 seconds
                long currentTime = System.currentTimeMillis();
                if (tokenExists && currentTime - lastTokenTime > TIMEOUT) {
                    System.out.println("Monitor: Token lost! Regenerating...");
                    regenerateToken();
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void regenerateToken() {
        for (Process p : processes) {
            if (p.isAlive()) {
                p.receiveToken();
                tokenSeen(); // update time
                System.out.println("Monitor: Token regenerated at Process " + p.getId());
                break;
            }
        }
    }
}

class Process extends Thread {
    private int id;
    private volatile boolean hasToken;
    private boolean wantsToEnterCS;
    private Process nextProcess;
    private boolean isAlive = true;

    private static final Random random1 = new Random();

    private static TokenMonitor monitor;

    public Process(int id) {
        this.id = id;
        this.hasToken = false;
        this.wantsToEnterCS = false;
    }

    public static void setMonitor(TokenMonitor m) {
        monitor = m;
    }

   

    public void setNextProcess(Process next) {
        this.nextProcess = next;
    }

    public void receiveToken() {
        if (isAlive) {
            hasToken = true;
            if (monitor != null) {
                monitor.tokenSeen();
            }
        }
    }

    private void enterCriticalSection() {
        System.out.println("Process " + id + " enters Critical Section.");
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Process " + id + " exits Critical Section.");
    }

    public void failProcess() {
        isAlive = false;
        hasToken = false;
        if (monitor != null) {
            monitor.tokenLost(); // possible token loss
        }
        System.out.println("Process " + id + " failed.");
    }

    public void recoverProcess() {
        isAlive = true;
        System.out.println("Process " + id + " recovered.");
    }

   

    @Override
    public void run() {
        while (true) {
            if (hasToken && isAlive) {
                wantsToEnterCS = random1.nextBoolean();
                if (wantsToEnterCS) {
                    enterCriticalSection();
                }

                hasToken = false;

                Process next = nextProcess;
                while (!next.isAlive()) {
                    next = next.nextProcess;
                }

                System.out.println("Process " + id + " passes token to Process " + next.id);
                next.receiveToken();

                try {
                    Thread.sleep(2000); // delay before next cycle
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
public class TokenRingDemo {

    public static void main(String[] args) {
        int n = 5;
        Process[] processes = new Process[n];

        for (int i = 0; i < n; i++) {
            processes[i] = new Process(i + 1);
        }

        for (int i = 0; i < n; i++) {
            processes[i].setNextProcess(processes[(i + 1) % n]);
        }

        TokenMonitor monitor = new TokenMonitor(processes);
        Process.setMonitor(monitor);
        monitor.start();

        for (int i = 0; i < n; i++) {
            processes[i].start();
        }

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {}

        processes[0].receiveToken(); // Initial token

        // simulate failure and recovery
        try {
            Thread.sleep(5000);
            processes[3].failProcess();
            Thread.sleep(12000); // token may be lost
            processes[3].recoverProcess();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}