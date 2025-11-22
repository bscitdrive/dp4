package mutualExclusion1;

import java.util.Random;

class Process extends Thread{
	private int id;
	private volatile boolean hasToken;
	private boolean wantsToEnterCS;
	private Process nextProcess; //A link to the next process in the ring
	
	private static final Random random1=new Random(); //A single Random generator used by all process

	public Process(int id) {
		
		this.id = id;
		this.hasToken = false;
		this.wantsToEnterCS = false;
	}
	
	//connect this Process to the next neighbour to form the ring
	public void setNextProcess(Process next) {
		this.nextProcess=next;
	}
	
	public void receiveToken() {
		hasToken=true;
	}
	
	private void enterCriticalSection() {
		System.out.println("Process "+id+" Enters Critical Section.");
		try {
			Thread.sleep(3000);  //simulate work in cs
		}catch(InterruptedException e) {
			e.printStackTrace();
		}
		System.out.println("Process "+id+" Exits Critical Section.");
	}
	@Override
	public void run() {
		while(true) {
			if(hasToken) {
			wantsToEnterCS=random1.nextBoolean();
			
			if(wantsToEnterCS) {
				enterCriticalSection();
			}
			hasToken=false;
			System.out.println("Process "+id+"passes Token to process."+nextProcess.id);
			nextProcess.receiveToken();
			try {
				Thread.sleep(2000);  //delay before next cycle
			}catch(InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	}
	
}
public class TokenRingDemo {

	public static void main(String[] args) {
		int n=5;
		Process[] processes=new Process[n];
		
		for(int i=0;i<n;i++) {
			processes[i]=new Process(i+1);
		}
		for(int i=0;i<n;i++) {
			processes[i].setNextProcess(processes[(i+1)%n]);
		}
		//start processes
		for(int i=0;i<n;i++) {
			processes[i].start();
		}
		try {
			Thread.sleep(2000);  //delay before next cycle
		}catch(InterruptedException e) {
			e.printStackTrace();
		}
		processes[0].receiveToken();
	}

}
