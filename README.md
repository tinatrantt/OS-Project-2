## Operating Systems Project: Concurrent Job Processing
This is a multithreaded program that simulates the producer-consumer problem, where producers place jobs into a shared, bounded FIFO queue, and consumers remove and process jobs from the queue. 

The main goal is to create two implementations of the queue with:
1. a mutex and conditions variables
2. a mutex and semaphores

## Main Components
1. Main.java - The main interface of the program
2. Producer.java - Producer class
3. Consumer.java - Consuemr class
4. Job.java - Job class
5. config/ - Config files to define the seed, queue capacity, delay, and the number of jobs, producers, and consumers. 

## Flow

## Requirements
Java Version 24.0.2
Javac Version 24.0.2

## How to Run Program
1. Compile the program
2. Run the Main file and two arguments for:
- \[mode] - Either "cv" or "sem"
- \[path] - Path to the config file you want to use
```
javac Main.java
java Main \[mode] \[path]
```# OS-Project-2
