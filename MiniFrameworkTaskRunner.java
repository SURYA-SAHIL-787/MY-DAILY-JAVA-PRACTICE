import java.lang.annotation.*;
import java.lang.reflect.Field;
import java.util.PriorityQueue;
import java.util.concurrent.*;

// Framework Simulation: Custom DI Annotation
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
@interface Inject {}

// OOPs: Abstraction
interface Task {
    int getPriority();
    String execute() throws Exception;
}

// DSA: Comparable element for PriorityQueue
class Job implements Task, Comparable<Job> {
    private final String name;
    private final int priority;

    public Job(String name, int priority) {
        this.name = name;
        this.priority = priority;
    }

    @Override
    public int getPriority() { return priority; }

    @Override
    public String execute() throws Exception {
        if ("FAIL_JOB".equals(name)) throw new IllegalStateException("Simulated Task Failure");
        if ("FATAL_JOB".equals(name)) throw new OutOfMemoryError("Simulated Critical Error");
        Thread.sleep(100);
        return "Completed: " + name + " (Priority: " + priority + ")";
    }

    @Override
    public int compareTo(Job other) {
        return Integer.compare(this.priority, other.priority); // Min-Heap (1 = highest priority)
    }
}

// Service Bean managed by Framework
class TaskQueueService {
    private final PriorityQueue<Job> queue = new PriorityQueue<>();

    public synchronized void addJob(Job job) { queue.offer(job); }
    public synchronized Job nextJob() { return queue.poll(); }
}

// Controller/Worker receiving Injected Service
class TaskOrchestrator {
    @Inject
    private TaskQueueService queueService;

    private final ExecutorService pool = Executors.newFixedThreadPool(2);

    public void submit(Job job) {
        queueService.addJob(job);
    }

    public void processAll() {
        Job job;
        while ((job = queueService.nextJob()) != null) {
            final Job current = job;
            CompletableFuture.supplyAsync(() -> {
                try {
                    return current.execute();
                } catch (Exception e) {
                    return "Recovered Exception: " + e.getMessage();
                } catch (Error err) {
                    return "Caught Critical Error: " + err.getMessage();
                }
            }, pool).thenAccept(System.out::println);
        }
        pool.shutdown();
    }
}

// Simple Dependency Injection Framework Container
class SimpleDIContainer {
    public static void injectDependencies(Object target, Object dependency) throws Exception {
        for (Field field : target.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Inject.class)) {
                field.setAccessible(true);
                field.set(target, dependency);
            }
        }
    }
}

public class MiniFrameworkTaskRunner {
    public static void main(String[] args) throws Exception {
        TaskQueueService service = new TaskQueueService();
        TaskOrchestrator orchestrator = new TaskOrchestrator();

        // Framework injects dependency
        SimpleDIContainer.injectDependencies(orchestrator, service);

        orchestrator.submit(new Job("LowPriorityBackup", 3));
        orchestrator.submit(new Job("HighPriorityAuth", 1));
        orchestrator.submit(new Job("FAIL_JOB", 2));
        orchestrator.submit(new Job("FATAL_JOB", 2));

        orchestrator.processAll();
    }
}
